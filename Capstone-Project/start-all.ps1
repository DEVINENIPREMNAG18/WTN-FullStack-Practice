# 1-Click LMS Microservices Launcher (Windows PowerShell)
$root = "C:\Projects\WTN-FullStack-Practice\Capstone-Project"

Write-Host "1. Ensuring Docker containers (MySQL + Kafka) are running..." -ForegroundColor Cyan
docker start lms-mysql sms-zookeeper sms-kafka 2>$null

Write-Host "2. Starting Eureka Server (8761)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd $root\eureka-server; mvn spring-boot:run"
Start-Sleep -Seconds 15

$services = @(
    "auth-service",
    "user-service",
    "course-service",
    "enrollment-service",
    "content-service",
    "assessment-service",
    "certificate-service",
    "api-gateway"
)

Write-Host "3. Starting all 7 LMS Microservices + API Gateway..." -ForegroundColor Cyan
foreach ($svc in $services) {
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd $root\$svc; mvn spring-boot:run"
    Start-Sleep -Seconds 2
}

Write-Host "All services launched! Check Eureka in ~30 seconds: http://localhost:8761" -ForegroundColor Green
