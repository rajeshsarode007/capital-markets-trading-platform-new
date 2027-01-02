output "instance_id" {
  description = "Daily practice EC2 instance ID"
  value       = aws_instance.practice.id
}

output "instance_public_ip" {
  description = "Public IP of the practice EC2 instance"
  value       = aws_instance.practice.public_ip
}

output "instance_private_ip" {
  description = "Private IP of the practice EC2 instance"
  value       = aws_instance.practice.private_ip
}

output "instance_type" {
  description = "EC2 instance type"
  value       = aws_instance.practice.instance_type
}

output "ssm_connect_command" {
  description = "Command to connect through AWS Systems Manager"
  value       = "aws ssm start-session --region ap-south-1 --target ${aws_instance.practice.id}"
}
