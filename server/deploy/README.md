# 部署文件

Jenkins 打包后，会把本目录文件，连同 `yudao-server` 的镜像构建文件和 jar，一起传到目标机器：

- 开发环境：`192.168.1.200` 的 `/cyc/yudao-server`
- 生产环境：腾讯云的 `/root/app/yudao-server`

本目录：

- `deploy.sh`：远端执行的 Docker 部署脚本（停旧容器 → 构建镜像 → 启动 → 健康检查）
- `docker-compose.yml`：只启动 `yudao-server`，MySQL / Redis 走宿主机 `127.0.0.1`
- `.env.example`：复制为 `.env` 后可覆盖 `JAVA_OPTS`、`ARGS`

镜像还需要这些文件（来自 `../yudao-server/`）：

- `Dockerfile`
- `docker-entrypoint.sh`
- 打包产物 `reservation.jar`（`yudao-server/pom.xml` 的 `finalName`）

当前 Jenkins 任务「预约小程序」使用 Jenkins 上的流水线脚本，不依赖仓库里的 Jenkinsfile。
