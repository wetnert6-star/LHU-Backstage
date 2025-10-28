# Azure 部署腳本 - Stage 環境
# 使用方法：在 Azure AP Server 上執行此腳本

#!/bin/bash

# 設定變數
export ACR_IMAGE_NAME=lhu-backend
export ACR_IMAGE_TAG="$(date +'%Y-%m-%d_%H-%M-%S')"
export APP_NAME=lhu-backend
export APP_PORT=8087

echo "=== Azure LHU Backend 部署腳本 ==="
echo "時間: $(date)"
echo "Image Name: ${ACR_IMAGE_NAME}"
echo "Image Tag: ${ACR_IMAGE_TAG}"

# 檢查必要檔案
echo "=== 檢查檔案 ==="
if [ ! -f "build/libs/Stage/lhu-backend-0.0.1-SNAPSHOT.jar" ]; then
    echo "錯誤: Stage JAR 檔案不存在"
    exit 1
fi

if [ ! -f "DockerfileStage" ]; then
    echo "錯誤: DockerfileStage 不存在"
    exit 1
fi

echo "檔案檢查完成"

# 建立必要目錄
echo "=== 建立必要目錄 ==="
sudo mkdir -p /home/azureuser/uploads/logs
sudo chown -R azureuser:azureuser /home/azureuser/uploads
sudo chmod -R 755 /home/azureuser/uploads

# Docker Image Build
echo "=== 建立 Docker Image ==="
sudo docker image build -f DockerfileStage -t $ACR_IMAGE_NAME:$ACR_IMAGE_TAG .

if [ $? -ne 0 ]; then
    echo "錯誤: Docker 建置失敗"
    exit 1
fi

# 列出建立的映像檔
echo "=== 建立的 Docker Image ==="
sudo docker images $ACR_IMAGE_NAME:$ACR_IMAGE_TAG

# 停止舊服務
echo "=== 停止舊服務 ==="
OLD_CONTAINER=$(sudo docker ps -q --filter "name=${APP_NAME}")
if [ ! -z "$OLD_CONTAINER" ]; then
    echo "停止容器: ${OLD_CONTAINER}"
    sudo docker stop ${OLD_CONTAINER}
    sudo docker rm -f ${OLD_CONTAINER}
else
    echo "沒有找到執行中的容器"
fi

# 啟動新服務
echo "=== 啟動新服務 ==="
sudo docker run -d \
  --name ${APP_NAME} \
  -p ${APP_PORT}:${APP_PORT} \
  -v /home/azureuser/uploads:/uploads \
  -v /home/azureuser/uploads/logs:/uploads/logs \
  ${ACR_IMAGE_NAME}:${ACR_IMAGE_TAG}

if [ $? -eq 0 ]; then
    echo "=== 部署成功 ==="
    echo "應用程式已在端口 ${APP_PORT} 啟動"
    
    # 等待應用程式啟動
    echo "等待應用程式啟動..."
    sleep 15
    
    # 測試服務
    echo "=== 測試服務 ==="
    curl -X GET "http://localhost:${APP_PORT}/lhu/health" -H "accept: */*" || echo "健康檢查可能需要更多時間"
    
    echo "部署完成！"
    echo "Swagger UI: http://localhost:${APP_PORT}/lhu/swagger-ui/index.html"
else
    echo "錯誤: 容器啟動失敗"
    exit 1
fi
