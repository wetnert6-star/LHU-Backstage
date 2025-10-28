#!/bin/bash

# LHU Backend 部署腳本 - AP Server
# 基於參考檔案的部署流程

set -e  # 錯誤時停止執行

echo "=== LHU Backend 部署開始 ==="

# 設置變量
APP_NAME="lhu-backend"
UPLOAD_DIR="/home/azureuser/uploads"
APP_DIR="/home/azureuser/lhu-backend"

# 1. 創建必要目錄
echo "1. 創建必要目錄..."
sudo mkdir -p ${UPLOAD_DIR}/logs
sudo chown -R azureuser:azureuser ${UPLOAD_DIR}
sudo chmod -R 755 ${UPLOAD_DIR}

# 2. 進入程式目錄
echo "2. 進入程式目錄..."
cd ${APP_DIR}

# 3. 第一次部署才需要執行的構建步驟
if [ ! -f "build/libs/Stage/lhu-backend-*.jar" ]; then
    echo "3. 執行 Gradle 構建..."
    ./gradlew assemble
    ./gradlew bootStageJar
fi

# 4. 設置 Docker Image 標籤
echo "4. 設置 Docker Image 標籤..."
export ACR_IMAGE_NAME=${APP_NAME}
export ACR_IMAGE_TAG="$(date +'%Y-%m-%d_%H-%M-%S')"

echo "Image: ${ACR_IMAGE_NAME}:${ACR_IMAGE_TAG}"

# 5. 構建 Docker Image
echo "5. 構建 Docker Image..."
sudo docker image build -f DockerfileStage -t ${ACR_IMAGE_NAME}:${ACR_IMAGE_TAG} .

# 6. 檢查構建結果
echo "6. 檢查構建結果..."
sudo docker images ${ACR_IMAGE_NAME}:${ACR_IMAGE_TAG}

# 7. 停止並刪除舊的容器
echo "7. 停止舊的服務..."
OLD_CONTAINER_ID=$(sudo docker ps -aq --filter "name=${APP_NAME}" || true)
if [ ! -z "$OLD_CONTAINER_ID" ]; then
    echo "停止容器: $OLD_CONTAINER_ID"
    sudo docker stop $OLD_CONTAINER_ID || true
    sudo docker rm -f $OLD_CONTAINER_ID || true
fi

# 8. 啟動新的 Docker 容器
echo "8. 啟動新的 Docker 容器..."
sudo docker run -d \
  --name ${APP_NAME} \
  -p 8087:8087 \
  -p 8088:8088 \
  -v ${UPLOAD_DIR}:/uploads \
  -v ${UPLOAD_DIR}/logs:/uploads/logs \
  ${ACR_IMAGE_NAME}:${ACR_IMAGE_TAG}

# 9. 等待服務啟動
echo "9. 等待服務啟動..."
sleep 30

# 10. API 測試
echo "10. 進行 API 測試..."
echo "測試驗證碼 API..."
curl -X GET "http://localhost:8087/lhu/auth/captchaImage" -H "accept: */*" || echo "API 測試失敗，請檢查日誌"

# 11. 顯示容器狀態
echo "11. 檢查容器狀態..."
sudo docker ps | grep ${APP_NAME}

# 12. 清理舊的 Docker Images (保留最新的 3 個)
echo "12. 清理舊的 Docker Images..."
sudo docker images ${ACR_IMAGE_NAME} --format "table {{.Repository}}:{{.Tag}}\t{{.CreatedAt}}" | tail -n +2 | sort -k2 -r | tail -n +4 | awk '{print $1}' | xargs -r sudo docker rmi || true

echo "=== 部署完成 ==="
echo "Swagger URL: http://4.216.184.186:8087/lhu/swagger-ui.html"
echo "API Base URL: http://4.216.184.186:8087/lhu"
echo ""
echo "透過 Web Server 訪問:"
echo "Swagger URL: http://135.149.112.94/lhu/swagger-ui.html"
echo "API Base URL: http://135.149.112.94/lhu"
