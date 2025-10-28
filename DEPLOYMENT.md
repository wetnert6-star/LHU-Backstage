# LHU Backend 部署指南

本指南說明如何在本機與遠端（Docker）環境部署與啟動本專案，並列出必要環境變數與常見問題排除。

> 重點：本機開發不受「給遠端部屬用」影響；遠端 Docker 使用 `application-docker.properties` 與環境變數；Flyway 負責資料表遷移，Hibernate 停用自動建表。

---

## 1) 本機啟動（Gradle + Spring Boot）

- 預設埠：8087
- 預設 context-path：/lhu
- Profiles：
  - `application.properties`（預設，SQL Server，Flyway=False）
  - `application-local.properties`（H2 記憶體）
  - `application-local-sqlserver.properties`（本機 SQL Server）
  - `application-local-h2.properties`（H2 記憶體，簡化）

在 VS Code 任務清單中已提供「Spring Boot Run」，或以 PowerShell 執行（選一）：

```powershell
# 預設 profile（application.properties）
./gradlew.bat bootRun

# 使用 H2（建議快速驗證介面）
./gradlew.bat bootRun -Dspring.profiles.active=local-h2

# 使用本機 SQL Server
./gradlew.bat bootRun -Dspring.profiles.active=local-sqlserver
```

---

## 2) 遠端（或本機）Docker 部署

目錄：`給遠端部屬用/`

- Dockerfile：多階段建置，容器內使用 profile `docker`
- docker-compose.yml：包含 `lhu-backend`、`sqlserver`、`nginx`、`db-init`
  - `db-init`：用 mssql-tools 在 SQL Server 啟動後，建立 `lhu` 資料庫（若不存在）
  - Spring Boot 後端再由 Flyway 進行資料表遷移

### 2.1 必要條件
- 安裝 Docker / Docker Desktop
- Windows PowerShell 使用者請在「給遠端部屬用」目錄內執行

### 2.2 一鍵啟動

```powershell
cd "給遠端部屬用"
# 先建置與啟動（背景模式）
docker compose up -d --build

# 查看容器狀態
docker compose ps

# 查看後端日誌（如需排錯）
docker logs -f lhu-backend-app
```

啟動完成後，後端會在 http://localhost:8087/lhu 提供服務。

### 2.3 可調環境變數（docker-compose.yml）

- 後端
  - `SPRING_PROFILES_ACTIVE=docker`
  - `SPRING_DATASOURCE_URL=jdbc:sqlserver://sqlserver:1433;databaseName=lhu;encrypt=false;trustServerCertificate=true`
  - `SPRING_DATASOURCE_USERNAME=sa`
  - `SPRING_DATASOURCE_PASSWORD=YourPassword123!`（請換成安全值）
  - `SPRING_FLYWAY_ENABLED=true`
  - `SPRING_JPA_HIBERNATE_DDL_AUTO=none`
- SQL Server
  - `SA_PASSWORD=YourPassword123!`（請與上方一致且強度足夠）

### 2.4 檔案/日誌對應
- `./給遠端部屬用/uploads` 對應容器內 `/app/uploads`（上傳檔案）
- `./給遠端部屬用/logs` 對應容器內 `/app/logs`（應用日誌）

---

## 3) Profile 與設定說明

- `src/main/resources/application-docker.properties`
  - 啟用 Flyway（遷移資料表）、停用 Hibernate 自動建表
  - 以環境變數提供資料庫連線（URL/帳號/密碼）
  - 統一檔案上傳路徑 `/app/uploads`

- `src/main/resources/application.properties`
  - 本機預設；Flyway 停用（避免本機未準備好 DB 時報錯）

> 注意：`給遠端部屬用/application-azure.properties` 為舊系統樣板，含敏感字串，不會被 Docker/本機啟動使用，建議清除或改為環境變數管理。

---

## 4) 常見問題（FAQ）

- 問：Compose 啟動後，後端無法連線 SQL Server？
  - 檢查 `db-init` 是否成功執行建立 DB：`docker logs lhu-db-init`
  - 確認 `SPRING_DATASOURCE_URL` 的 `databaseName=lhu` 與 `SA_PASSWORD` 是否一致

- 問：Flyway 報表不存在或遷移失敗？
  - 確認 `SPRING_FLYWAY_ENABLED=true` 並且容器映像有包含 `src/main/resources/db/migration`
  - 若曾手動改表，需同步調整遷移或設定 baseline

- 問：要關閉 Swagger 在正式環境？
  - 在 Docker 環境新增環境變數：
    - `SPRINGDOC_API_DOCS_ENABLED=false`
    - `SPRINGDOC_SWAGGER_UI_ENABLED=false`

---

## 5) 清理/停止

```powershell
cd "給遠端部屬用"
# 停止
docker compose down

# 連資料清掉（包含 SQL Server Volume）
docker compose down -v
```

---

## 6) 安全建議
- 務必更換預設 `SA_PASSWORD` 與 DB 密碼
- JWT 金鑰、郵件密碼等請以環境變數注入，不要硬編碼在檔案中
- 正式環境建議關閉 Swagger UI
