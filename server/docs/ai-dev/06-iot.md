# 06 · 物联网电闸

## 目标

- 设备登记、房间绑定
- 用户/商家开闸、关闸
- `@Async IotCommandExecutor` 下发指令
- `IotCommandRetryJob` 失败重试
- `OrderAutoPowerJob` 定时自动开/关闸（可选）
- 设备回调/心跳接口

## 前置条件

[05-order-payment.md](05-order-payment.md)

## 参考实现

- 异步：Spring `@Async` + 线程池配置
- Job：[AccessLogCleanJob.java](../../yudao-module-infra/src/main/java/cn/iocoder/yudao/module/infra/job/logger/AccessLogCleanJob.java)

## 数据与接口

- 表：[03-database.md](../03-database.md) §7
- 接口：[06-api-catalog.md](../06-api-catalog.md) §8
- 链路：[04-call-chains.md](../04-call-chains.md) §4

## 实现清单

```
service/iot/              IotService, DeviceGateway（接口 + HTTP/Mock 实现）
controller/app/order/     AppOrderController 补充 start/finish
controller/admin/merchant/ MerchantDeviceController, MerchantOrderController power-on/off
controller/app/iot/       IotCallbackController   # 回调验签
dal/dataobject/iot/       IotDeviceDO, RoomDeviceDO, IotCommandDO
job/IotCommandRetryJob.java
job/OrderAutoPowerJob.java
framework/iot/            IotCommandExecutor @Async
```

## 约束提醒

- **不用 MQ**；指令写库后 `@Async` 调 `DeviceGateway`
- `POST /orders/start`、`POST /orders/finish` Body 含 `orderId`
- `POST /merchant/orders/power-on|power-off` Body 含 `orderId, reason`
- 错误码 26001–26005

## 验收标准

- [ ] 绑定设备到房间
- [ ] 订单 start 写 command 并异步 SENT
- [ ] 回调更新 ACK_OK / ACK_FAIL
- [ ] 失败 Job 重试 ≤3 次
- [ ] 仅有效时段可通电（22005/22006）

## 本批次不做

- 真实 MQTT 客户端（可 Mock DeviceGateway）
- 短信开闸失败告警（08 批）
- admin 设备管理页（09 批）
