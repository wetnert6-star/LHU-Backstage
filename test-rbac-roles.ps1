# ============================================
# RBAC 角色權限測試腳本
# ============================================

[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "`n╔════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║                                                            ║" -ForegroundColor Cyan
Write-Host "║          🧪 RBAC 角色權限測試工具                         ║" -ForegroundColor Green
Write-Host "║                                                            ║" -ForegroundColor Cyan
Write-Host "╚════════════════════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""

$testAccounts = @(
    @{role='R1'; name='系統管理員'; username='admin'; password='admin123'; color='Green'},
    @{role='R2'; name='校級管理員'; username='campus'; password='campus123'; color='Cyan'},
    @{role='R3'; name='單位管理員'; username='dept'; password='dept123'; color='Blue'},
    @{role='R4'; name='教師職員'; username='teacher'; password='teacher123'; color='Yellow'},
    @{role='R5'; name='學生'; username='student'; password='student123'; color='Magenta'}
)

Write-Host "請選擇要測試的角色:" -ForegroundColor Yellow
Write-Host ""
for ($i = 0; $i -lt $testAccounts.Count; $i++) {
    $acc = $testAccounts[$i]
    Write-Host "  [$($i+1)] $($acc.role) - $($acc.name) ($($acc.username))" -ForegroundColor $acc.color
}
Write-Host ""

$choice = Read-Host "請輸入選項 (1-5)"
$index = [int]$choice - 1

if ($index -lt 0 -or $index -ge $testAccounts.Count) {
    Write-Host "`n❌ 無效的選項" -ForegroundColor Red
    exit
}

$selectedAccount = $testAccounts[$index]

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "測試帳號: $($selectedAccount.name)" -ForegroundColor $selectedAccount.color
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

try {
    # 登入
    Write-Host "🔐 正在登入..." -ForegroundColor Yellow
    $body = "{`"username`":`"$($selectedAccount.username)`",`"password`":`"$($selectedAccount.password)`"}"
    $response = Invoke-WebRequest -Uri 'http://localhost:8087/lhu/api/auth/admin-login' `
        -Method POST -Body $body -ContentType 'application/json' -UseBasicParsing -ErrorAction Stop
    
    $result = $response.Content | ConvertFrom-Json
    $token = $result.data.token
    $userInfo = $result.data.userInfo
    
    Write-Host "✅ 登入成功!" -ForegroundColor Green
    Write-Host ""
    Write-Host "👤 使用者資訊:" -ForegroundColor Yellow
    Write-Host "   名稱: $($userInfo.username)" -ForegroundColor White
    Write-Host "   Email: $($userInfo.email)" -ForegroundColor White
    Write-Host "   角色: $($userInfo.role)" -ForegroundColor $selectedAccount.color
    Write-Host "   部門: $($userInfo.department)" -ForegroundColor White
    Write-Host ""
    
    # 測試權限
    Write-Host "🔍 測試 API 權限..." -ForegroundColor Yellow
    $headers = @{Authorization="Bearer $token"}
    
    # 測試用戶列表 (需要 R1-R3 權限)
    Write-Host "   • 測試用戶管理 API..." -NoNewline
    try {
        $usersResponse = Invoke-WebRequest -Uri 'http://localhost:8087/lhu/api/users' `
            -Headers $headers -UseBasicParsing -ErrorAction Stop
        Write-Host " ✅ 有權限" -ForegroundColor Green
    } catch {
        if ($_.Exception.Response.StatusCode -eq 403) {
            Write-Host " ❌ 無權限 (403)" -ForegroundColor Red
        } else {
            Write-Host " ⚠️  錯誤: $($_.Exception.Message)" -ForegroundColor Yellow
        }
    }
    
    # 測試統計資料 (需要 R1-R3 權限)
    Write-Host "   • 測試統計資料 API..." -NoNewline
    try {
        $statsResponse = Invoke-WebRequest -Uri 'http://localhost:8087/lhu/api/users/statistics' `
            -Headers $headers -UseBasicParsing -ErrorAction Stop
        Write-Host " ✅ 有權限" -ForegroundColor Green
    } catch {
        if ($_.Exception.Response.StatusCode -eq 403) {
            Write-Host " ❌ 無權限 (403)" -ForegroundColor Red
        } else {
            Write-Host " ⚠️  錯誤: $($_.Exception.Message)" -ForegroundColor Yellow
        }
    }
    
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "📋 前端頁面測試說明" -ForegroundColor Yellow
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "請按照以下步驟測試前端頁面:" -ForegroundColor White
    Write-Host ""
    Write-Host "1️⃣  打開瀏覽器無痕模式 (避免快取)" -ForegroundColor White
    Write-Host "2️⃣  訪問: http://localhost:8087/lhu/index.html" -ForegroundColor Cyan
    Write-Host "3️⃣  使用以下帳號登入:" -ForegroundColor White
    Write-Host "    帳號: $($selectedAccount.username)" -ForegroundColor $selectedAccount.color
    Write-Host "    密碼: $($selectedAccount.password)" -ForegroundColor $selectedAccount.color
    Write-Host ""
    
    # 根據角色顯示預期行為
    switch ($selectedAccount.role) {
        'R1' {
            Write-Host "📊 預期行為 (系統管理員):" -ForegroundColor Green
            Write-Host "   ✓ 可訪問管理後台" -ForegroundColor White
            Write-Host "   ✓ 看到所有 9 個選單項目" -ForegroundColor White
            Write-Host "   ✓ 包含: 儀表板、用戶管理、報修、投票、市集、論壇、票券、系統設定、系統日誌" -ForegroundColor Gray
        }
        'R2' {
            Write-Host "📊 預期行為 (校級管理員):" -ForegroundColor Cyan
            Write-Host "   ✓ 可訪問管理後台" -ForegroundColor White
            Write-Host "   ✓ 看到 8 個選單項目 (無系統設定)" -ForegroundColor White
            Write-Host "   ✓ 包含: 儀表板、用戶管理、報修、投票、市集、論壇、票券、系統日誌" -ForegroundColor Gray
        }
        'R3' {
            Write-Host "📊 預期行為 (單位管理員):" -ForegroundColor Blue
            Write-Host "   ✓ 可訪問管理後台" -ForegroundColor White
            Write-Host "   ✓ 看到 6 個選單項目" -ForegroundColor White
            Write-Host "   ✓ 包含: 儀表板、報修、投票、市集、論壇、票券" -ForegroundColor Gray
            Write-Host "   ✗ 無法使用: 用戶管理、系統設定、系統日誌" -ForegroundColor DarkGray
        }
        'R4' {
            Write-Host "📊 預期行為 (教師職員):" -ForegroundColor Yellow
            Write-Host "   ✓ 可訪問管理後台" -ForegroundColor White
            Write-Host "   ✓ 看到 4 個選單項目" -ForegroundColor White
            Write-Host "   ✓ 包含: 儀表板、報修、投票、論壇" -ForegroundColor Gray
            Write-Host "   ✗ 無法使用: 用戶管理、市集、票券、系統設定、系統日誌" -ForegroundColor DarkGray
        }
        'R5' {
            Write-Host "📊 預期行為 (學生):" -ForegroundColor Magenta
            Write-Host "   ✗ 無法訪問管理後台" -ForegroundColor Red
            Write-Host "   ↪️  自動導向 student-dashboard.html" -ForegroundColor White
            Write-Host "   ✓ 只能使用學生功能" -ForegroundColor White
        }
    }
    
    Write-Host ""
    
} catch {
    Write-Host ""
    Write-Host "❌ 登入失敗: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
