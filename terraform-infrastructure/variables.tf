
variable "project_name" {
  description = "Project name"
  type        = string
  default     = "capital-markets"
}

variable "vpc_cidr" {
  description = "VPC CIDR block"
  type        = string
  default     = "10.0.0.0/16"
}

variable "availability_zones" {
  description = "Availability zones"
  type        = list(string)
  default     = ["ap-south-1a", "ap-south-1b"]
}

variable "environment" {
  description = "Deployment environment"
  type        = string
  default     = "dev"
}
variable "eks_cluster_name" {
  description = "EKS cluster name"
  type        = string
  default     = "capital-markets-eks"
}

variable "eks_kubernetes_version" {
  description = "EKS Kubernetes version"
  type        = string
  default     = "1.37"
}

variable "eks_node_instance_types" {
  description = "EKS worker node instance types"
  type        = list(string)
  default     = ["t3.medium"]
}

variable "eks_public_access_cidrs" {
  description = "Your public IP allowed to access the EKS API"
  type        = list(string)
}