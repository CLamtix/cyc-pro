# 05 · 订单与支付

## 目标

- 创建订单（算价、锁库存、写 `pay_expire_at`）
- 微信支付 prepay + 回调
- 取消、详情、列表
- `OrderTimeoutCloseJob` 超时关单
- `OrderPaidEvent` 发布（积分/短信 listener 占位）

## 前置条件

[04-room.md](04-room.md)

## 参考实现

- 定时 Job：[AccessLogCleanJob.java](../../yudao-module-infra/src/main/java/cn/iocoder/yudao/module/infra/job/logger/AccessLogCleanJob.java)
- 支付：搜索芋道 pay 模块或微信支付集成（如无则封装 `WxPayClient` 接口 + 配置项）

## 数据与接口

- 表：[03-database.md](../03-database.md) §4（含 `pay_expire_at`）
- 接口：[06-api-catalog.md](../06-api-catalog.md) §4 订单、§5 支付
- 链路：[04-call-chains.md](../04-call-chains.md) §3、§5

## 实现清单

```
service/order/          OrderService, OrderPriceCalculator
service/payment/        PaymentService, WxPayNotifyHandler
controller/app/order/   AppOrderController
controller/app/payment/ AppPaymentController
controller/admin/merchant/ MerchantOrderController（列表只读，开闸下批）
dal/dataobject/order/   OrderDO, PaymentDO, RefundDO
dal/mysql/order/
job/OrderTimeoutCloseJob.java
event/OrderPaidEvent.java, OrderCancelledEvent.java
listener/OrderPaidEventListener.java  # 先打日志，07/08 补逻辑
```

## 约束提醒

- 下单 `POST /orders/create`，Body 含 `tenantCode, roomId, startAt, endAt`
- 幂等：`Idempotency-Key` Header + `rb_idempotent`
- **不用 MQ**；超时靠 Job 扫 `pay_expire_at`
- Job 每 30s，`@TenantIgnore` 或逐租户

### OrderTimeoutCloseJob 模式

```java
@Scheduled(fixedRate = 30_000)
public void closeExpiredOrders() {
    // 1. 查询 status=CREATED AND pay_expire_at < now LIMIT 100
    // 2. 逐条 orderService.closeTimeout(id)
}
```

## 验收标准

- [ ] 创建订单返回 `payExpireAt`，busy 状态 HOLD
- [ ] 支付回调幂等，订单变 PAID，busy CONFIRMED
- [ ] 超时未支付 Job 关单，busy RELEASED
- [ ] 取消 CREATED 订单释库存

## 本批次不做

- 开闸/关闸（06 批）
- 积分赠送、短信（07/08 批）
- 小程序下单页（11 批）
