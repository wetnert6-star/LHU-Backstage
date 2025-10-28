@echo off
REM ========================================
REM 初始化本機 SQL Server 資料庫
REM ========================================

echo.
echo ========================================
echo   初始化本機資料庫 lhu2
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

REM 執行初始化腳本
echo 執行資料庫初始化腳本...
echo.

sqlcmd -S DESKTOP-M21CRKA -U sa -P g23882332 -i init-local-database.sql

if errorlevel 1 (
    echo.
    echo [錯誤] 資料庫初始化失敗
    echo 請檢查：
    echo   1. SQL Server 服務是否執行中
    echo   2. 帳號密碼是否正確
    echo   3. sa 帳號是否啟用
    pause
    exit /b 1
)

echo.
echo ========================================
echo   資料庫初始化完成！
echo ========================================
echo.
echo 您現在可以執行 start-local.bat 啟動應用程式
echo.
pause
