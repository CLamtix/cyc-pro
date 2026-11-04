#!/usr/bin/env bash
# yudao-server 远端 Docker 部署脚本（幂等）
# 顺序：停旧服务 → 构建镜像 → 启动新服务 → 健康检查
# 用法:
#   ./deploy.sh              # 正常 build + up
#   ./deploy.sh --no-cache   # docker compose build --no-cache
set -euo pipefail

APP_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$APP_DIR"

HEALTH_URL="${HEALTH_URL:-http://127.0.0.1:48080/}"
BUILD_FLAGS=""
for arg in "$@"; do
  case "$arg" in
    --no-cache) BUILD_FLAGS="--no-cache" ;;
  esac
done

log() { echo "[deploy $(date '+%Y-%m-%d %H:%M:%S')] $*"; }

log "工作目录: $APP_DIR"
for f in yudao-server.jar Dockerfile docker-entrypoint.sh docker-compose.yml; do
  if [[ ! -f "$f" ]]; then
    log "缺少文件: $f" >&2
    exit 1
  fi
done

chmod +x docker-entrypoint.sh
mkdir -p logs backup

if docker compose version >/dev/null 2>&1; then
  dc() { docker compose "$@"; }
elif command -v docker-compose >/dev/null 2>&1; then
  dc() { docker-compose "$@"; }
else
  log "未找到 docker compose / docker-compose" >&2
  exit 1
fi
log "compose 可用"

# ---- 1) 停掉旧服务，释放 48080 等端口 ----
log "步骤1/3: 停止旧服务"
if docker ps -a --format '{{.Names}}' | grep -qx 'yudao-server'; then
  log "发现容器 yudao-server，执行 compose down"
  dc down --remove-orphans || true
  # 兜底：若 compose 项目名不一致仍残留同名容器
  if docker ps -a --format '{{.Names}}' | grep -qx 'yudao-server'; then
    log "兜底 stop/rm 残留容器 yudao-server"
    docker stop yudao-server || true
    docker rm yudao-server || true
  fi
else
  log "无运行中/已存在的 yudao-server 容器，跳过 stop（仍执行 compose down 清理）"
  dc down --remove-orphans || true
fi
log "旧服务已停止"

# ---- 2) 构建镜像 ----
log "步骤2/3: 构建镜像 ${BUILD_FLAGS:-}"
# shellcheck disable=SC2086
dc build ${BUILD_FLAGS}
log "镜像构建完成"

# ---- 3) 启动新服务 ----
log "步骤3/3: 启动新服务"
dc up -d --remove-orphans
log "compose 状态:"
dc ps || true
log "容器状态:"
docker ps --filter name=yudao-server --no-trunc || true

# ---- 健康检查 ----
log "健康检查: $HEALTH_URL"
ok=0
for i in $(seq 1 60); do
  code=$(curl -s -o /dev/null -w "%{http_code}" --max-time 5 "$HEALTH_URL" || echo 000)
  if [[ "$code" == "200" ]]; then
    log "健康检查通过: HTTP $code (第 ${i} 次)"
    ok=1
    break
  fi
  log "等待启动... (${i}/60) http_code=$code"
  sleep 5
done

if [[ "$ok" != "1" ]]; then
  log "健康检查失败，最近容器日志:" >&2
  docker logs --tail 100 yudao-server || true
  exit 1
fi

log "部署完成"
