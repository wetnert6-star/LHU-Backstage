#!/bin/bash

echo "=== AP Server 502 錯誤診斷腳本 ==="
echo ""

echo "1. 檢查 Docker 容器狀態："
sudo docker ps | grep lhu-backend

echo ""
echo "2. 檢查容器端口映射："
sudo docker port lhu-backend

echo ""
echo "3. 測試本地連接（容器內部）："
echo "測試 localhost:8087..."
curl -I http://localhost:8087/lhu/api/auth/captcha 2>/dev/null && echo "✅ localhost:8087 連接成功" || echo "❌ localhost:8087 連接失敗"

echo ""
echo "4. 測試外部 IP 連接："
echo "測試 4.216.184.186:8087..."
curl -I http://4.216.184.186:8087/lhu/api/auth/captcha 2>/dev/null && echo "✅ 外部 IP 連接成功" || echo "❌ 外部 IP 連接失敗"

echo ""
echo "5. 檢查端口監聽狀況："
echo "檢查 8087 端口..."
sudo netstat -tlnp | grep :8087 && echo "✅ 端口 8087 正在監聽" || echo "❌ 端口 8087 未監聽"

echo ""
echo "6. 檢查防火牆規則："
echo "檢查 ufw 狀態..."
sudo ufw status

echo ""
echo "7. 檢查 iptables 規則："
echo "檢查 iptables DOCKER 鏈..."
sudo iptables -t nat -L DOCKER

echo ""
echo "8. 測試 Docker 容器網路："
echo "從容器內部測試..."
sudo docker exec lhu-backend curl -I http://localhost:8087/lhu/api/auth/captcha 2>/dev/null && echo "✅ 容器內部連接成功" || echo "❌ 容器內部連接失敗"

echo ""
echo "9. 檢查應用程式日誌（最後 20 行）："
sudo docker logs --tail 20 lhu-backend

echo ""
echo "=== 診斷完成 ==="
echo ""
echo "💡 如果外部 IP 連接失敗，請檢查："
echo "   - Docker 運行命令是否包含 -p 8087:8087"
echo "   - 防火牆是否允許 8087 端口"
echo "   - Azure 安全組是否開放 8087 端口"
