# LHU Backend 部署配置

## 📋 專案資訊
- **專案名稱**: lhu-backend
- **部署日期**: 2025年10月26日
- **Context Path**: /lhu/

## 🖥️ 伺服器配置

### AP Server (Application Server)
- **IP**: 4.216.184.186
- **Port**: 8087 (API), 8088 (Actuator)
- **User**: azureuser
- **應用目錄**: /home/azureuser/lhu-backend
- **上傳目錄**: /home/azureuser/uploads
- **SSH Key**: keys/lhu_app_ap/app_ap

### Web Server (Nginx Reverse Proxy)
- **IP**: 135.149.112.94
- **Port**: 80 (HTTP), 443 (HTTPS)
- **User**: azureuser
- **SSH Key**: keys/lhu_app_web/app_web
- **功能**: Nginx 反向代理到 AP Server

### Database Server
- **IP**: 10.0.0.14
- **Port**: 1433 (SQL Server)
- **Database**: lhu
- **User**: sa
- **SSH Key**: keys/lhu_app_db/app_db

## 🌐 訪問地址

### 直接訪問 AP Server
- Swagger UI: http://4.216.184.186:8087/lhu/swagger-ui.html
- API Base: http://4.216.184.186:8087/lhu
- Health Check: http://4.216.184.186:8088/actuator/health

### 透過 Web Server 訪問（推薦）
- Swagger UI: http://135.149.112.94/lhu/swagger-ui.html
- API Base: http://135.149.112.94/lhu
- Health Check: http://135.149.112.94/health

## 📁 重要檔案

### 部署腳本
- `deploy-ap-server.sh` - 部署到 AP Server 的主要腳本
- `setup-web-server.sh` - 設置 Web Server 的 Nginx 配置
- `quick-deploy.sh` - 快速部署腳本
- `Prepare-Remote-Deploy.ps1` - 準備遠端部署包（PowerShell）

### 配置檔案
- `application-azure.properties` - Azure 環境配置
- `nginx.conf` - Nginx 配置
- `ssh_config` - SSH 連接配置
- `Dockerfile` - 多階段構建 Docker 檔案
- `DockerfileStage` - Stage 環境 Docker 檔案
- `docker-compose.yml` - Docker Compose 配置

### 文檔
- `AZURE_DEPLOYMENT_GUIDE.md` - Azure 部署指南
- `AZURE_QUICK_DEPLOY.md` - Azure 快速部署
- `SSH_DEPLOY_GUIDE.md` - SSH 部署指南
- `web-server-quick-setup.md` - Web Server 快速設置

## 🔧 部署步驟

### 1. 準備本地環境
```powershell
# 生成部署包
.\Prepare-Remote-Deploy.ps1
```

### 2. 上傳到 AP Server
```bash
# 使用 SCP 上傳
scp -i keys/lhu_app_ap/app_ap -r 給遠端部屬用/* azureuser@4.216.184.186:/home/azureuser/lhu-backend/
```

### 3. 部署應用
```bash
# SSH 登入 AP Server
ssh -i keys/lhu_app_ap/app_ap azureuser@4.216.184.186

# 執行部署腳本
cd /home/azureuser/lhu-backend
chmod +x deploy-ap-server.sh
./deploy-ap-server.sh
```

### 4. 設置 Web Server
```bash
# SSH 登入 Web Server
ssh -i keys/lhu_app_web/app_web azureuser@135.149.112.94

# 上傳並執行設置腳本
chmod +x setup-web-server.sh
./setup-web-server.sh
```

## 🐳 Docker 部署

### 構建映像
```bash
# 使用 Dockerfile (多階段構建)
docker build -t lhu-backend:latest .

# 使用 DockerfileStage (預構建 JAR)
./gradlew bootStageJar
docker build -f DockerfileStage -t lhu-backend:stage .
```

### 運行容器
```bash
docker run -d \
  --name lhu-backend \
  -p 8087:8087 \
  -p 8088:8088 \
  -v /home/azureuser/uploads:/uploads \
  lhu-backend:stage
```

## 📊 監控與日誌

### 查看應用日誌
```bash
# Docker 日誌
sudo docker logs -f lhu-backend

# 應用日誌
tail -f /home/azureuser/uploads/logs/*.log
```

### 查看 Nginx 日誌
```bash
# Web Server 上
sudo tail -f /var/log/nginx/lhu_access.log
sudo tail -f /var/log/nginx/lhu_error.log
```

### 健康檢查
```bash
# 本地檢查
curl http://localhost:8087/lhu/auth/captchaImage

# 遠端檢查
curl http://4.216.184.186:8087/lhu/auth/captchaImage
curl http://135.149.112.94/lhu/auth/captchaImage
```

## 🔐 SSH 金鑰管理

### 金鑰位置
- AP Server: `keys/lhu_app_ap/`
- Web Server: `keys/lhu_app_web/`
- Database Server: `keys/lhu_app_db/`

### 使用 SSH Config
```bash
# 複製 ssh_config 到 ~/.ssh/config
cat ssh_config >> ~/.ssh/config

# 連接範例
ssh lhu-ap
ssh lhu-web
ssh lhu-db
```

## ⚠️ 注意事項

1. **資料庫密碼**: 請在 `application-azure.properties` 中設置正確的資料庫密碼
2. **SSH 金鑰權限**: 確保金鑰檔案權限為 600
   ```bash
   chmod 600 keys/*/app_*
   ```
3. **防火牆規則**: 確保 Azure NSG 允許必要的端口
4. **HTTPS**: 建議在生產環境配置 SSL 憑證
5. **備份**: 定期備份資料庫和上傳檔案

## 🚀 快速命令參考

### PowerShell (本地 Windows)
```powershell
# 準備部署包
.\Prepare-Remote-Deploy.ps1

# 測試 API
.\test-api.ps1

# 檢查 Swagger
.\check-swagger.ps1
```

### Bash (遠端 Linux)
```bash
# 快速部署
./quick-deploy.sh

# 診斷問題
./diagnose-502.sh

# 修復 502 錯誤
./quick-fix-502.sh
```

## 📞 故障排除

### 502 Bad Gateway
```bash
# 檢查 AP Server 是否運行
sudo docker ps | grep lhu-backend

# 檢查網路連通性
ping 4.216.184.186

# 重啟 Nginx
sudo systemctl restart nginx
```

### 資料庫連接失敗
```bash
# 檢查資料庫連接
telnet 10.0.0.14 1433

# 檢查配置
cat application-azure.properties | grep datasource
```

### Docker 容器問題
```bash
# 查看容器日誌
sudo docker logs lhu-backend

# 重啟容器
sudo docker restart lhu-backend

# 重新部署
./deploy-ap-server.sh
```

---

**最後更新**: 2025年10月26日
**維護者**: LHU Backend Team
