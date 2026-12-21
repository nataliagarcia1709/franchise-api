variable "aws_region" {
  description = "AWS region where the state bucket is created"
  type        = string
  default     = "us-east-2"
}

variable "project_name" {
  description = "Project name used as prefix for resource names"
  type        = string
  default     = "franchise-api"
}
