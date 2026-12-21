output "mongodb_uri_secret_arn" {
  description = "ARN of the secret that stores the MongoDB connection string"
  value       = aws_secretsmanager_secret.mongodb_uri.arn
}

output "mongodb_uri_secret_name" {
  description = "Name of the secret that stores the MongoDB connection string"
  value       = aws_secretsmanager_secret.mongodb_uri.name
}
