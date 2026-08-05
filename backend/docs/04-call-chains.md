# 04 · 业务调用链路

以下链路描述「小程序 / 管理端 → API → 领域服务 → 基础设施」的完整路径。  
统一前缀：C 端 `/api/v1`，企业后台 `/api/v1/merchant`，运营后台 `/api/v1/ops`。

---

## 1. 企业入驻 → 审核 → 开业 → 企业主页可用

```
企业管理端                API                         领域
    │                     │                           │
    │ 提交入驻申请         │ POST /merchant/tenant/apply
    ├────────────────────►│ TenantService.apply       │
    │                     ├──────────────────────────►│ 写 rb_tenant_apply
    │                     │                           │ status=PENDING
    │                     │                           │
运营后台                  │                           │
    │ 审核通过             │ POST /ops/tenant/apply/{id}/approve
    ├────────────────────►│ TenantService.approve     │
    │                     ├──────────────────────────►│ 创建 rb_tenant(APPROVED)
    │                     │                           │ 绑定 OWNER staff
    │                     │                           │
企业管理端                │                           │
    │ 配置房间/价格/支付   │ （房间模块接口，略）        │
    │                     │                           │
    │ 点击开业             │ POST /merchant/tenant/open
    ├────────────────────►│ TenantService.open        │
    │                     │  校验：≥1 上架房间          │
    │                     │  校验：支付配置就绪          │
    │                     ├──────────────────────────►│ status=OPEN
    │                     │                           │ 生成/激活 tenant_code
    │                     │                           │ 发布 TenantOpenedEvent
    │◄────────────────────│ { tenantCode, homePath }  │
```

**小程序打开企业主页：**

```
用户扫码/分享链接
  pages/tenant/home?code={tenantCode}
        │
        ▼
  GET /api/v1/tenant/home?code={tenantCode}
        │
        ├─ TenantService.getHome(code)
        │     · 查 rb_tenant（须 OPEN，否则返回未开业态）
        │     · 聚合 config_json、房间列表摘要、公告
        └─ 返回 HomeVO → 小程序渲染
```

---

## 2. C 端登录

```
小程序 wx.login → code
    │
    POST /api/v1/auth/wx-login { code, tenantCode? }
    │
    AuthService
      ├─ WxMaClient.code2Session(code) → openid
      ├─ 查找/创建 rb_user
      ├─ 若带 tenantCode：确保 rb_member 存在（静默开会员）
      └─ 签发 JWT
    │
    返回 { token, userInfo }
```

后续请求 Header：`Authorization: Bearer {token}`；企业主页相关再带 `X-Tenant-Code`。

---

## 3. 浏览房间 → 查可约时段 → 下单 → 支付

```
小程序                          API                         服务
  │ GET /tenant/home            │                           │
  │ GET /rooms?tenantCode=      │ RoomService.list          │
  │ GET /rooms/{id}             │ RoomService.detail        │
  │ GET /rooms/{id}/availability│ RoomService.availability  │
  │     ?date=2026-07-25        │  · 读 busy/slot           │
  │                             │  · 扣减锁定中时段          │
  │                             │                           │
  │ POST /orders                │ OrderService.create       │
  │  { roomId, startAt, endAt,  │  1. 租户须 OPEN            │
  │    pointDeduct?, mobile }   │  2. Redis锁 room:{id}     │
  │                             │  3. 冲突检测 / 锁库存      │
  │                             │  4. 算价（规则+会员+积分） │
  │                             │  5. 写 order(CREATED)     │
  │                             │  6. 写 busy(HOLD)         │
  │                             │  7. 写入 pay_expire_at    │
  │◄────────────────────────────│ { orderId, orderNo,       │
  │                             │   payAmountFen, expireAt }│
  │                             │                           │
  │ POST /payments/prepay       │ PaymentService.prepay     │
  │  { orderId }                │  · WxPay 统一下单         │
  │◄────────────────────────────│ { timeStamp, nonceStr,    │
  │                             │   package, signType, paySign }
  │                             │                           │
  │ wx.requestPayment(...)      │                           │
  │                             │                           │
微信回调                        │ POST /api/v1/payments/wx/notify
  ├────────────────────────────►│ 验签 + 幂等               │
  │                             │ Payment=SUCCESS           │
  │                             │ Order=PAID, busy=CONFIRMED│
  │                             │ 发布 OrderPaidEvent       │
  │                             │   ├ PointService.reward   │
  │                             │   └ SmsService.send(预约成功)
```

**超时未支付：**

```
OrderTimeoutCloseJob（@Scheduled 每 30s）
  → 扫描 status=CREATED AND pay_expire_at < NOW()
  → OrderService.closeTimeout(orderId)
  · 若仍 CREATED → CLOSED，busy=RELEASED，Payment 关单
```

---

## 4. 到店使用 → 电闸通电 → 结束断电

```
方式 A：用户小程序「开始使用 / 开闸」
  POST /api/v1/orders/{id}/start
    OrderService.start
      · 校验：本人订单、PAID、当前时间在 [startAt, endAt]
      · status → IN_USE
      · IotService.powerOn(order)
           · 查房间绑定设备
           · 写 rb_iot_command(PENDING)
           · DeviceGateway.send(POWER_ON)
           · 等待 ACK / 异步回执更新 ACK_OK
      · 更新 order.power_status=ON

方式 B：到达 startAt 自动开闸（可选定时任务）
  OrderAutoPowerJob（@Scheduled 每分钟）→ 扫描即将开始的 PAID 订单 → 同上 powerOn

结束：
  · 到达 endAt：OrderAutoPowerJob → OrderService.complete → powerOff → COMPLETED
  · 用户提前结束：POST /orders/{id}/finish → 同上（是否退剩余时长由策略配置）
```

**电闸指令链路（细化）：**

```
IotService.powerOn
  → 写 command(PENDING)
  → @Async IotCommandExecutor
       → DeviceGateway.publish(mqtt/http)
       → status=SENT
  ← 设备回执 webhook/mqtt
       → IotService.onAck(requestId, ok)
            → ACK_OK / ACK_FAIL
            → 失败则 IotCommandRetryJob 重试（≤3）或告警客服
```

---

## 5. 取消与退款

```
POST /orders/{id}/cancel
  OrderService.cancel
    · CREATED：直接 CANCELLED + 释库存
    · PAID / IN_USE（按退款规则）：
         status → CANCELLED, pay_status → REFUNDING
         PaymentService.refund
         busy → RELEASED
         若已通电 → powerOff
         Sms 通知
  微信退款回调 → pay_status=REFUNDED
```

---

## 6. 会员与积分

```
下单算价：
  OrderService.create
    → MemberService.get(tenantId, userId)  // 折扣
    → PointService.previewDeduct(...)      // 积分可抵扣上限

支付成功：
  OrderPaidEvent → PointService.rewardByOrder(order)
    · 按规则计算赠送积分
    · 账户 + 流水（同一 biz_id 幂等）

积分抵扣：
  create 时冻结/预扣 → 支付成功确认扣减；关单则回滚
```

---

## 7. 短信

```
业务触发 SmsService.send(templateCode, mobile, params, tenantId)
  → 频控 Redis
  → 写 rb_sms_record(PENDING)
  → @Async SmsSendExecutor
  → SmsClient.send
  → 更新 SUCCESS/FAIL（失败由 Job 重试）
```

场景：`LOGIN_CODE`、`ORDER_PAID`、`ORDER_REMIND`、`ORDER_CANCEL`、`POWER_FAIL_ALERT`（通知商家）。

---

## 8. 客服

```
用户：POST /cs/sessions { tenantCode }
      POST /cs/sessions/{id}/messages { type, content }
企业客服：GET /merchant/cs/sessions
         POST /merchant/cs/sessions/{id}/messages
可选：WebSocket / 长轮询拉取新消息（首期 HTTP 轮询亦可）
```

---

## 9. 企业管理房间

```
POST   /merchant/rooms/create
POST   /merchant/rooms/update
POST   /merchant/rooms/update-images
POST   /merchant/rooms/update-price-rules
POST   /merchant/rooms/update-status  // 上架/下架，Body 含 id
POST   /merchant/rooms/{id}/devices/bind { deviceId }
```

均校验 JWT 员工身份与 `tenant_id` 一致；写操作记 `rb_audit_log`。

---

## 10. 链路与幂等关键点

| 环节 | 手段 |
|------|------|
| 下单防超卖 | Redis 锁 + DB 区间冲突 / slot 唯一 |
| 支付回调 | `pay_no` / `transaction_id` 唯一；状态机只允许 UNPAID→PAID |
| 积分变动 | `(biz_type, biz_id)` 唯一流水 |
| 开闸指令 | `request_id` 唯一；设备侧幂等 |
| 客户端重试 | Header `Idempotency-Key` + `rb_idempotent` |
