## Eclipse Temurin 提供稳定的 OpenJDK 发行版
FROM eclipse-temurin:21-jre

## 工作目录（logs/app.log、logs/history 可由 compose 挂载持久化）
RUN mkdir -p /yudao-server/logs/history
WORKDIR /yudao-server

## 部署目录需同时提供 yudao-server.jar 与 docker-entrypoint.sh
COPY yudao-server.jar app.jar
COPY docker-entrypoint.sh /yudao-server/docker-entrypoint.sh
RUN chmod +x /yudao-server/docker-entrypoint.sh

## 时区与 JVM 默认参数（可用 -e JAVA_OPTS= 覆盖）
ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms512m -Xmx512m -Djava.security.egd=file:/dev/./urandom"
ENV ARGS=""
ENV SPRING_PROFILES_ACTIVE=prod

EXPOSE 48080

ENTRYPOINT ["/yudao-server/docker-entrypoint.sh"]
