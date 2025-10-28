# ========================================
# LHU Backend - 本機啟動腳本 (PowerShell)
# ========================================

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  LHU Backend - Local Development" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 檢查 Java 版本
Write-Host "[1/4] 檢查 Java 環境..." -ForegroundColor Yellow
try {
    $javaVersion = java -version 2>&1 | Select-String "version"
    Write-Host $javaVersion -ForegroundColor Green
} catch {
    Write-Host "[錯誤] 找不到 Java，請確認已安裝 JDK 17 或更高版本" -ForegroundColor Red
    exit 1
}
Write-Host ""

# 檢查 SQL Server 連線
Write-Host "[2/4] 檢查 SQL Server 連線..." -ForegroundColor Yellow
try {
    $result = sqlcmd -S DESKTOP-M21CRKA -U sa -P g23882332 -d lhu2 -Q "SELECT 'Connected' AS Status" -h -1 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host "[成功] SQL Server 連線正常" -ForegroundColor Green
    } else {
        throw "連線失敗"
    }
} catch {
    Write-Host "[警告] 無法連線到 SQL Server，請確認：" -ForegroundColor Red
    Write-Host "  - SQL Server 服務是否執行中" -ForegroundColor Yellow
    Write-Host "  - 資料庫 lhu2 是否已建立" -ForegroundColor Yellow
    Write-Host "  - 帳號密碼是否正確" -ForegroundColor Yellow
    Write-Host ""
    $continue = Read-Host "是否繼續啟動？ (Y/N)"
    if ($continue -ne "Y" -and $continue -ne "y") {
        exit 1
    }
}
Write-Host ""

# 建立 uploads 目錄
Write-Host "[3/4] 建立檔案上傳目錄..." -ForegroundColor Yellow
if (!(Test-Path "uploads")) {
    New-Item -ItemType Directory -Path "uploads" | Out-Null
}
Write-Host "[成功] 檔案上傳目錄: $PWD\uploads" -ForegroundColor Green
Write-Host ""

# 啟動應用程式
Write-Host "[4/4] 啟動 LHU Backend..." -ForegroundColor Yellow
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  啟動中，請稍候..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "啟動完成後，請訪問：" -ForegroundColor Green
Write-Host "  - Swagger UI: http://localhost:8087/lhu/swagger-ui.html" -ForegroundColor Cyan
Write-Host "  - Health Check: http://localhost:8087/lhu/actuator/health" -ForegroundColor Cyan
Write-Host ""
Write-Host "按 Ctrl+C 停止應用程式" -ForegroundColor Yellow
Write-Host ""

# 執行 Gradle bootRun
& .\gradlew.bat bootRun --args="--spring.profiles.active=local-sqlserver"

# 檢查執行結果
if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "[錯誤] 應用程式啟動失敗" -ForegroundColor Red
    Write-Host "請檢查上方錯誤訊息" -ForegroundColor Yellow
    Read-Host "按 Enter 鍵退出"
    exit 1
}
