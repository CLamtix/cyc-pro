# 本地 Jenkins → 云服务器 Docker 流水线

可用的生产向 Jenkinsfile 写在仓库根目录：

`/Users/caol/code/lxy/yudao/backend/Jenkinsfile`

本目录原来的 `Jenkinsfile` 是上游 Gitee/K8s 示例，已备份为 `Jenkinsfile.upstream-sample.bak`，未改逻辑。

## 现网部署约定

- 服务器：`root@175.178.218.88 -p 2228`
- 目录：`/root/app/yudao-server`
- 容器：`yudao-server`（镜像 `yudao-server:latest`，`network_mode: host`，端口 `48080`）
- 本机 Maven 打包产物：`yudao-server/target/yudao-server.jar`
- Docker 在**远端**构建；本机 Mac 当前无 docker CLI

## Jenkins 凭据

- Credential ID：`cloud-ssh-4c4g`
- 类型：SSH Username with private key
- Username：`root`
- 私钥文件：`/Users/caol/Documents/4c4g_815.pem`（只在 Jenkins 凭据里配置，不要提交到 Git）


## 本机 Job 约定

- Job 名：`yudao-backend-deploy`
- `USE_SCM` 默认 `false`，使用 `/Users/caol/code/lxy/yudao/backend`
- 插件源：本机 `http://127.0.0.1:18765/update-center-tuna.json`（下载指向清华 mirrors）
