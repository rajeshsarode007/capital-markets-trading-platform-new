variable "project_name" {
  description = "Capital Markets project name"
  type        = string
  default     = "capital-markets"
}

variable "environment" {
  description = "Practice environment"
  type        = string
  default     = "daily-practice"
}

variable "vpc_id" {
  description = "Existing VPC ID for daily practice"
  type        = string
}

variable "subnet_id" {
  description = "Existing public subnet ID for daily practice"
  type        = string
}

variable "instance_type" {
  description = "EC2 instance size for Minikube practice"
  type        = string
  default     = "t3.large"
}

variable "root_volume_size" {
  description = "EC2 root EBS volume size in GB"
  type        = number
  default     = 20
}
