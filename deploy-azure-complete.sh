#!/bin/bash

# Azure 完整部署腳本 - 從 Google Drive 下載並部署
# 使用方法：在 Azure AP Server 上執行此腳本

echo "=== Azure LHU Backend 完整部署腳本 ==="
echo "時間: $(date)"
echo "檔案ID: 1CpXwOFDYqkVv3MQRjiSDpAtBCiOg9Fio"

# 設定變數
export ACR_IMAGE_NAME=lhu-backend
export ACR_IMAGE_TAG="$(date +'%Y-%m-%d_%H-%M-%S')"
export APP_NAME=lhu-backend
export APP_PORT=8087
export DEPLOY_ZIP_URL="https://drive.usercontent.google.com/download?id=1CpXwOFDYqkVv3MQRjiSDpAtBCiOg9Fio&confirm=t"

# 進入主目錄
cd /home/azureuser

# 清理舊的部署檔案
echo "=== 清理舊的部署檔案 ==="
rm -rf lhu-backend-deploy lhu-backend-deploy.zip

# 從 Google Drive 下載部署包
echo "=== 從 Google Drive 下載部署包 ==="
echo "下載 URL: $DEPLOY_ZIP_URL"
curl "$DEPLOY_ZIP_URL" --output lhu-backend-deploy.zip

if [ $? -ne 0 ]; then
    echo "錯誤: 下載失敗"
    exit 1
fi

# 檢查下載的檔案
ls -la lhu-backend-deploy.zip

# 解壓縮部署包
echo "=== 解壓縮部署包 ==="
unzip -o lhu-backend-deploy.zip

if [ $? -ne 0 ]; then
    echo "錯誤: 解壓縮失敗"
    exit 1
fi

# 進入部署目錄
cd lhu-backend-deploy

# 檢查必要檔案
echo "=== 檢查檔案 ==="
if [ ! -f "build/libs/Stage/lhu-backend-0.0.1-SNAPSHOT.jar" ]; then
    echo "錯誤: Stage JAR 檔案不存在"
    echo "目錄內容："
    find . -name "*.jar" -type f
    exit 1
fi

if [ ! -f "DockerfileStage" ]; then
    echo "錯誤: DockerfileStage 不存在"
    echo "目錄內容："
    ls -la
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

# 清理舊的映像檔（保留最新的3個）
echo "=== 清理舊的映像檔 ==="
OLD_IMAGES=$(sudo docker images $ACR_IMAGE_NAME --format "{{.ID}}" | tail -n +4)
if [ ! -z "$OLD_IMAGES" ]; then
    echo "清理舊映像檔: $OLD_IMAGES"
    sudo docker rmi $OLD_IMAGES 2>/dev/null || true
fi

# 啟動新服務
echo "=== 啟動新服務 ==="
sudo docker run -d \
  --name ${APP_NAME} \
  -p ${APP_PORT}:${APP_PORT} \
  -v /home/azureuser/uploads:/uploads \
  -v /home/azureuser/uploads/logs:/uploads/logs \
  --restart unless-stopped \
  ${ACR_IMAGE_NAME}:${ACR_IMAGE_TAG}

if [ $? -eq 0 ]; then
    echo "=== 部署成功 ==="
    echo "應用程式已在端口 ${APP_PORT} 啟動"
    
    # 等待應用程式啟動
    echo "等待應用程式啟動..."
    sleep 20
    
    # 測試服務
    echo "=== 測試服務 ==="
    for i in {1..5}; do
        echo "測試第 $i 次..."
        if curl -X GET "http://localhost:${APP_PORT}/lhu/health" -H "accept: */*" 2>/dev/null; then
            echo "健康檢查成功！"
            break
        else
            echo "健康檢查失敗，等待 5 秒後重試..."
            sleep 5
        fi
    done
    
    # 顯示容器狀態
    echo "=== 容器狀態 ==="
    sudo docker ps --filter "name=${APP_NAME}"
    
    # 顯示最新日誌
    echo "=== 應用程式日誌 (最新 20 行) ==="
    sudo docker logs --tail 20 ${APP_NAME}
    
    echo "=== 部署完成！==="
    echo "應用程式端點："
    echo "- 健康檢查: http://4.216.184.186:${APP_PORT}/lhu/health"
    echo "- Swagger UI: http://4.216.184.186:${APP_PORT}/lhu/swagger-ui/index.html"
    echo "- Web 前端: http://135.149.112.94/lhu/swagger-ui/index.html"
    
else
    echo "錯誤: 容器啟動失敗"
    echo "=== 檢查 Docker 日誌 ==="
    sudo docker logs ${APP_NAME} 2>/dev/null || echo "無法獲取容器日誌"
    exit 1
fi
