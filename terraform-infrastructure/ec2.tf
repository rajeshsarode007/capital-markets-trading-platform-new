# Shared Jenkins and SonarQube DevOps EC2

resource "aws_key_pair" "devops" {
  key_name   = "capital-markets-devops-dev"
  public_key = file(pathexpand("~/.ssh/capital-markets-devops-dev.pem.pub"))

  tags = {
    Name        = "capital-markets-devops-dev"
    Environment = var.environment
    Project     = var.project_name
  }
}

# Security group for restricted browser and SSH access

resource "aws_security_group" "devops" {
  name        = "${var.project_name}-devops-ec2-sg"
  description = "Restricted access to Jenkins and SonarQube"
  vpc_id      = aws_vpc.main.id

  ingress {
    description = "SSH from administrator IP"
    from_port   = 22
    to_port     = 22
    protocol    = "tcp"
    cidr_blocks = var.eks_public_access_cidrs
  }

  ingress {
    description = "Jenkins from administrator IP"
    from_port   = 8080
    to_port     = 8080
    protocol    = "tcp"
    cidr_blocks = var.eks_public_access_cidrs
  }

  ingress {
    description = "SonarQube from administrator IP"
    from_port   = 9000
    to_port     = 9000
    protocol    = "tcp"
    cidr_blocks = var.eks_public_access_cidrs
  }

  egress {
    description = "Allow outbound traffic"
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name        = "${var.project_name}-devops-ec2-sg"
    Environment = var.environment
    Project     = var.project_name
  }
}

# DevOps EC2 instance

resource "aws_instance" "devops" {
  ami                         = "ami-01141e7b666dfb985"
  instance_type               = "t3.xlarge"
  subnet_id                   = aws_subnet.public[0].id
  vpc_security_group_ids      = [aws_security_group.devops.id]
  key_name                    = aws_key_pair.devops.key_name
  iam_instance_profile        = aws_iam_instance_profile.devops_ec2.name
  associate_public_ip_address = true

  root_block_device {
    volume_size           = 80
    volume_type           = "gp3"
    encrypted             = true
    delete_on_termination = true
  }

  metadata_options {
    http_endpoint = "enabled"
    http_tokens   = "required"
  }

  tags = {
    Name        = "${var.project_name}-devops-server"
    Environment = var.environment
    Project     = var.project_name
  }
}
