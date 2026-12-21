variable "aws_region" {
  description = "AWS region where all resources are deployed"
  type        = string
  default     = "us-east-2"
}

variable "project_name" {
  description = "Project name used as prefix for resource names"
  type        = string
  default     = "franchise-api"
}

variable "environment" {
  description = "Deployment environment"
  type        = string

  validation {
    condition     = contains(["dev", "staging", "prod"], var.environment)
    error_message = "environment must be one of: dev, staging, prod."
  }
}

variable "vpc_cidr" {
  description = "CIDR block for the VPC"
  type        = string
}

variable "container_port" {
  description = "Port the application listens on"
  type        = number
  default     = 8080
}

variable "health_check_path" {
  description = "HTTP path used by the load balancer health check"
  type        = string
  default     = "/actuator/health/readiness"
}

variable "image_tag" {
  description = "Tag of the image in ECR to deploy"
  type        = string
}

variable "task_cpu" {
  description = "CPU units for each task (1024 = 1 vCPU)"
  type        = number
}

variable "task_memory" {
  description = "Memory for each task in MiB"
  type        = number
}

variable "desired_count" {
  description = "Initial number of tasks"
  type        = number
}

variable "min_capacity" {
  description = "Minimum number of tasks for auto scaling"
  type        = number
}

variable "max_capacity" {
  description = "Maximum number of tasks for auto scaling"
  type        = number
}
