# ============================================
# 校園APP RBAC測試帳號初始化工具 (PowerShell)
# ============================================

[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "校園APP RBAC測試帳號初始化工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 資料庫連線資訊
$dbServer = "localhost"
$dbName = "lhu_backend"
$dbUser = "sa"
$dbPass = "Passw0rd"

Write-Host "📋 資料庫設定:" -ForegroundColor Yellow
Write-Host "  伺服器: $dbServer"
Write-Host "  資料庫: $dbName"
Write-Host "  使用者: $dbUser"
Write-Host ""

Write-Host "⚠️  警告: 此操作將清除現有測試帳號並重新建立 R1-R5 測試帳號" -ForegroundColor Yellow
Write-Host ""

$confirm = Read-Host "確定要繼續嗎? (Y/N)"

if ($confirm -ne 'Y' -and $confirm -ne 'y') {
    Write-Host "操作已取消" -ForegroundColor Red
    exit
}

Write-Host ""
Write-Host "🔄 開始執行 SQL 腳本..." -ForegroundColor Cyan
Write-Host ""

# 檢查 SQL 檔案是否存在
$sqlFile = Join-Path $PSScriptRoot "create-rbac-users.sql"
if (-not (Test-Path $sqlFile)) {
    Write-Host "❌ 找不到 SQL 檔案: $sqlFile" -ForegroundColor Red
    exit 1
}

try {
    # 執行 SQL 腳本
    $logFile = Join-Path $PSScriptRoot "rbac-init-result.log"
    sqlcmd -S $dbServer -d $dbName -U $dbUser -P $dbPass -i $sqlFile -o $logFile
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "========================================" -ForegroundColor Green
        Write-Host "✅ 測試帳號建立成功!" -ForegroundColor Green
        Write-Host "========================================" -ForegroundColor Green
        Write-Host ""
        Write-Host "📋 測試帳號清單:" -ForegroundColor Yellow
        Write-Host "  🏛️  R1 系統管理員: admin / admin123" -ForegroundColor White
        Write-Host "  🧑‍💼 R2 校級管理員: campus / campus123" -ForegroundColor White
        Write-Host "  🏢 R3 單位管理員: dept / dept123" -ForegroundColor White
        Write-Host "  👨‍🏫 R4 教師職員: teacher / teacher123" -ForegroundColor White
        Write-Host "  🎒 R5 學生: student / student123" -ForegroundColor White
        Write-Host "  🔧 測試帳號: 123 / 123" -ForegroundColor White
        Write-Host ""
        Write-Host "🌐 管理後台: http://localhost:8087/lhu/admin-dashboard.html" -ForegroundColor Cyan
        Write-Host ""
        Write-Host "📄 詳細日誌已儲存至: $logFile" -ForegroundColor Gray
        Write-Host ""
        
        # 驗證建立結果
        Write-Host "正在驗證建立結果..." -ForegroundColor Cyan
        Start-Sleep -Seconds 2
        
        # 使用 API 檢查
        try {
            $body = '{"username":"admin","password":"admin123"}'
            $response = Invoke-WebRequest -Uri 'http://localhost:8087/lhu/api/auth/admin-login' -Method POST -Body $body -ContentType 'application/json' -UseBasicParsing
            $token = ($response.Content | ConvertFrom-Json).data.token
            $headers = @{Authorization="Bearer $token"}
            $users = Invoke-WebRequest -Uri 'http://localhost:8087/lhu/api/users' -Headers $headers -UseBasicParsing
            $userData = ($users.Content | ConvertFrom-Json).data
            
            Write-Host ""
            Write-Host "✅ API 驗證成功! 目前資料庫中的使用者:" -ForegroundColor Green
            $userData | Where-Object { $_.studentId -in @('admin','campus','dept','teacher','student','123') } | 
                Select-Object @{N='帳號';E={$_.studentId}}, @{N='名稱';E={$_.username}}, @{N='角色';E={$_.role}}, @{N='部門';E={$_.department}} | 
                Format-Table -AutoSize
        } catch {
            Write-Host "⚠️  API 驗證跳過 (Spring Boot 可能未運行)" -ForegroundColor Yellow
        }
        
    } else {
        Write-Host ""
        Write-Host "========================================" -ForegroundColor Red
        Write-Host "❌ 執行失敗!" -ForegroundColor Red
        Write-Host "========================================" -ForegroundColor Red
        Write-Host ""
        Write-Host "請檢查:" -ForegroundColor Yellow
        Write-Host "1. SQL Server 是否正在運行" -ForegroundColor White
        Write-Host "2. 資料庫連線資訊是否正確" -ForegroundColor White
        Write-Host "3. $logFile 檔案中的錯誤訊息" -ForegroundColor White
        Write-Host ""
    }
    
} catch {
    Write-Host ""
    Write-Host "❌ 發生錯誤: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""
    exit 1
}
