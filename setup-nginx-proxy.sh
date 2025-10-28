#!/bin/bash

# LHU Backend Nginx 配置腳本 - Web Server
# 用於在 Web Server (135.149.112.94) 上配置反向代理

set -e

echo "=== 配置 Nginx 反向代理 ==="

# 備份原始配置
echo "1. 備份原始 Nginx 配置..."
sudo cp /etc/nginx/sites-available/default /etc/nginx/sites-available/default.backup.$(date +%Y%m%d_%H%M%S)

# 創建新的配置內容
echo "2. 創建 Nginx 配置..."
cat << 'EOF' | sudo tee /etc/nginx/sites-available/default
server {
    listen 80 default_server;
    listen [::]:80 default_server;

    root /var/www/html;
    index index.html index.htm index.nginx-debian.html;

    server_name _;

    # LHU Backend API 反向代理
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

        # 處理 CORS
        proxy_set_header Access-Control-Allow-Origin *;
        proxy_set_header Access-Control-Allow-Methods "GET, POST, PUT, DELETE, OPTIONS";
        proxy_set_header Access-Control-Allow-Headers "Content-Type, Authorization";

        # 超時設定
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }

    # 靜態文件服務
    location / {
        try_files $uri $uri/ =404;
    }

    # 處理 favicon.ico
    location = /favicon.ico {
        log_not_found off;
        access_log off;
    }

    # 處理 robots.txt
    location = /robots.txt {
        log_not_found off;
        access_log off;
        allow all;
    }

    # 拒絕 .htaccess 文件
    location ~ /\.ht {
        deny all;
    }
}
EOF

# 測試配置
echo "3. 測試 Nginx 配置..."
sudo nginx -t

# 重載 Nginx
echo "4. 重載 Nginx..."
sudo systemctl reload nginx

# 檢查 Nginx 狀態
echo "5. 檢查 Nginx 狀態..."
sudo systemctl status nginx --no-pager

echo "=== Nginx 配置完成 ==="
echo ""
echo "測試 URL:"
echo "- 直接訪問 AP Server: http://4.216.184.186:8087/lhu/swagger-ui.html"
echo "- 透過 Web Server: http://135.149.112.94/lhu/swagger-ui.html"
echo ""
echo "API 測試:"
echo "curl -X GET http://135.149.112.94/lhu/auth/captchaImage"
