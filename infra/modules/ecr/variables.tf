variable "repository_name" {
  description = "Name of the ECR repository"
  type        = string
}

variable "images_to_keep" {
  description = "Number of most recent images kept in the repository"
  type        = number
  default     = 5
}
