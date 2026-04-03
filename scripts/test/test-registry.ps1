# Test Registry API

$baseUrl = "http://localhost:8080"

Write-Host "=== Testing Registry API ===" -ForegroundColor Green

# 1. Login
Write-Host "`n[1] Login..." -ForegroundColor Yellow
$loginBody = @{
    username = "admin"
    password = "admin123"
} | ConvertTo-Json

Write-Host "Request Body: $loginBody"
$loginResult = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $loginBody -ContentType "application/json"
Write-Host "Login Response:"
$loginResult | ConvertTo-Json -Depth 5

if ($loginResult.data -and $loginResult.data.accessToken) {
    $token = $loginResult.data.accessToken
    Write-Host "Token: $token" -ForegroundColor Cyan
} else {
    Write-Host "Login failed or no token returned" -ForegroundColor Red
    exit 1
}

# 2. Get Service List
Write-Host "`n[2] Get Service List..." -ForegroundColor Yellow
$headers = @{ Authorization = "Bearer $token" }
$serviceList = Invoke-RestMethod -Uri "$baseUrl/registry/service/list?pageNo=1&pageSize=10" -Method Get -Headers $headers
$serviceList | ConvertTo-Json -Depth 5

# 3. Get Service Detail
if ($serviceList.data.services.Count -gt 0) {
    $serviceName = $serviceList.data.services[0].name
    Write-Host "`n[3] Get Service Detail: $serviceName" -ForegroundColor Yellow
    $serviceDetail = Invoke-RestMethod -Uri "$baseUrl/registry/service/$serviceName" -Method Get -Headers $headers
    $serviceDetail | ConvertTo-Json -Depth 5
}

# 4. Get Instance List
if ($serviceList.data.services.Count -gt 0) {
    $serviceName = $serviceList.data.services[0].name
    Write-Host "`n[4] Get Instance List for: $serviceName" -ForegroundColor Yellow
    $instanceList = Invoke-RestMethod -Uri "$baseUrl/registry/instance/list?serviceName=$serviceName" -Method Get -Headers $headers
    $instanceList | ConvertTo-Json -Depth 5
}

Write-Host "`n=== Test Complete ===" -ForegroundColor Green
