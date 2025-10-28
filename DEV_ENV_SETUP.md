# 開發環境建立指南（Windows + VS Code + SQL Server）

本文面向新進人員，協助快速在本機完成 LHU Backend 的開發環境建置與驗證。

---

## 系統需求與工具

請先安裝／準備：
- Windows 10/11（PowerShell）
- Git（建議安裝 Git for Windows）
- JDK 17（Adoptium Temurin 或 Oracle JDK 皆可）
- Microsoft SQL Server（Developer 或 Express）與 SQL 工具（sqlcmd/SSMS 任一）
- VS Code（建議安裝 Java Extension Pack、Spring Boot Extension Pack、REST Client）

可選：
- Docker Desktop（若想用 docker-compose 啟動依賴服務）

---

## 1. 取得原始碼

```powershell
# 選擇你要放置專案的資料夾
cd D:\

# 取得程式碼
# 若你已經有資料夾，請改用實際路徑（此 repo 名稱假設為 lhu-backend）
git clone <你的RepoURL> lhu-backend
cd .\lhu-backend
```

---

## 2. 安裝 JDK 17 與環境變數

- 安裝 JDK 17 後，請確認：

```powershell
java -version
# 預期為 17.x
```

- 如需要，設定 JAVA_HOME（視你的安裝路徑調整）：

```powershell
$env:JAVA_HOME = "C:\\Program Files\\Eclipse Adoptium\\jdk-17"  # 範例
$env:Path = "$env:JAVA_HOME\\bin;$env:Path"
```

---

## 3. 安裝與設定 SQL Server

- 啟用 TCP 連線、確保埠 1433 開啟。
- 啟用混合模式（SQL + Windows Authentication）。
- 使用 sa 帳號開發（本機環境，密碼已在本專案的地方使用：`自己的SQL Server 密碼`）。-----------********

建立（或確認存在）資料庫 `lhu`：

```powershell
# 以 sa 登入建立資料庫（若已存在可略過）
sqlcmd -S localhost -U sa -P 自己的SQL Server 密碼 -Q "IF DB_ID('lhu') IS NULL CREATE DATABASE lhu;"
```

初始化資料庫（注意：此腳本會刪除並重建主要資料表）：

```powershell
# 在專案根目錄執行，匯入初始化腳本（包含 UTF-8 內容修正）
sqlcmd -S localhost -U sa -P 自己的SQL Server 密碼 -d lhu -i "D:\\lhu-backend\\database-init-complete-utf8.sql"
```

> 提示：若你曾用舊腳本初始化過，現在已修正 `captcha_codes` 結構：移除 email 欄位、`uuid` 改為 NOT NULL。

---

## 4. 應用程式設定（local profile）

專案已內建 local 開發設定（`application-local.properties`），預設重點：
- Server Port：`8087`
- Context Path：`/lhu`
- 資料庫：連線至 `localhost:1433`、DB `lhu`、sa 帳號
- JPA DDL：`none`（不自動改結構）
- CORS：允許 `http://localhost:*` / `http://127.0.0.1:*`，允許帶憑證

> 若需調整 DB 帳密或 Port，請修改對應的 properties。

---

## 5. 啟動後端（Gradle Wrapper）

以 local profile 啟動：

```powershell
# 在專案根目錄
$env:SPRING_PROFILES_ACTIVE = "local"
.\gradlew.bat bootRun
```

VS Code 使用工作任務（建議）：
- 開啟 VS Code → Terminal → Run Task… → `Spring Boot Run`
- 此任務已設定使用 `.\\gradlew.bat bootRun` 背景執行

啟動完成後，預設網址：
- Base URL（應用）：`http://localhost:8087/lhu`
- API Base：`http://localhost:8087/lhu/api`
- Swagger UI：`http://localhost:8087/lhu/swagger-ui/index.html`

---

## 6. 驗證運行狀態

1) 開啟 Swagger UI：
- 確認能看到 API 文件 `http://localhost:8087/lhu/swagger-ui/index.html`

2) 測試登入流程（管理員）：
- 預設帳號：`admin / admin123`（DB 初始化腳本已建立）
- Captcha 取得：`GET /api/auth/captcha`（回傳 `uuid` 與圖片/碼）
- 登入：`POST /api/auth/login`（攜帶 `studentId`、`password`、`uuid`、`code`）
- 取得 JWT 後帶入 `Authorization: Bearer <token>` 呼叫需授權的 API（例如 `/api/users`、`/api/admin/...` 族群）

3) 快速檢查靜態頁面：
- 管理儀表板：`http://localhost:8087/lhu/admin-dashboard.html`
- 使用者活動查詢：`http://localhost:8087/lhu/admin-user-activity.html?userId=1`
- 二手市集（示例頁）：`http://localhost:8087/lhu/market-system.html`

> 提示：管理端頁面會從 `localStorage` 讀取 `token`。登入後請將 JWT 寫入 `localStorage.setItem('token', 'Bearer ...')` 或在頁面上提供登入流程。

---

## 7. 重要 API 與路徑約定

- 應用 Context Path：`/lhu`（所有前後端請求都要帶上）
- 後端 API Base：`/lhu/api`
- 二手市集 API：`/api/market-items/**`
- 報修系統 API：`/api/repairs/**`
- 使用者管理 API：`/api/users/**`（管理員）
- 管理端使用者活動查詢：`GET /api/admin/users/{id}/activity?limit=20`（管理員）
- Swagger/OpenAPI：`/lhu/swagger-ui/index.html`、`/lhu/v3/api-docs`

CORS（已啟用 Security CORS）：
- 允許 `http://localhost:*`、`http://127.0.0.1:*`，可帶 credentials
- 若需串接外部前端網域，請在 CORS 設定將網域加入 `allowedOriginPatterns`

---

## 8. 常見問題（Troubleshooting）

- 啟動後 500 錯誤（靜態頁打 API）：
  - 確認已登入並在 `localStorage` 設置 `token`（`Authorization: Bearer <JWT>`）。
  - 確認請求路徑帶有 `/lhu` 前綴，例如 `/lhu/api/...`。
  - 若遇到 `NoResourceFoundException` 類似訊息，通常是路徑不正確或未實作；目前已提供 `/api/admin/users/{id}/activity`。

- Captcha 寫入資料庫錯誤：
  - 目前 schema 已統一，`captcha_codes` 無 `email` 欄位且 `uuid` 為 NOT NULL。
  - 若舊資料表殘留請執行：
    ```powershell
    sqlcmd -S localhost -U sa -P 自己的SQL Server 密碼 -d lhu -Q "IF EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_captcha_codes_email') DROP INDEX IX_captcha_codes_email ON captcha_codes; IF EXISTS (SELECT 1 FROM sys.columns WHERE Name = 'email' AND Object_ID = Object_ID('captcha_codes')) ALTER TABLE captcha_codes DROP COLUMN email; ALTER TABLE captcha_codes ALTER COLUMN uuid NVARCHAR(255) NOT NULL;"
    ```

- DB 連線問題：
  - 確認 SQL Server 已啟動、TCP 開啟、埠 1433 未被阻擋。
  - 確認帳密與 DB 名稱與 `application-local.properties` 一致。

- 埠被占用：
  - 調整 `application-local.properties` 的 `server.port=8087`，或釋放該埠。

---

## 9. 進階（可選）

- 使用 Docker 啟動 SQL Server（若 repo 有 `docker-compose.yml` 可自行擴充）：
  - 需先安裝 Docker Desktop
  - 自行撰寫對應的 compose 服務（本專案預設使用本機 SQL Server）

- VS Code 推薦延伸模組：
  - Extension Pack for Java（ms-vscode.vscode-java-pack）
  - Spring Boot Extension Pack（vmware.vscode-boot-dev-pack）
  - REST Client（humao.rest-client）

---

## 10. 快速參考

- Base URL：`http://localhost:8087/lhu`
- API Base：`http://localhost:8087/lhu/api`
- Swagger：`http://localhost:8087/lhu/swagger-ui/index.html`
- Admin 測試帳號：`admin / admin123`
- 本機 DB：`(local) sa / 自己的SQL Server 密碼`，DB 名稱：`lhu`

---

## 11. 後續工作建議

- 若外部前端網域確定，請更新全域 CORS 白名單。
- 前端若仍使用舊路徑（如 `/api/market`），請改為 `/api/market-items`。
- 為公共 API 新增簡單的整合測試與 README 範例呼叫。
