locals {
  name_prefix    = "${var.project_name}-${var.environment}"
  log_group_name = "/ecs/${local.name_prefix}"
}

resource "terraform_data" "workspace_guard" {
  lifecycle {
    precondition {
      condition     = terraform.workspace == var.environment
      error_message = "The selected workspace must match var.environment. Run: terraform workspace select ${var.environment}"
    }
  }
}

module "network" {
  source = "./modules/network"

  name_prefix = local.name_prefix
  vpc_cidr    = var.vpc_cidr
}

module "ecr" {
  source = "./modules/ecr"

  repository_name = local.name_prefix
}

module "secrets" {
  source = "./modules/secrets"

  name_prefix = local.name_prefix
}

module "iam" {
  source = "./modules/iam"

  name_prefix        = local.name_prefix
  ecr_repository_arn = module.ecr.repository_arn
  secret_arns        = [module.secrets.mongodb_uri_secret_arn]
  log_group_name     = local.log_group_name
}

module "alb" {
  source = "./modules/alb"

  name_prefix       = local.name_prefix
  vpc_id            = module.network.vpc_id
  vpc_cidr          = module.network.vpc_cidr
  public_subnet_ids = module.network.public_subnet_ids
  container_port    = var.container_port
  health_check_path = var.health_check_path
}

module "ecs" {
  source = "./modules/ecs"

  name_prefix            = local.name_prefix
  aws_region             = var.aws_region
  vpc_id                 = module.network.vpc_id
  private_subnet_ids     = module.network.private_subnet_ids
  alb_security_group_id  = module.alb.alb_security_group_id
  target_group_arn       = module.alb.target_group_arn
  container_image        = "${module.ecr.repository_url}:${var.image_tag}"
  container_port         = var.container_port
  task_cpu               = var.task_cpu
  task_memory            = var.task_memory
  execution_role_arn     = module.iam.execution_role_arn
  task_role_arn          = module.iam.task_role_arn
  mongodb_uri_secret_arn = module.secrets.mongodb_uri_secret_arn
  log_group_name         = local.log_group_name
  desired_count          = var.desired_count
  min_capacity           = var.min_capacity
  max_capacity           = var.max_capacity

  depends_on = [module.alb]
}
