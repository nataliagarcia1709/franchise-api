variable "name_prefix" {
  description = "Prefix for resource names"
  type        = string
}

variable "ecr_repository_arn" {
  description = "ARN of the ECR repository the tasks pull the image from"
  type        = string
}

variable "secret_arns" {
  description = "ARNs of the Secrets Manager secrets injected into the container"
  type        = list(string)
}

variable "log_group_name" {
  description = "Name of the CloudWatch log group the container writes to"
  type        = string
}
