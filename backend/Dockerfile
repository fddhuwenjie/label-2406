# 多阶段构建 - 支持 ARM64 和 AMD64 跨平台
# 阶段1: 构建阶段
# maven:3.9-eclipse-temurin-17 官方镜像支持 linux/amd64, linux/arm64
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# 复制pom.xml并下载依赖（利用Docker缓存）
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源代码并构建
COPY src ./src
RUN mvn clean package -DskipTests -B

# 阶段2: 运行阶段
# eclipse-temurin:17-jre 官方镜像支持 linux/amd64, linux/arm64
FROM eclipse-temurin:17-jre

WORKDIR /app

# 安装curl用于健康检查
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# 从构建阶段复制jar包
COPY --from=builder /app/target/*.jar app.jar

# 暴露端口
EXPOSE 8080

# 健康检查
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/api/users/health || exit 1

# 启动应用
ENTRYPOINT ["java", "-jar", "app.jar"]
