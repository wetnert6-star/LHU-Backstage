@echo off
CHCP 65001 > nul
REM ========================================
REM 執行完整的資料庫初始化腳本
REM ========================================

echo.
echo ========================================
echo   LHU Backend - 資料庫完整初始化
echo ========================================
echo.

REM 檢查 sqlcmd 是否可用
sqlcmd -? > nul 2>&1
if errorlevel 1 (
    echo [錯誤] 找不到 sqlcmd 工具
    echo 請確認已安裝 SQL Server 或 SQL Server Command Line Utilities
    pause
    exit /b 1
)

echo 即將執行完整的資料庫初始化腳本
echo.
echo 此腳本將會：
echo   1. 刪除所有現有資料表
echo   2. 建立 15 個核心資料表
echo   3. 建立所有外鍵關聯
echo   4. 建立效能索引
echo   5. 插入測試使用者資料
echo.
echo 警告: 此操作會刪除所有現有資料！
echo.
set /p confirm="確定要繼續嗎？ (Y/N): "

if /i not "%confirm%"=="Y" (
    echo.
    echo 操作已取消
    pause
    exit /b 0
)

echo.
echo 正在執行資料庫初始化...
echo ----------------------------------------
echo.

sqlcmd -S DESKTOP-M21CRKA -U sa -P g23882332 -d lhu2 -i database-init-complete.sql

if errorlevel 1 (
    echo.
    echo ========================================
    echo   [錯誤] 資料庫初始化失敗
    echo ========================================
    echo.
    echo 請檢查：
    echo   1. SQL Server 服務是否執行中
    echo   2. 資料庫 lhu2 是否存在
    echo   3. 帳號密碼是否正確
    echo   4. 查看上方錯誤訊息
    echo.
    pause
    exit /b 1
)

echo.
echo ========================================
echo   ✓ 資料庫初始化完成！
echo ========================================
echo.
echo 已建立 15 個資料表：
echo   ✓ users - 使用者表
echo   ✓ captcha_codes - 驗證碼表  
echo   ✓ password_reset_tokens - 密碼重置令牌表
echo   ✓ posts - 帖子表
echo   ✓ post_replies - 帖子回覆表
echo   ✓ post_likes - 帖子點讚表
echo   ✓ repairs - 報修表
echo   ✓ repair_history - 報修歷史記錄表
echo   ✓ polls - 投票活動表
echo   ✓ poll_options - 投票選項表
echo   ✓ votes - 投票記錄表
echo   ✓ market_items - 二手市集商品表
echo   ✓ item_contact_record - 聯絡記錄表
echo   ✓ orders - 訂單表
echo   ✓ order_items - 訂單明細表
echo.
echo 測試帳號：
echo   管理員 - admin / admin123 (角色: ADMIN)
echo   使用者 - user / user123 (角色: USER)
echo   學生 - student / student123 (學號: A1234567)
echo.
echo 您現在可以執行 start-local.bat 啟動應用程式
echo.
pause
