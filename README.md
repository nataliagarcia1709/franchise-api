# Franchise API

Reactive REST API to manage franchises, branches and products, built with Spring Boot 3.4 (WebFlux, RouterFunctions), Java 17 and MongoDB, following the Bancolombia clean architecture scaffold. It is deployed on AWS (ECS Fargate behind an Application Load Balancer) with infrastructure defined in Terraform.

## Endpoints

| Method | Path | Description |
|---|---|---|
| POST | `/api/franchises` | Create a franchise |
| PATCH | `/api/franchises/{franchiseId}/name` | Rename a franchise |
| POST | `/api/franchises/{franchiseId}/branches` | Add a branch to a franchise |
| PATCH | `/api/branches/{branchId}/name` | Rename a branch |
| POST | `/api/branches/{branchId}/products` | Add a product to a branch |
| DELETE | `/api/branches/{branchId}/products/{productId}` | Remove a product from a branch |
| PATCH | `/api/products/{productId}/stock` | Update the stock of a product |
| PATCH | `/api/products/{productId}/name` | Rename a product |
| GET | `/api/franchises/{franchiseId}/top-stock-products` | Product with the most stock in each branch of a franchise |

API documentation: `/swagger-ui.html`. Health check: `/actuator/health` (liveness and readiness groups at `/actuator/health/liveness` and `/actuator/health/readiness`).

## Run locally

Requirements: Docker Desktop.

```powershell
docker compose up --build
```

The API listens on `http://localhost:8080` and uses a local MongoDB container. The connection string is read only from the `MONGODB_URI` environment variable.

## Cloud architecture

```
Internet
   |
   v
Application Load Balancer (public subnets, 2 AZs, port 80)
   |
   v
ECS Fargate service (private subnets, port 8080, auto scaling 1..N tasks)
   |                         |
   |                         +--> ECR (image), Secrets Manager (MONGODB_URI), CloudWatch Logs
   v
NAT Gateway (Elastic IP) --> MongoDB Atlas (only the NAT IP is in the Atlas IP access list)
```

Key decisions:

- **Private tasks + NAT Gateway**: tasks have no public IP and only accept traffic from the ALB security group. Outbound traffic leaves through a NAT Gateway with a fixed Elastic IP, so the MongoDB Atlas IP access list contains a single address instead of `0.0.0.0/0`.
- **Secrets**: Terraform creates the Secrets Manager secret empty; its value is loaded with the AWS CLI. The connection string never appears in the code, in the Terraform state or in the task definition (which only references the secret ARN). ECS injects it as `MONGODB_URI` when the task starts.
- **IAM least privilege**: the task execution role can only pull from this ECR repository, read this secret and write to this log group. The task role has no permissions because the application does not call AWS APIs. The database user only has `readWrite` on the `franchise` database.
- **Auto scaling**: target tracking policy keeping average CPU at 60%, between `min_capacity` and `max_capacity` tasks.
- **Safe deployments**: rolling deployment (100% minimum / 200% maximum) with the ECS deployment circuit breaker and automatic rollback.
- **Images**: immutable tags in ECR (the Git commit short SHA), scan on push, and a lifecycle policy that keeps the last 5 images.

## Infrastructure as code

```
infra/
├── bootstrap/        S3 bucket for the remote Terraform state (applied once, local state)
├── backend.tf        S3 backend with native state locking (use_lockfile)
├── main.tf           Composition of the modules
├── variables.tf
├── outputs.tf
├── environments/     dev.tfvars, staging.tfvars, prod.tfvars
└── modules/
    ├── network/      VPC, public and private subnets, Internet Gateway, NAT Gateway, route tables
    ├── ecr/          Image repository and lifecycle policy
    ├── secrets/      Secrets Manager secret (without value)
    ├── iam/          ECS task execution role and task role
    ├── alb/          Load balancer, target group, listener, security group
    └── ecs/          Cluster, task definition, service, security group, logs, auto scaling
```

Environments are isolated with Terraform workspaces (one state file per environment) and parameterized with a `.tfvars` file per environment. A guard prevents applying the variables of one environment in the workspace of another.

### Prerequisites

- AWS CLI v2 configured with an IAM user (`aws configure`, region `us-east-2`).
- Terraform >= 1.10.
- Docker Desktop.
- A MongoDB Atlas cluster and a database user with `readWrite` on the `franchise` database.

All commands below are for PowerShell.

### 1. Remote state (only once)

```powershell
cd infra/bootstrap
terraform init
terraform apply
```

If the bucket name changes (it includes the AWS account ID), update `infra/backend.tf`.

### 2. Base infrastructure and image repository

```powershell
cd ..
terraform init
terraform workspace new dev
terraform apply "-var-file=environments/dev.tfvars" "-target=module.network" "-target=module.ecr" "-target=module.secrets"
```

Add the `nat_public_ip` output to the MongoDB Atlas IP access list (`<ip>/32`).

### 3. Build and push the image

```powershell
cd ..
docker build --provenance=false --sbom=false --platform linux/amd64 -f deployment/Dockerfile -t franchise-api .
cd infra
$repo = terraform output -raw ecr_repository_url
$registry = $repo.Split('/')[0]
cmd /c "aws ecr get-login-password --region us-east-2 | docker login --username AWS --password-stdin $registry"
$tag = git rev-parse --short HEAD
docker tag franchise-api:latest "${repo}:${tag}"
docker push "${repo}:${tag}"
```

Set `image_tag` in `environments/dev.tfvars` to the pushed tag.

### 4. Load the MongoDB connection string into Secrets Manager

```powershell
$secretName = terraform output -raw mongodb_uri_secret_name
$sec = Read-Host "Connection string" -AsSecureString
$plain = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($sec))
aws secretsmanager put-secret-value --secret-id $secretName --secret-string $plain
Remove-Variable plain, sec
```

The connection string must include the database name: `mongodb+srv://<user>:<password>@<host>/franchise?retryWrites=true&w=majority`.

### 5. Deploy everything

```powershell
terraform plan "-var-file=environments/dev.tfvars" "-out=dev.tfplan"
terraform apply dev.tfplan
terraform output alb_url
```

### Deploy a new version

Build and push a new image (step 3), update `image_tag` in the environment `.tfvars` and run `terraform plan` / `terraform apply`. ECS performs a rolling deployment and rolls back automatically if the new tasks are unhealthy.

### Other environments

```powershell
terraform workspace new staging
terraform plan "-var-file=environments/staging.tfvars" "-out=staging.tfplan"
```

### Destroy

```powershell
terraform workspace select dev
terraform destroy "-var-file=environments/dev.tfvars"
```

The state bucket created by `bootstrap` is kept. After recreating the infrastructure, the NAT Elastic IP changes and must be updated in the MongoDB Atlas IP access list.

### Cost notes

The ALB, the NAT Gateway, the public IPv4 addresses and the Fargate tasks are billed per hour, so the environment is destroyed when it is not in use.
