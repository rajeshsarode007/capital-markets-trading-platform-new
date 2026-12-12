project_name = "capital-markets"

environment = "dev"

vpc_cidr = "10.0.0.0/16"

availability_zones = [
  "ap-south-1a",
  "ap-south-1b"
]

eks_cluster_name = "capital-markets-eks"

eks_kubernetes_version = "1.37"

eks_node_instance_types = ["t3.medium"]

eks_public_access_cidrs = ["103.31.220.37/32"]