# 多階段構建 - 構建階段
FROM gradle:8.10.1-jdk17 AS build

WORKDIR /app

# 複製 Gradle 配置文件
COPY build.gradle .
COPY settings.gradle .

# 複製源代碼
COPY src ./src

# 構建應用程序（跳過測試以加快構建速度）
RUN gradle clean build -x test --no-daemon --stacktrace

# 運行階段 - 使用 Eclipse Temurin JRE
FROM eclipse-temurin:17-jre-alpine

# 安裝必要工具 (Alpine Linux)
RUN apk add --no-cache curl

# 設定工作目錄
WORKDIR /app

# 創建必要的目錄
RUN mkdir -p /app/logs /app/uploads

# 從構建階段複製 JAR 文件
COPY --from=build /app/build/libs/*.jar app.jar

# 設定環境變數
ENV SPRING_PROFILES_ACTIVE=docker
ENV JAVA_OPTS="-Xmx1024m -Xms512m -Dfile.encoding=UTF-8"

# 暴露端口
EXPOSE 8087 8088

# 啟動應用程式
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
