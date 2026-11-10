# 01 · 模块脚手架

## 目标

- 创建 `era-module-booking` Maven 模块
- 在 `era-server/pom.xml` 引入依赖
- 建立包结构、错误码枚举段、启用 `@EnableScheduling` / `@EnableAsync`
- 配置模块 API 前缀（app 端 `/app-api/booking`，admin 端 `/admin-api/booking`，与现有约定一致）

## 前置条件

无（首批）

## 参考实现

- 模块 pom：[era-module-system/pom.xml](../../era-module-system/pom.xml)
- 父 pom modules：[pom.xml](../../pom.xml)
- server 引入：[era-server/pom.xml](../../era-server/pom.xml)
- 定时 Job：[AccessLogCleanJob.java](../../era-module-infra/src/main/java/cn/iocoder/era/module/infra/job/logger/AccessLogCleanJob.java)
- 错误码：[ErrorCodeConstants.java](../../era-module-system/src/main/java/cn/iocoder/era/module/system/enums/ErrorCodeConstants.java)（仿照分段）

## 数据与接口

- 错误码分段见 [05-api-convention.md](../05-api-convention.md) §2.1（20000–27999 为 booking 业务段）
- 包结构见 [01-overview.md](../01-overview.md) §4.1

## 实现清单

```
server/
  pom.xml                              # 增加 <module>era-module-booking</module>
  era-module-booking/
    pom.xml
    src/main/java/cn/iocoder/era/module/booking/
      package-info.java
      enums/ErrorCodeConstants.java    # 22001 订单、21001 房间 等
      framework/web/config/
        BookingWebConfiguration.java   # @EnableScheduling @EnableAsync（或放 server）
    src/main/resources/
      META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports（如需要）
  era-server/pom.xml                 # 依赖 era-module-booking
  era-server/src/main/java/.../EraServerApplication.java  # 确认 @EnableScheduling
```

## 约束提醒

- 单体部署，**不引入** MQ 依赖（amqp、rocketmq 等）
- 仅 GET/POST 约定见 `room-booking-api.mdc`
- 所有新建类/方法必须有注释，见 `room-booking-code-style.mdc`

## 验收标准

- [ ] `mvn compile -pl era-module-booking -am` 通过
- [ ] 启动 `era-server`，日志无 booking 模块加载错误
- [ ] `ErrorCodeConstants` 含 booking 各段占位错误码

## 本批次不做

- 建表、业务 Controller/Service
- 前端页面
- 微信支付/微信登录配置

## 关键代码模式

### 启用定时与异步

```java
@Configuration
@EnableScheduling
@EnableAsync
public class BookingJobConfiguration {
}
```

### 错误码示例

```java
public interface ErrorCodeConstants {
    ErrorCode ORDER_NOT_EXISTS = new ErrorCode(22001, "订单不存在");
}
```
