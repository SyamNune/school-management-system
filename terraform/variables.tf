variable "aws_region" {
  description = "AWS region to deploy infrastructure"
  type        = string
  default     = "ap-south-1"
}

variable "instance_type" {
  description = "EC2 instance type for running Docker Compose microservices"
  type        = string
  default     = "t3.medium"
}

variable "key_name" {
  description = "EC2 SSH key pair name"
  type        = string
  default     = "school-ms-key"
}
