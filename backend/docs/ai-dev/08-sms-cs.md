# 08 · 短信与客服

## 目标

- 短信验证码发送/校验（Redis 频控）
- 业务短信：`@Async SmsSendExecutor` + 失败重试 Job
- 接入 `OrderPaidEvent` 等发送预约成功通知
- 客服会话创建、消息收发（HTTP 轮询）

## 前置条件

[03-tenant-auth.md](03-tenant-auth.md)（05 批 OrderPaidEvent 已存在更佳）

## 参考实现

- 芋道 system 短信模块（如有 `SmsSendService` 可复用接口）
- 异步 Job 模式同 05/06 批

## 数据与接口

- 表：[03-database.md](../03-database.md) §6、§8
- 接口：[06-api-catalog.md](../06-api-catalog.md) §7、§9
- 链路：[04-call-chains.md](../04-call-chains.md) §7、§8

## 实现清单

```
service/sms/              SmsService, SmsCodeService
service/cs/               CsSessionService, CsMessageService
framework/sms/            SmsSendExecutor @Async
controller/app/sms/       AppSmsController
controller/app/cs/        AppCsController
controller/admin/merchant/ MerchantCsController
dal/dataobject/sms/       SmsTemplateDO, SmsRecordDO, SmsCodeDO
dal/dataobject/cs/        CsSessionDO, CsMessageDO
job/SmsRetryJob.java
listener/OrderPaidSmsListener.java
```

## 约束提醒

- **不用 MQ**；写 `rb_sms_record(PENDING)` 后 `@Async` 发送
- Redis 频控同号同模板 N 分钟限制，错误码 25004
- CS 接口：`POST /cs/sessions/create`、`POST /cs/messages/create` Body JSON

## 验收标准

- [ ] 发送验证码 + 校验
- [ ] 支付成功异步发短信，记录 SUCCESS/FAIL
- [ ] 用户创建会话并发消息，商家回复
- [ ] 失败短信 Job 重试

## 本批次不做

- WebSocket 实时客服
- 微信订阅消息
- admin 客服 UI（09 批）
