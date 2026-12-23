#!/usr/bin/env bash
# 默认：仅 MySQL + Redis 端口映射；全栈加参数 fullstack
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

if [[ ! -f .env ]]; then
  cp .env.example .env
  echo "已生成 .env"
fi

MODE="${1:-}"
PROFILE="${2:-}"
COMPOSE=(docker compose -f docker-compose.yml up -d)

if [[ "$MODE" == "fullstack" ]]; then
  COMPOSE=(docker compose -f docker-compose.fullstack.yml up -d --build)
elif [[ "$MODE" == "ai" || "$PROFILE" == "ai" ]]; then
  COMPOSE+=(--profile ai)
fi

"${COMPOSE[@]}"

echo ""
echo "中间件: MySQL localhost:3306, Redis localhost:6379"
echo "本地启动: 后端 mvn spring-boot:run | 前端 npm run dev"
