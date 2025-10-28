# Azure 雲端部署完整指南

## 📦 您的部署包已準備完成！

**檔案名稱**: `lhu-backend-deploy-2025-08-19_01-03-37.zip`
**檔案大小**: 60.5 MB
**建立時間**: 2025/8/19 上午 01:03

---

## 🚀 部署步驟

### **第一步：上傳檔案到 Google Drive ✅**

✅ **已完成！** 您的檔案已成功上傳到 Google Drive

**檔案資訊**：
```
檔案ID: 1CpXwOFDYqkVv3MQRjiSDpAtBCiOg9Fio
下載連結: https://drive.usercontent.google.com/download?id=1CpXwOFDYqkVv3MQRjiSDpAtBCiOg9Fio&confirm=t
```

---

### **第二步：取得 SSH 私鑰 ✅**

✅ **已找到！** 您的 SSH 私鑰位於：

**私鑰檔案位置**：
```
AP Server 私鑰: D:\lhu-backend\keys\lhu_app_ap\app_ap
Web Server 私鑰: D:\lhu-backend\keys\lhu_app_web\app_web
資料庫服務器私鑰: D:\lhu-backend\keys\lhu_app_db\app_db
```

**檔案格式確認**: ✅ OpenSSH 私鑰格式正確

---

### **第三步：連接到 Azure AP Server**

**連線資訊**：
- **IP**: 4.216.184.186
- **帳號**: azureuser
- **使用 SSH Key**: /keys/lhu_app_ap/app_ap.pub

```bash
# 使用您的 app_ap 私鑰連接
ssh -i "D:\lhu-backend\keys\lhu_app_ap\app_ap" azureuser@4.216.184.186

# 如果在 Windows PowerShell 中，可能需要使用引號
ssh -i "D:\lhu-backend\keys\lhu_app_ap\app_ap" azureuser@4.216.184.186
```

---

### **第四步：在 Azure Server 上下載和部署**

```bash
# 1. 進入主目錄
cd /home/azureuser

# 2. 下載部署包（已使用您的檔案ID）
curl "https://drive.usercontent.google.com/download?id=1CpXwOFDYqkVv3MQRjiSDpAtBCiOg9Fio&confirm=t" --output lhu-backend-deploy.zip

# 3. 解壓縮
unzip lhu-backend-deploy.zip

# 4. 進入解壓縮目錄
cd lhu-backend-deploy

# 5. 給予執行權限
chmod +x deploy-azure.sh

# 6. 執行部署腳本
./deploy-azure.sh
```

---

### **第四步：配置 Web Server (Nginx)**

**連線到 Web Server**：
- **IP**: 135.149.112.94
- **帳號**: azureuser
- **使用 SSH Key**: /keys/lhu_app_web/app_web.pub

```bash
# 1. 連接到 Web Server
ssh -i your_web_private_key.pem azureuser@135.149.112.94

# 2. 編輯 Nginx 配置
sudo vim /etc/nginx/sites-available/default

# 3. 加入以下配置到 server 區塊內：
location /lhu {
    # 限制 request 最大流量
    client_max_body_size 50M;

    # 反向代理到 AP Server 主機的 8087 Port
    proxy_pass http://4.216.184.186:8087/lhu;

    # 把 IP、Protocol 等 header 都一起送給反向代理的 server
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $http_x_forwarded_proto;
    proxy_set_header Host $host;
}

# 4. 檢查配置並重新載入
sudo nginx -t
sudo systemctl reload nginx
```

---

### **第五步：測試部署**

```bash
# 在 AP Server 上測試本地服務
curl -X GET "http://localhost:8087/lhu/health" -H "accept: */*"

# 測試透過 Web Server 的代理
curl -X GET "http://135.149.112.94/lhu/health" -H "accept: */*"
```

---

### **第六步：訪問應用程式**

- **直接訪問 AP Server**: http://4.216.184.186:8087/lhu/
- **透過 Web Server**: http://135.149.112.94/lhu/
- **Swagger API 文檔**: http://135.149.112.94/lhu/swagger-ui/index.html

---

## 📋 部署包內容

您的部署包包含：
- `lhu-backend-0.0.1-SNAPSHOT.jar` - 應用程式主檔案
- `DockerfileStage` - Docker 建置檔案
- `deploy-azure.sh` - 自動化部署腳本
- `application-stage.properties` - Stage 環境配置

---

## ❗ 重要注意事項

1. **資料庫連線**: 確保 Azure 內網可以連接到 `10.0.0.14:1433`
2. **防火牆**: 確保端口 8087 在 AP Server 上開放
3. **日誌監控**: 部署後檢查 `/home/azureuser/uploads/logs/` 下的日誌
4. **權限設定**: 確保 uploads 目錄有適當權限

---

## 🔧 故障排除

### 如果部署失敗：
```bash
# 檢查 Docker 容器狀態
sudo docker ps -a

# 檢查應用程式日誌
sudo docker logs lhu-backend

# 檢查系統資源
df -h
free -m
```

### 如果服務無法訪問：
```bash
# 檢查端口是否在監聽
netstat -tlnp | grep 8087

# 檢查防火牆狀態
sudo ufw status
```

---

## 💡 下次部署

當您需要更新程式時，只需要：
1. 在本地修改程式碼
2. 執行 `gradlew clean build bootStageJar`
3. 執行 `prepare-deploy.bat`
4. 重複上述部署步驟

---

**部署準備完成！請按照上述步驟進行部署。**
