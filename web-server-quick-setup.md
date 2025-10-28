# ====================================================================
# LHU-Backend Web Server 快速配置指令清單
# 服務器: 135.149.112.94 | 用戶: azureuser
# ====================================================================

# 🔧 快速執行版本 - 複製貼上即可

# 1. 系統檢查
cat /etc/lsb-release
whoami
ping -c 2 4.216.184.186

# 2. 安裝 Nginx
sudo apt update
sudo apt install -y nginx
sudo systemctl enable --now nginx

# 3. 防火牆設定
sudo ufw allow 'Nginx Full'
sudo ufw status

# 4. 基本驗證
curl -I http://127.0.0.1
ss -tlnp | grep -E ':80|:443'
nginx -v
sudo nginx -t

# 5. 備份原始配置
sudo cp /etc/nginx/sites-available/default /etc/nginx/sites-available/default.backup.$(date +%Y%m%d_%H%M%S)

# 6. 創建新配置 (手動編輯)
sudo vim /etc/nginx/sites-available/default

# 需要添加的配置內容:
# ====================================
server {
    listen 80 default_server;
    listen [::]:80 default_server;
    server_name 135.149.112.94 localhost;
    
    # 根路徑重定向
    location = / {
        return 301 /lhu/swagger-ui.html;
    }

    # LHU API 反向代理
    location /lhu {
        client_max_body_size 50M;
        proxy_pass http://4.216.184.186:8087/lhu;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # 健康檢查
    location /health {
        proxy_pass http://4.216.184.186:8088/actuator/health;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # 日誌
    access_log /var/log/nginx/lhu_access.log;
    error_log /var/log/nginx/lhu_error.log;
}
# ====================================

# 7. 應用配置
sudo nginx -t
sudo systemctl reload nginx

# 8. 測試
systemctl status nginx --no-pager
curl -I http://localhost/

# 9. 外部測試 (從你的電腦執行)
# curl -X GET "http://135.149.112.94/lhu/auth/captchaImage" -H "accept: */*"

# ====================================================================
# 📋 重要訪問地址
# ====================================================================
# 主頁: http://135.149.112.94/
# API 文檔: http://135.149.112.94/lhu/swagger-ui.html
# 健康檢查: http://135.149.112.94/health

# ====================================================================
# 🔧 常用維護指令
# ====================================================================
# 重新載入: sudo systemctl reload nginx
# 重啟服務: sudo systemctl restart nginx
# 查看日誌: sudo tail -f /var/log/nginx/lhu_error.log
# 檢查配置: sudo nginx -t
