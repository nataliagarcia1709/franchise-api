variable "name_prefix" {
  description = "Prefix for resource names"
  type        = string
}

variable "aws_region" {
  description = "AWS region, used by the awslogs driver"
  type        = string
}

variable "vpc_id" {
  description = "ID of the VPC"
  type        = string
}

variable "private_subnet_ids" {
  description = "Private subnets where the tasks run"
  type        = list(string)
}

variable "alb_security_group_id" {
  description = "Security group of the load balancer, the only allowed source of traffic to the tasks"
  type        = string
}

variable "target_group_arn" {
  description = "Target group the service registers its tasks into"
  type        = string
}

variable "container_name" {
  description = "Name of the container inside the task definition"
  type        = string
  default     = "franchise-api"
}

variable "container_image" {
  description = "Full image reference: repository URL and tag"
  type        = string
}

variable "container_port" {
  description = "Port the application listens on"
  type        = number
}

variable "task_cpu" {
  description = "CPU units for the task (1024 = 1 vCPU)"
  type        = number
}

variable "task_memory" {
  description = "Memory for the task in MiB"
  type        = number
}

variable "execution_role_arn" {
  description = "ARN of the task execution role"
  type        = string
}

variable "task_role_arn" {
  description = "ARN of the task role"
  type        = string
}

variable "mongodb_uri_secret_arn" {
  description = "ARN of the secret injected as MONGODB_URI"
  type        = string
}

variable "log_group_name" {
  description = "Name of the CloudWatch log group"
  type        = string
}

variable "log_retention_days" {
  description = "Days the container logs are kept"
  type        = number
  default     = 7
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

variable "cpu_target_value" {
  description = "Average CPU utilization percentage the auto scaling policy keeps"
  type        = number
  default     = 60
}

variable "health_check_grace_period_seconds" {
  description = "Seconds ECS ignores load balancer health checks after a task starts"
  type        = number
  default     = 90
}
