#!/bin/bash

# 修正版本的 AP Server 部署腳本
echo "🚀 修正版本 - 開始部署到 AP Server..."

# 設置嚴格錯誤處理
set -e
set -o pipefail

# 基本配置
AP_SERVER="4.216.184.186"
WEB_SERVER="135.149.112.94"
USERNAME="azureuser"
PROJECT_NAME="lhu-backend"

echo "📋 配置檢查："
echo "   AP Server: $AP_SERVER"
echo "   Web Server: $WEB_SERVER"
echo "   用戶名: $USERNAME"
echo "   專案名稱: $PROJECT_NAME"
echo ""

# 使用正確的構建和部署順序
COMMANDS=$(cat << 'EOF'
# 清理之前的安裝
echo "🧹 清理之前的安裝..."
sudo docker system prune -f || true
sudo rm -rf lhu-backend || true
cd /home/azureuser

# 下載並解壓專案
echo "📦 下載專案檔案..."
curl -L "https://drive.usercontent.google.com/download?id=1Z_LLdob3g1tlLFcag3-vI9Cdj6UADLLV&confirm=t" --output lhu-backend.zip
unzip -o lhu-backend.zip
cd lhu-backend

# 確認專案結構
echo "📁 確認專案結構..."
ls -la

# 正確的構建順序
echo "🏗️ 開始構建專案..."
echo "步驟 1: 清理"
gradle clean || { echo "❌ Clean 失敗"; exit 1; }

echo "步驟 2: 完整構建"
gradle build -x test --stacktrace || { echo "❌ Build 失敗"; exit 1; }

echo "步驟 3: 創建 Stage JAR"
gradle bootStageJar --stacktrace || { echo "❌ Stage JAR 創建失敗"; exit 1; }

# 驗證 JAR 文件
echo "🔍 驗證構建結果..."
if [ -f "build/libs/Stage/lhu-backend-stage.jar" ]; then
    echo "✅ Stage JAR 創建成功"
    ls -la build/libs/Stage/
else
    echo "❌ Stage JAR 文件未找到"
    ls -la build/libs/
    exit 1
fi

# 創建必要目錄
echo "📁 創建上傳目錄..."
sudo mkdir -p /home/azureuser/uploads/logs
sudo chown -R azureuser:azureuser /home/azureuser/uploads
sudo chmod -R 755 /home/azureuser/uploads

# 設置 Docker 變數
export ACR_IMAGE_NAME=lhu-backend
export ACR_IMAGE_TAG="$(date +'%Y%m%d_%H%M%S')"

# 構建 Docker 映像
echo "🐳 構建 Docker 映像..."
echo "映像名稱: $ACR_IMAGE_NAME:$ACR_IMAGE_TAG"
sudo docker image build -f DockerfileStage -t $ACR_IMAGE_NAME:$ACR_IMAGE_TAG .

# 驗證映像創建
if sudo docker images | grep -q $ACR_IMAGE_NAME; then
    echo "✅ Docker 映像創建成功"
else
    echo "❌ Docker 映像創建失敗"
    exit 1
fi

# 停止並移除現有容器
echo "🛑 停止現有容器..."
sudo docker stop lhu-backend-container || true
sudo docker rm lhu-backend-container || true

# 運行新容器
echo "▶️ 啟動新容器..."
sudo docker run -d \
    --name lhu-backend-container \
    -p 8087:8087 -p 8088:8088 \
    -v /home/azureuser/uploads:/uploads \
    -e SPRING_PROFILES_ACTIVE=stage \
    -e LOG_PATH_ENV=/uploads/logs \
    --restart unless-stopped \
    $ACR_IMAGE_NAME:$ACR_IMAGE_TAG

# 等待服務啟動
echo "⏳ 等待服務啟動..."
sleep 30

# 檢查容器狀態
echo "🔍 檢查容器狀態..."
sudo docker ps | grep lhu-backend-container || { echo "❌ 容器未運行"; exit 1; }

echo "📋 查看容器日志（最後 20 行）："
sudo docker logs --tail 20 lhu-backend-container

echo "✅ AP Server 部署完成！"
echo "🌐 服務 URL: http://4.216.184.186:8087/lhu/"
echo "📚 Swagger UI: http://4.216.184.186:8087/lhu/swagger-ui.html"

EOF
)

echo "🔗 連接到 AP Server 並執行部署..."
ssh -o StrictHostKeyChecking=no $USERNAME@$AP_SERVER "$COMMANDS"

if [ $? -eq 0 ]; then
    echo ""
    echo "🎉 修正版本部署完成！"
    echo "🌐 AP Server API: http://$AP_SERVER:8087/lhu/"
    echo "📚 Swagger UI: http://$AP_SERVER:8087/lhu/swagger-ui.html"
    echo ""
    echo "📝 下一步："
    echo "   1. 測試 API 端點"
    echo "   2. 檢查日志文件"
    echo "   3. 配置 Web Server 代理"
else
    echo "❌ 部署失敗，請檢查日志"
    exit 1
fi
