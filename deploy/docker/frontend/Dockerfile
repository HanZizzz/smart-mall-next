# 构建上下文：仓库根目录（见 docker-compose.yml）
FROM node:20-alpine AS build
WORKDIR /app
COPY Smart-Mall-Frontend/Smart-Mall/package.json Smart-Mall-Frontend/Smart-Mall/package-lock.json* ./
RUN npm ci
COPY Smart-Mall-Frontend/Smart-Mall/ .
ARG VITE_API_BASE_URL=
ARG VITE_IMG_BASE_URL=
ENV VITE_API_BASE_URL=$VITE_API_BASE_URL
ENV VITE_IMG_BASE_URL=$VITE_IMG_BASE_URL
RUN npm run build

FROM nginx:1.27-alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY deploy/docker/frontend/nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
HEALTHCHECK --interval=30s --timeout=3s --retries=3 \
  CMD wget -qO- http://localhost/ >/dev/null || exit 1
