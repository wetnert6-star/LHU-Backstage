#!/bin/bash

# LHU Backend 快速部署腳本
# 適用於 AP Server 和 Web Server 的完整部署流程

echo "=== LHU Backend 快速部署 ==="
echo ""
echo "選擇部署選項:"
echo "1) 僅部署到 AP Server (4.216.184.186)"
echo "2) 僅配置 Web Server Nginx (135.149.112.94)" 
echo "3) 完整部署 (AP Server + Web Server)"
echo ""

read -p "請選擇 (1-3): " choice

case $choice in
    1)
        echo "開始部署到 AP Server..."
        ssh -i /keys/lhu_app_ap/app_ap.pub azureuser@4.216.184.186 << 'ENDSSH'
            cd /home/azureuser/lhu-backend
            chmod +x deploy-ap-server.sh
            ./deploy-ap-server.sh
ENDSSH
        echo "AP Server 部署完成！"
        ;;
    2)
        echo "開始配置 Web Server..."
        ssh -i /keys/lhu_app_web/app_web.pub azureuser@135.149.112.94 << 'ENDSSH'
            cd /home/azureuser/lhu-backend
            chmod +x setup-nginx-proxy.sh
            ./setup-nginx-proxy.sh
ENDSSH
        echo "Web Server 配置完成！"
        ;;
    3)
        echo "開始完整部署..."
        
        # 部署到 AP Server
        echo "1/2 部署到 AP Server..."
        ssh -i /keys/lhu_app_ap/app_ap.pub azureuser@4.216.184.186 << 'ENDSSH'
            cd /home/azureuser/lhu-backend
            chmod +x deploy-ap-server.sh
            ./deploy-ap-server.sh
ENDSSH
        
        # 配置 Web Server
        echo "2/2 配置 Web Server..."
        ssh -i /keys/lhu_app_web/app_web.pub azureuser@135.149.112.94 << 'ENDSSH'
            cd /home/azureuser/lhu-backend
            chmod +x setup-nginx-proxy.sh
            ./setup-nginx-proxy.sh
ENDSSH
        
        echo "完整部署完成！"
        ;;
    *)
        echo "無效選擇，結束部署。"
        exit 1
        ;;
esac

echo ""
echo "=== 部署結果 ==="
echo "直接訪問 (AP Server): http://4.216.184.186:8087/lhu/swagger-ui.html"
echo "透過 Web Server 訪問: http://135.149.112.94/lhu/swagger-ui.html"
echo ""
echo "API 測試:"
echo "curl -X GET http://135.149.112.94/lhu/auth/captchaImage"
