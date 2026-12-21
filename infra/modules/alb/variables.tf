variable "name_prefix" {
  description = "Prefix for resource names"
  type        = string
}

variable "vpc_id" {
  description = "ID of the VPC"
  type        = string
}

variable "vpc_cidr" {
  description = "CIDR block of the VPC, used to restrict ALB egress"
  type        = string
}

variable "public_subnet_ids" {
  description = "Public subnets where the load balancer is placed"
  type        = list(string)
}

variable "container_port" {
  description = "Port the application listens on"
  type        = number
}

variable "health_check_path" {
  description = "HTTP path used by the target group health check"
  type        = string
}
