# 多阶段构建 - 支持 ARM64 和 AMD64 跨平台
# 阶段1: 构建阶段
# node:20-alpine 官方镜像支持 linux/amd64, linux/arm64
FROM node:20-alpine AS builder

WORKDIR /app

# 复制package.json并安装依赖
COPY package*.json ./
RUN npm install

# 复制源代码并构建
COPY . .

# 设置API地址环境变量（构建时使用）
ARG VITE_API_URL=http://localhost:8080
ENV VITE_API_URL=$VITE_API_URL

RUN npm run build

# 阶段2: 运行阶段
# nginx:alpine 官方镜像支持 linux/amd64, linux/arm64
FROM nginx:alpine

# 复制构建产物
COPY --from=builder /app/dist /usr/share/nginx/html

# 复制nginx配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 暴露端口
EXPOSE 8081

# 健康检查
HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8081/ || exit 1

CMD ["nginx", "-g", "daemon off;"]
