output "execution_role_arn" {
  description = "ARN of the role ECS uses to pull the image, read secrets and write logs"
  value       = aws_iam_role.execution.arn
}

output "task_role_arn" {
  description = "ARN of the role assumed by the application code inside the container"
  value       = aws_iam_role.task.arn
}
