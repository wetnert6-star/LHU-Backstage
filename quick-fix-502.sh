#!/bin/bash

# 快速修復指令 - 手動執行版本
# 在 Azure VM 上執行這些指令來修復 502 錯誤

echo "=== Azure 502 錯誤快速修復指令 ==="
echo ""

# 1. 進入工作目錄
cd /home/azureuser/lhu-backend

# 2. 刪除重複的 ApiController 檔案
echo "步驟 1: 刪除重複的控制器檔案"
find src/main/java -name "*ApiController.java" -type f -delete
echo "✅ 重複的 ApiController 檔案已刪除"

# 3. 確認控制器檔案
echo ""
echo "步驟 2: 確認現有的控制器檔案"
find src/main/java -name "*Controller.java" -type f | sort
echo ""

# 4. 重新編譯
echo "步驟 3: 重新編譯應用程式"
./gradlew clean
./gradlew assemble

if [ $? -eq 0 ]; then
    echo "✅ 編譯成功"
else
    echo "❌ 編譯失敗"
    exit 1
fi

# 5. 建立新的 Docker 映像檔
echo ""
echo "步驟 4: 建立 Docker 映像檔"
export ACR_IMAGE_TAG="fixed-$(date +'%Y-%m-%d_%H-%M-%S')"
sudo docker build -f DockerfileStage -t lhu-backend:$ACR_IMAGE_TAG .

if [ $? -eq 0 ]; then
    echo "✅ Docker 映像檔建立成功: lhu-backend:$ACR_IMAGE_TAG"
else
    echo "❌ Docker 映像檔建立失敗"
    exit 1
fi

# 6. 停止舊容器
echo ""
echo "步驟 5: 停止舊容器"
sudo docker stop lhu-backend 2>/dev/null || true
sudo docker rm -f lhu-backend 2>/dev/null || true
echo "✅ 舊容器已停止並移除"

# 7. 啟動新容器
echo ""
echo "步驟 6: 啟動新容器"
sudo docker run -d \
  --name lhu-backend \
  -p 8087:8087 \
  -v /home/azureuser/uploads:/uploads \
  -v /home/azureuser/uploads/logs:/uploads/logs \
  --restart unless-stopped \
  lhu-backend:$ACR_IMAGE_TAG

if [ $? -eq 0 ]; then
    echo "✅ 新容器已啟動"
else
    echo "❌ 容器啟動失敗"
    exit 1
fi

# 8. 等待啟動
echo ""
echo "步驟 7: 等待應用程式啟動..."
sleep 20

# 9. 檢查狀態
echo ""
echo "步驟 8: 檢查應用程式狀態"
sudo docker ps --filter "name=lhu-backend"

# 10. 檢查日誌
echo ""
echo "步驟 9: 檢查最新日誌"
sudo docker logs --tail 20 lhu-backend

# 11. 測試 API
echo ""
echo "步驟 10: 測試 API"
echo "測試 captcha API..."
curl -X GET "http://localhost:8087/lhu/api/auth/captcha" -w "\nHTTP Status: %{http_code}\n"

echo ""
echo "=== 修復完成 ==="
echo "如果看到 HTTP Status: 200，表示修復成功！"
