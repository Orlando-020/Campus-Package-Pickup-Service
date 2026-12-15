# 前端镜像：多阶段构建
# 阶段 1：Node 22 构建 Vue 3 / Vite 静态资源
FROM node:22-alpine AS build

WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund

COPY . .
RUN npm run build

# 阶段 2：Nginx 托管构建产物，并反向代理 /api 与 /uploads 到后端
FROM nginx:1.27-alpine AS runtime

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80
