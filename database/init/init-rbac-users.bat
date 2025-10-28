@echo off
chcp 65001 >nul
echo ========================================
echo 校園APP RBAC測試帳號初始化工具
echo ========================================
echo.

REM 設定資料庫連線資訊
set DB_SERVER=localhost
set DB_NAME=lhu_backend
set DB_USER=sa
set DB_PASS=Passw0rd

echo 📋 資料庫設定:
echo   伺服器: %DB_SERVER%
echo   資料庫: %DB_NAME%
echo   使用者: %DB_USER%
echo.

echo ⚠️  警告: 此操作將清除現有測試帳號並重新建立 R1-R5 測試帳號
echo.
set /p confirm=確定要繼續嗎? (Y/N): 

if /i not "%confirm%"=="Y" (
    echo 操作已取消
    pause
    exit /b
)

echo.
echo 🔄 開始執行 SQL 腳本...
echo.

sqlcmd -S %DB_SERVER% -d %DB_NAME% -U %DB_USER% -P %DB_PASS% -i "create-rbac-users.sql" -o "rbac-init-result.log"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo ✅ 測試帳號建立成功!
    echo ========================================
    echo.
    echo 📋 測試帳號清單:
    echo   🏛️  R1 系統管理員: admin / admin123
    echo   🧑‍💼 R2 校級管理員: campus / campus123
    echo   🏢 R3 單位管理員: dept / dept123
    echo   👨‍🏫 R4 教師職員: teacher / teacher123
    echo   🎒 R5 學生: student / student123
    echo   🔧 測試帳號: 123 / 123
    echo.
    echo 🌐 管理後台: http://localhost:8087/lhu/admin-dashboard.html
    echo.
    echo 📄 詳細日誌已儲存至: rbac-init-result.log
    echo.
) else (
    echo.
    echo ========================================
    echo ❌ 執行失敗!
    echo ========================================
    echo.
    echo 請檢查:
    echo 1. SQL Server 是否正在運行
    echo 2. 資料庫連線資訊是否正確
    echo 3. rbac-init-result.log 檔案中的錯誤訊息
    echo.
)

pause
