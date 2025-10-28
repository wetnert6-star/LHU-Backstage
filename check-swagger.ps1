# Check if Swagger is running properly
Write-Host "Checking Swagger UI..." -ForegroundColor Yellow

$baseUrl = "http://localhost:8087/lhu"

# Check Swagger UI
try {
    $swaggerResponse = Invoke-WebRequest -Uri "$baseUrl/swagger-ui.html" -TimeoutSec 10 -UseBasicParsing
    if ($swaggerResponse.StatusCode -eq 200) {
        Write-Host "SUCCESS: Swagger UI is running: $baseUrl/swagger-ui.html" -ForegroundColor Green
    }
} catch {
    Write-Host "ERROR: Swagger UI not accessible: $($_.Exception.Message)" -ForegroundColor Red
}

# Check API Docs
try {
    $apiDocsResponse = Invoke-WebRequest -Uri "$baseUrl/v3/api-docs" -TimeoutSec 10 -UseBasicParsing
    if ($apiDocsResponse.StatusCode -eq 200) {
        Write-Host "SUCCESS: API Docs are running: $baseUrl/v3/api-docs" -ForegroundColor Green
        
        # Check if the content contains OpenAPI structure
        if ($apiDocsResponse.Content -like "*openapi*") {
            Write-Host "SUCCESS: API Docs format is correct" -ForegroundColor Green
        } else {
            Write-Host "WARNING: API Docs format might have issues" -ForegroundColor Yellow
        }
    }
} catch {
    Write-Host "ERROR: API Docs not accessible: $($_.Exception.Message)" -ForegroundColor Red
}

# Check Application Health
try {
    $healthResponse = Invoke-WebRequest -Uri "$baseUrl/actuator/health" -TimeoutSec 10 -UseBasicParsing
    if ($healthResponse.StatusCode -eq 200) {
        Write-Host "SUCCESS: Application health check is OK" -ForegroundColor Green
    }
} catch {
    Write-Host "ERROR: Application health check failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Check completed!" -ForegroundColor Cyan
Write-Host "If all items show SUCCESS, then Swagger is running properly." -ForegroundColor Cyan
