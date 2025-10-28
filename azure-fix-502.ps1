# Azure 502 錯誤快速修復腳本 (PowerShell)
# 這個腳本會連接到 Azure VM 並執行修復指令

Write-Host "========================================" -ForegroundColor Green
Write-Host "Azure 502 錯誤快速修復腳本" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "目標伺服器: azureuser@4.216.184.186" -ForegroundColor Yellow
Write-Host ""

# SSH 私鑰路徑
$sshKey = "D:\lhu-backend\keys\lhu_app_ap\app_ap"
$server = "azureuser@4.216.184.186"

# 要執行的修復命令
$commands = @(
    "echo '=== 檢查現有的 Docker 容器 ==='",
    "sudo docker ps -a",
    "echo ''",
    "echo '=== 停止並清理舊容器 ==='",
    "sudo docker stop lhu-backend 2>/dev/null || true",
    "sudo docker rm lhu-backend 2>/dev/null || true",
    "echo ''",
    "echo '=== 檢查可用的映像檔 ==='",
    "sudo docker images | grep lhu-backend",
    "echo ''",
    "echo '=== 獲取最新映像檔標籤 ==='",
    "LATEST_TAG=$(sudo docker images --format 'table {{.Repository}}:{{.Tag}}' | grep lhu-backend | head -1)",
    "echo `"最新映像檔: `$LATEST_TAG`"",
    "echo ''",
    "echo '=== 重新啟動應用程式 ==='",
    "sudo docker run -d --name lhu-backend -p 8087:8087 -v /home/azureuser/uploads:/uploads -v /home/azureuser/uploads/logs:/uploads/logs --restart unless-stopped `$LATEST_TAG",
    "echo ''",
    "echo '=== 等待應用程式啟動 ==='",
    "sleep 15",
    "echo ''",
    "echo '=== 檢查應用程式狀態 ==='",
    "sudo docker ps | grep lhu-backend",
    "echo ''",
    "echo '=== 應用程式日誌 (最新 20 行) ==='",
    "sudo docker logs --tail 20 lhu-backend",
    "echo ''",
    "echo '=== 測試應用程式 ==='",
    "curl -X GET 'http://localhost:8087/lhu/api/auth/captcha' -v",
    "echo ''",
    "echo '=== 測試外部存取 ==='",
    "curl -X GET 'http://4.216.184.186:8087/lhu/api/auth/captcha' -v"
)

Write-Host "正在連接到 Azure VM 並執行修復指令..." -ForegroundColor Yellow
Write-Host ""

# 將所有命令合併成一個字符串，用分號分隔
$commandString = $commands -join "; "

# 執行 SSH 命令
try {
    ssh -i $sshKey $server $commandString
    Write-Host ""
    Write-Host "修復腳本執行完成！" -ForegroundColor Green
    Write-Host "請檢查上面的輸出結果。" -ForegroundColor Green
    Write-Host ""
    Write-Host "如果應用程式成功啟動，請測試以下端點：" -ForegroundColor Yellow
    Write-Host "- 直接存取: http://4.216.184.186:8087/lhu/api/auth/captcha" -ForegroundColor Cyan
    Write-Host "- 通過 Nginx: http://135.149.112.94/lhu/api/auth/captcha" -ForegroundColor Cyan
}
catch {
    Write-Host "執行過程中發生錯誤: $($_)" -ForegroundColor Red
}

Write-Host ""
Write-Host "按任意鍵結束..."
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
