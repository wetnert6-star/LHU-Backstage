#!/bin/bash
# Azure VM 部署腳本

echo "=== LHU Backend Azure 部署腳本 ==="

# 1. 更新系統
echo "1. 更新系統套件..."
sudo apt update && sudo apt upgrade -y

# 2. 安裝 Java 17
echo "2. 安裝 Java 17..."
sudo apt install openjdk-17-jdk -y

# 3. 驗證 Java 安裝
echo "3. 驗證 Java 版本..."
java -version

# 4. 建立應用程式目錄
echo "4. 建立應用程式目錄..."
sudo mkdir -p /opt/lhu-backend
sudo mkdir -p /opt/lhu-backend/uploads
sudo mkdir -p /opt/lhu-backend/logs

# 5. 設定權限
echo "5. 設定目錄權限..."
sudo chown -R $USER:$USER /opt/lhu-backend

# 6. 設定防火牆
echo "6. 設定防火牆規則..."
sudo ufw allow 8087/tcp
sudo ufw --force enable

# 7. 建立 systemd 服務檔案
echo "7. 建立系統服務..."
sudo tee /etc/systemd/system/lhu-backend.service > /dev/null <<EOF
[Unit]
Description=LHU Backend Service
After=network.target

[Service]
Type=simple
User=$USER
Group=$USER
WorkingDirectory=/opt/lhu-backend
ExecStart=/usr/bin/java -jar -Dspring.profiles.active=production /opt/lhu-backend/lhu-backend-0.0.1-SNAPSHOT.jar
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
EOF

# 8. 重新載入 systemd
echo "8. 重新載入 systemd..."
sudo systemctl daemon-reload

# 9. 啟用服務
echo "9. 啟用 LHU Backend 服務..."
sudo systemctl enable lhu-backend

echo "=== 部署腳本執行完成 ==="
echo ""
echo "接下來的步驟："
echo "1. 上傳 JAR 檔案到 /opt/lhu-backend/lhu-backend-0.0.1-SNAPSHOT.jar"
echo "2. 執行: sudo systemctl start lhu-backend"
echo "3. 檢查狀態: sudo systemctl status lhu-backend"
echo "4. 查看日誌: sudo journalctl -u lhu-backend -f"
echo ""
echo "服務將在端口 8087 啟動"
echo "外部存取地址: http://20.78.19.10:8087"
