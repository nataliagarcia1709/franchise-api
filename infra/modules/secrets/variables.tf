variable "name_prefix" {
  description = "Prefix for resource names"
  type        = string
}

variable "recovery_window_in_days" {
  description = "Days AWS keeps a deleted secret before removing it; 0 deletes it immediately"
  type        = number
  default     = 0
}
