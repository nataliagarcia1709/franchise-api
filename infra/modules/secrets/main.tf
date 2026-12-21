resource "aws_secretsmanager_secret" "mongodb_uri" {
  name                    = "${var.name_prefix}/mongodb-uri"
  description             = "MongoDB Atlas connection string used by the API"
  recovery_window_in_days = var.recovery_window_in_days
}
