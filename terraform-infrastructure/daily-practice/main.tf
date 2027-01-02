# Find the latest Amazon Linux 2023 AMI
data "aws_ami" "amazon_linux" {
  most_recent = true
  owners      = ["amazon"]

  filter {
    name   = "name"
    values = ["al2023-ami-2023.*-x86_64"]
  }

  filter {
    name   = "architecture"
    values = ["x86_64"]
  }

  filter {
    name   = "virtualization-type"
    values = ["hvm"]
  }
}

# Security group for daily practice EC2
resource "aws_security_group" "practice" {
  name        = "${var.project_name}-daily-practice-sg"
  description = "Security group for Minikube daily practice EC2"
  vpc_id      = var.vpc_id

  # No inbound rules: connect through AWS Systems Manager

  egress {
    description = "Allow outbound internet access"
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name        = "${var.project_name}-daily-practice-sg"
    Environment = var.environment
    Project     = var.project_name
  }
}

# IAM role for Systems Manager access
resource "aws_iam_role" "practice" {
  name = "${var.project_name}-daily-practice-ssm-role"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Effect = "Allow"
        Principal = {
          Service = "ec2.amazonaws.com"
        }
        Action = "sts:AssumeRole"
      }
    ]
  })

  tags = {
    Name        = "${var.project_name}-daily-practice-ssm-role"
    Environment = var.environment
  }
}

# Allow EC2 to register with Systems Manager
resource "aws_iam_role_policy_attachment" "ssm" {
  role       = aws_iam_role.practice.name
  policy_arn = "arn:aws:iam::aws:policy/AmazonSSMManagedInstanceCore"
}

# Instance profile for EC2
resource "aws_iam_instance_profile" "practice" {
  name = "${var.project_name}-daily-practice-profile"
  role = aws_iam_role.practice.name
}

# Daily practice EC2 instance
resource "aws_instance" "practice" {
  ami                    = data.aws_ami.amazon_linux.id
  instance_type          = var.instance_type
  subnet_id              = var.subnet_id
  vpc_security_group_ids = [aws_security_group.practice.id]
  iam_instance_profile   = aws_iam_instance_profile.practice.name

  associate_public_ip_address = true

  root_block_device {
    volume_size           = var.root_volume_size
    volume_type           = "gp3"
    encrypted             = true
    delete_on_termination = true
  }

  metadata_options {
    http_endpoint = "enabled"
    http_tokens   = "required"
  }

  tags = {
    Name        = "${var.project_name}-daily-practice"
    Environment = var.environment
    Project     = var.project_name
  }

  depends_on = [
    aws_iam_role_policy_attachment.ssm
  ]
}
