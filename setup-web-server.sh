#!/bin/bash

# ====================================================================
# LHU-Backend Web Server 完整配置指令清單
# 服務器: 135.149.112.94 (Web Server)
# 用戶: azureuser
# 用途: 設定 Nginx 反向代理到 AP Server (4.216.184.186:8087)
# ====================================================================

echo "🌐 開始配置 LHU-Backend Web Server..."
echo "📅 執行日期: $(date)"
echo "🖥️  服務器: 135.149.112.94"
echo "👤 用戶: azureuser"
echo ""

# ====================================================================
# 第一步：系統環境檢查
# ====================================================================

echo "📋 步驟 1: 系統環境檢查"
echo "----------------------------------------"

# 檢查作業系統版本
echo "檢查 Ubuntu 版本:"
cat /etc/lsb-release

echo ""
echo "檢查當前用戶:"
whoami

echo ""
echo "檢查網路連接:"
ping -c 2 4.216.184.186 || echo "⚠️ 警告: 無法 ping 到 AP Server"

echo ""

# ====================================================================
# 第二步：安裝和配置 Nginx
# ====================================================================

echo "📦 步驟 2: 安裝和配置 Nginx"
echo "----------------------------------------"

echo "更新套件索引..."
sudo apt update

echo "安裝 Nginx..."
sudo apt install -y nginx

echo "設為開機自動啟動並立刻啟動..."
sudo systemctl enable --now nginx

echo "檢查 Nginx 狀態:"
systemctl status nginx --no-pager

echo ""

# ====================================================================
# 第三步：防火牆配置
# ====================================================================

echo "🔥 步驟 3: 防火牆配置"
echo "----------------------------------------"

echo "查看 UFW 應用程式規則:"
sudo ufw app list

echo "放行 HTTP/HTTPS (80/443 端口)..."
sudo ufw allow 'Nginx Full'

echo "檢查防火牆狀態:"
sudo ufw status

echo ""

# ====================================================================
# 第四步：Nginx 基本驗證
# ====================================================================

echo "✅ 步驟 4: Nginx 基本驗證"
echo "----------------------------------------"

echo "測試 Nginx 預設頁:"
curl -I http://127.0.0.1

echo ""
echo "確認監聽端口:"
ss -tlnp | grep -E ':80|:443'

echo ""
echo "檢查 Nginx 版本與配置語法:"
nginx -v
sudo nginx -t

echo ""

# ====================================================================
# 第五步：備份原始配置
# ====================================================================

echo "💾 步驟 5: 備份原始 Nginx 配置"
echo "----------------------------------------"

# 備份原始 default 配置
sudo cp /etc/nginx/sites-available/default /etc/nginx/sites-available/default.backup.$(date +%Y%m%d_%H%M%S)

echo "已備份原始 default 配置檔"

echo ""

# ====================================================================
# 第六步：創建新的 Nginx 配置
# ====================================================================

echo "⚙️ 步驟 6: 創建 LHU-Backend Nginx 配置"
echo "----------------------------------------"

# 創建新的 Nginx 配置檔案
sudo tee /etc/nginx/sites-available/default > /dev/null << 'EOF'
##
# LHU-Backend Nginx Configuration
# You should look at the following URL's in order to determine a solid baseline
# for setting up your reverse proxy configuration.
##

server {
    listen 80 default_server;
    listen [::]:80 default_server;

    # Server configuration
    server_name 135.149.112.94 localhost;
    
    # 根路徑重定向到 Swagger UI
    location = / {
        return 301 /lhu/swagger-ui.html;
    }

    # LHU Backend API 反向代理配置
    location /lhu {
        # 限制 request 最大流量 (50MB)
        client_max_body_size 50M;
        
        # 反向代理到 AP Server 主機的 8087 Port
        proxy_pass http://4.216.184.186:8087/lhu;
        
        # 設定代理標頭
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # 處理 WebSocket 升級 (如果需要)
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        
        # 超時設定
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }

    # Health check endpoint
    location /health {
        proxy_pass http://4.216.184.186:8088/actuator/health;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # 預設錯誤頁面
    error_page 404 /404.html;
    error_page 500 502 503 504 /50x.html;
    location = /50x.html {
        root /usr/share/nginx/html;
    }

    # 日誌配置
    access_log /var/log/nginx/lhu_access.log;
    error_log /var/log/nginx/lhu_error.log;
}
EOF

echo "✅ Nginx 配置檔已創建"

echo ""

# ====================================================================
# 第七步：驗證和應用配置
# ====================================================================

echo "🔍 步驟 7: 驗證和應用配置"
echo "----------------------------------------"

echo "檢查 Nginx 配置語法:"
if sudo nginx -t; then
    echo "✅ 配置語法正確"
    
    echo ""
    echo "重新載入 Nginx 配置:"
    sudo systemctl reload nginx
    
    echo "✅ Nginx 配置已重新載入"
else
    echo "❌ 配置語法錯誤，請檢查配置檔"
    exit 1
fi

echo ""

# ====================================================================
# 第八步：服務狀態檢查
# ====================================================================

echo "📊 步驟 8: 服務狀態檢查"
echo "----------------------------------------"

echo "Nginx 服務狀態:"
systemctl status nginx --no-pager

echo ""
echo "監聽端口狀態:"
ss -tlnp | grep -E ':80|:443'

echo ""

# ====================================================================
# 第九步：連線測試
# ====================================================================

echo "🧪 步驟 9: 連線測試"
echo "----------------------------------------"

echo "測試本地 Nginx 響應:"
curl -I http://localhost/ 2>/dev/null | head -5

echo ""
echo "測試代理轉發功能 (如果 AP Server 正在運行):"
echo "請求: http://localhost/lhu/auth/captchaImage"

# 嘗試測試代理功能
if curl -s -m 10 http://localhost/lhu/auth/captchaImage > /dev/null; then
    echo "✅ 代理轉發正常"
else
    echo "⚠️ 代理轉發測試失敗 (可能 AP Server 未運行)"
fi

echo ""

# ====================================================================
# 第十步：完成總結
# ====================================================================

echo "🎉 步驟 10: 配置完成總結"
echo "========================================"
echo ""
echo "✅ Web Server 配置完成！"
echo ""
echo "📋 配置摘要:"
echo "   - Nginx 已安裝並啟動"
echo "   - 防火牆已配置 (允許 HTTP/HTTPS)"
echo "   - 反向代理已設定 (指向 4.216.184.186:8087)"
echo "   - 配置檔已備份"
echo ""
echo "🌐 訪問地址:"
echo "   - 主頁 (自動重定向): http://135.149.112.94/"
echo "   - API 文檔: http://135.149.112.94/lhu/swagger-ui.html"
echo "   - 健康檢查: http://135.149.112.94/health"
echo ""
echo "📁 重要檔案位置:"
echo "   - Nginx 配置: /etc/nginx/sites-available/default"
echo "   - 備份配置: /etc/nginx/sites-available/default.backup.*"
echo "   - 訪問日誌: /var/log/nginx/lhu_access.log"
echo "   - 錯誤日誌: /var/log/nginx/lhu_error.log"
echo ""
echo "🔧 常用管理指令:"
echo "   - 重新載入配置: sudo systemctl reload nginx"
echo "   - 重啟服務: sudo systemctl restart nginx"
echo "   - 查看日誌: sudo tail -f /var/log/nginx/lhu_error.log"
echo "   - 檢查配置: sudo nginx -t"
echo ""
echo "⚠️ 注意事項:"
echo "   1. 確保 AP Server (4.216.184.186:8087) 正在運行"
echo "   2. 如需 HTTPS，請配置 SSL 憑證"
echo "   3. 定期檢查日誌檔案"
echo ""
echo "🎯 下一步:"
echo "   1. 測試所有 API 端點"
echo "   2. 檢查日誌檔案"
echo "   3. 考慮設定 HTTPS (SSL)"
echo ""

# ====================================================================
# 第十一步：提供測試指令
# ====================================================================

echo "🧪 測試指令範例:"
echo "========================================"
echo ""
echo "# 從外部測試 Web Server"
echo "curl -X GET \"http://135.149.112.94/lhu/auth/captchaImage\" -H \"accept: */*\""
echo ""
echo "# 檢查 Nginx 日誌"
echo "sudo tail -f /var/log/nginx/lhu_access.log"
echo "sudo tail -f /var/log/nginx/lhu_error.log"
echo ""
echo "# 重新載入配置 (修改後)"
echo "sudo nginx -t && sudo systemctl reload nginx"
echo ""

echo "🏁 Web Server 配置腳本執行完成！"
