#!/bin/bash
# 手動應用路由修復的腳本

echo "=== 應用路由修復補丁 ==="

# 1. 更新 nginx 配置
echo "更新 nginx 配置..."
sudo docker exec nginx-proxy bash -c '
cat > /etc/nginx/conf.d/default.conf << EOF
upstream lhu_backend {
    server lhu-backend:8087;
    keepalive 32;
}

server {
    listen 80;
    server_name localhost;
    client_max_body_size 20M;

    # 前端文件
    location / {
        root /usr/share/nginx/html;
        index index.html index.htm;
        try_files \$uri \$uri/ /index.html;
    }

    # API 路徑重寫 (修復關鍵)
    location /api/ {
        rewrite ^/api/(.*)$ /lhu/api/\$1 break;
        proxy_pass http://lhu_backend;
        proxy_set_header Host \$host;
        proxy_set_header X-Real-IP \$remote_addr;
        proxy_set_header X-Forwarded-For \$proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto \$scheme;
        
        # CORS 處理
        add_header Access-Control-Allow-Origin *;
        add_header Access-Control-Allow-Methods "GET, POST, PUT, DELETE, OPTIONS";
        add_header Access-Control-Allow-Headers "Content-Type, Authorization";
        
        if (\$request_method = "OPTIONS") {
            return 204;
        }
    }

    # 原有的 LHU API
    location /lhu/ {
        proxy_pass http://lhu_backend;
        proxy_set_header Host \$host;
        proxy_set_header X-Real-IP \$remote_addr;
        proxy_set_header X-Forwarded-For \$proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto \$scheme;
    }
}
EOF
'

# 2. 重新加載 nginx 配置
echo "重新加載 nginx..."
sudo docker exec nginx-proxy nginx -s reload

# 3. 測試修復
echo "測試 API 路由..."
sleep 3
curl -f "http://localhost/api/auth/captcha" && echo "✅ /api/ 路由修復成功"
curl -f "http://localhost/lhu/api/auth/captcha" && echo "✅ /lhu/api/ 路由正常"

echo "=== 路由修復完成 ==="
