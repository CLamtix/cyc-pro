#!/bin/sh
set -e

cd /yudao-server
mkdir -p logs/history

# 每次启动：若存在活跃日志，先归档到 history
if [ -f logs/app.log ]; then
  mv logs/app.log "logs/history/app-$(date +%Y%m%d-%H%M%S).log"
fi

exec java ${JAVA_OPTS} -jar app.jar ${ARGS}
