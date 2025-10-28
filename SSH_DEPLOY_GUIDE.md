# SSH 連接和部署指令

## 🔑 SSH 私鑰檢查清單 ✅

✅ **已找到您的私鑰！**

### 私鑰位置：
- **AP Server**: `D:\lhu-backend\keys\lhu_app_ap\app_ap`
- **Web Server**: `D:\lhu-backend\keys\lhu_app_web\app_web`
- **資料庫服務器**: `D:\lhu-backend\keys\lhu_app_db\app_db`

### 檔案格式: ✅ OpenSSH 私鑰格式正確

---

## 🚀 部署指令（一鍵執行）

### 步驟 1: SSH 連接到 Azure AP Server
```bash
# 使用您找到的私鑰連接
ssh -i "D:\lhu-backend\keys\lhu_app_ap\app_ap" azureuser@4.216.184.186
```

### 步驟 2: 在 Azure 服務器上執行（複製貼上即可）
```bash
# 下載並執行完整部署腳本
curl "https://drive.usercontent.google.com/download?id=1CpXwOFDYqkVv3MQRjiSDpAtBCiOg9Fio&confirm=t" --output lhu-backend-deploy.zip && \
unzip -o lhu-backend-deploy.zip && \
cd lhu-backend-deploy && \
chmod +x deploy-azure-complete.sh && \
./deploy-azure-complete.sh
```

---

## 🔍 疑難排解

### 如果 SSH 連接失敗：
1. 檢查私鑰權限：
```bash
chmod 600 your_private_key
```

2. 測試連接：
```bash
ssh -i your_private_key -v azureuser@4.216.184.186
```

### 如果私鑰不存在：
1. 聯絡系統管理員
2. 檢查 Azure Key Vault
3. 查看其他專案目錄

### 常見私鑰位置：
- `C:\Users\您的用戶名\.ssh\`
- 專案根目錄
- 桌面或下載資料夾
- 其他雲端服務專案資料夾

---

## ✅ 部署完成後的檢查

部署完成後，您可以訪問：
- **健康檢查**: http://4.216.184.186:8087/lhu/health
- **Swagger API**: http://135.149.112.94/lhu/swagger-ui/index.html
- **直接 API**: http://4.216.184.186:8087/lhu/swagger-ui/index.html
