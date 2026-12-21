output "vpc_id" {
  description = "ID of the VPC"
  value       = module.network.vpc_id
}

output "nat_public_ip" {
  description = "Public IP used by the tasks for outbound traffic; add it to the MongoDB Atlas IP access list"
  value       = module.network.nat_public_ip
}

output "ecr_repository_url" {
  description = "URL of the ECR repository where the image is pushed"
  value       = module.ecr.repository_url
}

output "mongodb_uri_secret_name" {
  description = "Name of the secret where the MongoDB connection string must be loaded"
  value       = module.secrets.mongodb_uri_secret_name
}

output "ecs_execution_role_arn" {
  description = "ARN of the ECS task execution role"
  value       = module.iam.execution_role_arn
}

output "ecs_task_role_arn" {
  description = "ARN of the ECS task role"
  value       = module.iam.task_role_arn
}

output "alb_url" {
  description = "Public URL of the API"
  value       = "http://${module.alb.alb_dns_name}"
}

output "ecs_cluster_name" {
  description = "Name of the ECS cluster"
  value       = module.ecs.cluster_name
}

output "ecs_service_name" {
  description = "Name of the ECS service"
  value       = module.ecs.service_name
}

output "log_group_name" {
  description = "CloudWatch log group of the container"
  value       = module.ecs.log_group_name
}
