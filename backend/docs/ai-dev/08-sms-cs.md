# 08 · 短信与客服

## 目标

- 短信验证码：复用 `SmsCodeService`
- 业务通知：复用 `SmsSendService`，booking 侧 `@Async` 包装 + 失败重试 Job
- 接入 `OrderPaidEvent` 发送预约成功通知
- 客服会话：`rb_cs_session` / `rb_cs_message`（booking 独有，需新建）

## 前置条件

[03-tenant-auth.md](03-tenant-auth.md)（05 批 OrderPaidEvent 已存在更佳）

## 参考实现

- 短信发送：[SmsSendServiceImpl.java](../../yudao-module-system/src/main/java/cn/iocoder/yudao/module/system/service/sms/SmsSendServiceImpl.java)
- 验证码：[SmsCodeService](../../yudao-module-system/src/main/java/cn/iocoder/yudao/module/system/service/sms/SmsCodeService.java)
- 已有表：`system_sms_code` / `system_sms_log` / `system_sms_template`（见 [init.sql](../../script/sql/init.sql)）
- 异步 Job 模式同 05/06 批

## 数据与接口

- 短信：复用 [03-database.md](../03-database.md) §6（无 rb_sms_*）
- 客服表：[03-database.md](../03-database.md) §8
- 接口：[06-api-catalog.md](../06-api-catalog.md) §7、§9

## 实现清单

```
service/sms/              BookingSmsService        # 封装 SmsSendService，不建 SmsRecordDO
service/cs/               CsSessionService, CsMessageService
framework/sms/            BookingSmsExecutor @Async
controller/app/sms/       AppSmsController         # 转发 SmsCodeService
controller/app/cs/        AppCsController
controller/admin/merchant/ MerchantCsController
dal/dataobject/cs/        CsSessionDO, CsMessageDO
dal/mysql/cs/
job/BookingSmsRetryJob.java    # 扫 system_sms_log 失败记录重试（如需要）
listener/OrderPaidSmsListener.java
```

## 约束提醒

- **不建** `rb_sms_*` 表；发送记录查 `system_sms_log`
- **不用 MQ**；异步调用 `SmsSendService.sendSingleSms` 等
- 模板在管理端 `system_sms_template` 配置，code 如 `booking-order-paid`
- CS 接口：`POST /cs/sessions/create`、`POST /cs/messages/create` JSON Body

## 验收标准

- [ ] 验证码走 system_sms_code，频控错误码 25004
- [ ] 支付成功触发短信，system_sms_log 有记录
- [ ] 用户/商家客服消息收发正常
- [ ] 无 rb_sms_record 表

## 本批次不做

- WebSocket 实时客服
- 微信订阅消息
- admin 客服 UI（09 批）
