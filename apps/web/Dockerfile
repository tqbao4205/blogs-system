# Multi-stage Dockerfile cho Frontend React/Vite (apps/web).
# Build từ thư mục gốc repository:
#   docker build -f apps/web/Dockerfile -t blogs/web:local apps/web

# ── Stage 1: Build static bundle bằng Node 20 ──
FROM node:20-alpine AS build
WORKDIR /app

# Bước 1: Copy package.json và package-lock.json trước để tận dụng layer cache khi cài dependency
COPY package.json package-lock.json ./

# Bước 2: Cài đặt chính xác dependency theo lockfile (nhanh và ổn định cho CI/CD)
RUN npm ci

# Bước 3: Copy toàn bộ source code frontend vào container
COPY . .

# Bước 4: Build React/TypeScript/Vite ra thư mục /app/dist
RUN npm run build

# ── Stage 2: Runtime image gọn nhẹ bằng Nginx ──
FROM nginx:alpine AS runtime

# Bước 5: Ghi đè cấu hình Nginx mặc định bằng file nginx.conf (hỗ trợ SPA + proxy /api, /ws)
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Bước 6: Copy static files đã build từ stage build sang thư mục phục vụ của Nginx
COPY --from=build /app/dist /usr/share/nginx/html

# Bước 7: Mở cổng 80 cho Kubernetes Service / Ingress kết nối vào
EXPOSE 80

# Bước 8: Chạy Nginx ở chế độ foreground để container không bị thoát
CMD ["nginx", "-g", "daemon off;"]
