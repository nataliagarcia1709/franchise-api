terraform {
  backend "s3" {
    bucket       = "franchise-api-tfstate-972411316304"
    key          = "franchise-api/terraform.tfstate"
    region       = "us-east-2"
    encrypt      = true
    use_lockfile = true
  }
}
