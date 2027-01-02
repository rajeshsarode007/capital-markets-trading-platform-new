output "vpc_id" {
  value = aws_vpc.main.id
}

output "public_subnet_ids" {
  value = aws_subnet.public[*].id
}

output "private_subnet_ids" {
  value = aws_subnet.private[*].id
}

output "vpc_cidr" {
  value = aws_vpc.main.cidr_block
}

# ECR repositories

output "ecr_repository_urls" {
  description = "ECR repository URLs for all microservices"
  value = {
    for service, repository in aws_ecr_repository.service :
    service => repository.repository_url
  }
}

output "ecr_repository_names" {
  description = "ECR repository names for all microservices"
  value = {
    for service, repository in aws_ecr_repository.service :
    service => repository.name
  }
}

# Backward-compatible outputs for Trading Service

output "ecr_repository_url" {
  value = aws_ecr_repository.service["trading-service"].repository_url
}

output "ecr_repository_name" {
  value = aws_ecr_repository.service["trading-service"].name
}

# EKS outputs

output "eks_cluster_name" {
  value = aws_eks_cluster.main.name
}

output "eks_cluster_endpoint" {
  value = aws_eks_cluster.main.endpoint
}

output "eks_node_group_name" {
  value = aws_eks_node_group.main.node_group_name
}

output "eks_update_kubeconfig_command" {
  value = "aws eks update-kubeconfig --region ap-south-1 --name ${aws_eks_cluster.main.name}"
}

# Networking

output "nat_gateway_id" {
  value = aws_nat_gateway.main.id
}
