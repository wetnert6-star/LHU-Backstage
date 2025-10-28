$headers = @{
    "Content-Type" = "application/json"
}

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8087/api/market" -Method GET -Headers $headers -TimeoutSec 10
    Write-Host "API成功回應: $($response | ConvertTo-Json -Depth 2)"
} catch {
    $errorDetails = $_.Exception.Response
    if ($errorDetails) {
        $reader = New-Object System.IO.StreamReader($errorDetails.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "錯誤詳情: $responseBody"
    } else {
        Write-Host "錯誤: $($_.Exception.Message)"
    }
}
