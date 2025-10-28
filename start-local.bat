@echo off
REM ========================================
REM LHU Backend - 本機啟動腳本
REM ========================================

echo.
echo ========================================
echo   LHU Backend - Local Development
echo ========================================
echo.

REM 檢查 Java 版本
echo [1/4] 檢查 Java 環境...
java -version 2>&1 | findstr /i "version" > nul
if errorlevel 1 (
    echo [錯誤] 找不到 Java，請確認已安裝 JDK 17 或更高版本
    exit /b 1
)
java -version
echo.

REM 檢查 SQL Server 連線
echo [2/4] 檢查 SQL Server 連線...
sqlcmd -S DESKTOP-M21CRKA -U sa -P g23882332 -d lhu2 -Q "SELECT 'Connected' AS Status" > nul 2>&1
if errorlevel 1 (
    echo [警告] 無法連線到 SQL Server，請確認：
    echo   - SQL Server 服務是否執行中
    echo   - 資料庫 lhu2 是否已建立
    echo   - 帳號密碼是否正確
    echo.
    echo 是否繼續啟動？ (Y/N)
    set /p continue=
    if /i not "%continue%"=="Y" exit /b 1
) else (
    echo [成功] SQL Server 連線正常
)
echo.

REM 建立 uploads 目錄
echo [3/4] 建立檔案上傳目錄...
if not exist "uploads" mkdir uploads
echo [成功] 檔案上傳目錄: %CD%\uploads
echo.

REM 啟動應用程式
echo [4/4] 啟動 LHU Backend...
echo.
echo ========================================
echo   啟動中，請稍候...
echo ========================================
echo.

gradlew.bat bootRun --args="--spring.profiles.active=local-sqlserver"

REM 如果啟動失敗
if errorlevel 1 (
    echo.
    echo [錯誤] 應用程式啟動失敗
    echo 請檢查上方錯誤訊息
    pause
    exit /b 1
)
