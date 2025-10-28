#!/bin/bash

echo "=== LHU Backend 快速編譯部署腳本 ==="
echo "時間: $(date)"

cd /home/azureuser/lhu-backend

echo "1. 清理舊的編譯檔案..."
gradle clean --console=plain

echo "2. 編譯程式碼..."
gradle compileJava --console=plain

if [ $? -ne 0 ]; then
    echo "❌ 編譯失敗！"
    exit 1
fi

echo "✅ 編譯成功！"

echo "3. 建置 JAR 檔案..."
gradle bootJar --console=plain

if [ $? -ne 0 ]; then
    echo "❌ JAR 建置失敗！"
    exit 1
fi

echo "✅ JAR 建置成功！"

echo "4. 停止現有應用程式..."
pkill -f 'java.*lhu-backend' || true
sleep 3

echo "5. 備份舊版本..."
if [ -f "/home/azureuser/lhu-backend.jar" ]; then
    mv /home/azureuser/lhu-backend.jar "/home/azureuser/lhu-backend.jar.backup.$(date +%Y%m%d_%H%M%S)"
fi

echo "6. 複製新版本..."
cp build/libs/*.jar /home/azureuser/lhu-backend.jar

echo "7. 啟動新版本..."
nohup java -jar /home/azureuser/lhu-backend.jar --spring.profiles.active=azure > /home/azureuser/lhu-backend.log 2>&1 &

echo "8. 等待應用程式啟動..."
sleep 15

echo "9. 檢查應用程式狀態..."
if curl -s http://localhost:8080/api/auth/captcha > /dev/null; then
    echo "✅ 應用程式啟動成功！"
else
    echo "❌ 應用程式啟動可能有問題，請檢查日誌"
    echo "日誌檢查: tail -f /home/azureuser/lhu-backend.log"
fi

echo ""
echo "10. 測試登入功能..."
response=$(curl -s -w "%{http_code}" -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"studentId":"ADMIN001","password":"admin123","captchaCode":"test","captchaUuid":"test"}')

http_code="${response: -3}"
if [ "$http_code" = "200" ]; then
    echo "✅ 登入測試成功！"
else
    echo "⚠️  登入測試回應碼: $http_code"
    echo "可能需要檢查資料庫連接或帳號設定"
fi

echo ""
echo "=== 部署完成 ==="
echo "應用程式地址: http://20.78.19.10:8080"
echo "管理後台: http://20.78.19.10:8080/admin-management-system.html"
echo "日誌位置: /home/azureuser/lhu-backend.log"
echo ""
echo "如需查看即時日誌: tail -f /home/azureuser/lhu-backend.log"
