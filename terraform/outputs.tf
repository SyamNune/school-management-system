output "instance_public_ip" {
  description = "Public IP address of the School Management System host"
  value       = aws_instance.school_app_host.public_ip
}

output "api_gateway_url" {
  description = "Accessible API Gateway URL"
  value       = "http://${aws_instance.school_app_host.public_ip}:8080"
}

output "eureka_dashboard_url" {
  description = "Accessible Eureka Service Discovery Dashboard URL"
  value       = "http://${aws_instance.school_app_host.public_ip}:8761"
}
