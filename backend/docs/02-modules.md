# 02 · 模块设计

## 1. 模块总览

| 模块 | 包名 | 职责 | 依赖 |
|------|------|------|------|
| common | `common` | 统一响应、错误码、租户上下文、分页、OSS | — |
| auth | `auth` | 微信登录、账号密码、JWT、RBAC | common |
| tenant | `tenant` | 入驻、审核、开业、主页配置 | common, auth |
| room | `room` | 房间、图片、价格、时段库存 | tenant |
| order | `order` | 下单、取消、核销、状态机 | room, member, point |
| payment | `payment` | 预下单、回调、退款 | order |
| member | `member` | 会员资料、等级 | tenant, auth |
| point | `point` | 积分账户、增减、兑换 | member |
| sms | `sms` | 模板短信、验证码 | common |
| iot | `iot` | 设备绑定、通断电指令 | order, tenant |
| cs | `cs` | 客服会话、消息 | auth, tenant |
| admin | `admin` | 运营/企业后台 BFF 聚合 | 各业务模块 |

---

## 2. 各模块职责明细

### 2.1 auth · 认证授权

- 微信小程序：`code2Session` → 绑定/创建用户 → 签发 JWT。
- 管理端：手机号/账号 + 密码（或短信验证码）→ JWT。
- Token Payload：`userId`, `userType`(C/STAFF/ADMIN), `tenantId`(可空), `roles`。
- 权限：RBAC（角色-菜单-接口）；企业侧角色绑定 `tenant_id`。

### 2.2 tenant · 企业与开业

- 入驻申请（资质、联系人、类目）。
- 平台审核通过后创建租户，状态 `APPROVED`。
- **开业**：校验至少 1 个上架房间 + 支付配置完成 → 状态 `OPEN`，激活 `tenant_code`。
- 企业主页配置：Logo、Banner、公告、主题色、客服入口开关等（JSON 配置表）。
- 歇业：`CLOSED`，主页只读提示，禁止新下单。

### 2.3 room · 房间与库存

- 房间 CRUD：名称、描述、封面/相册、容纳人数、设施标签、状态。
- 价格：支持按时长阶梯价、工作日/周末差异、押金（可选）。
- 时段：按日生成可预约 Slot（如 09:00–10:00），或连续时长预约（开始-结束）。
- **库存锁**：下单占用；支付成功确认；超时/取消释放。
- 房间绑定 IoT 设备（一对一或一对多电闸）。

### 2.4 order · 订单

- 创建订单：校验时段可售、算价、锁库存、生成待支付订单。
- 状态机见 [03-数据库设计](03-database.md#订单状态机)。
- 到店核销 / 自动生效：触发通电。
- 结束 / 退款：触发断电。
- 超时关单：写入 `pay_expire_at`，由 `OrderTimeoutCloseJob`（`@Scheduled`）扫描关闭。

### 2.5 payment · 支付

- 微信统一下单，返回小程序 `payParams`。
- 支付结果回调：验签 → 幂等更新订单 → 发领域事件。
- 退款：原路退回，更新退款单与订单状态。

### 2.6 member · 会员

- 用户在某企业下的会员档案（跨企业独立）。
- 等级、折扣、有效期。
- 与订单算价挂钩（会员价）。

### 2.7 point · 积分

- 积分账户（按 tenant + user）。
- 规则：消费赠送、签到、管理员调整、兑换抵扣。
- 流水不可直接改余额，只能记账。

### 2.8 sms · 短信

- 验证码、预约成功、即将开始、取消退款通知。
- 模板 ID 映射；频控（同号同模板 N 分钟限制）。
- 发送记录落库，`@Async` 异步发送；失败由定时 Job 重试。

### 2.9 iot · 物联网电闸

- 设备注册：网关 SN、房间绑定、在线状态心跳。
- 指令：`POWER_ON` / `POWER_OFF` / `QUERY`。
- 下发通道：网关 HTTP 或 MQTT（由 `DeviceGateway` 适配）。
- 写指令后 `@Async` 下发；结果回执更新指令状态；失败由定时 Job 重试 + 告警。
- **权限约束**：仅订单处于可使用时段的用户/员工可发通电；平台/企业管理员可运维断电。

### 2.10 cs · 客服

- 用户发起会话（绑定 tenant）。
- 消息：文本/图片；企业客服在管理端回复。
- 可选接入微信客服，首期自建会话即可。

---

## 3. 模块间通信

首期 **进程内 Spring 事件 / 应用服务编排**：

| 事件 | 生产者 | 消费者 |
|------|--------|--------|
| `OrderPaidEvent` | payment | order 确认、point 赠送、sms 通知、iot 可选预授权 |
| `OrderCancelledEvent` | order | room 释库存、payment 退款、sms |
| `OrderStartedEvent` | order | iot POWER_ON、sms |
| `OrderEndedEvent` | order | iot POWER_OFF、point 结算 |
| `TenantOpenedEvent` | tenant | 缓存主页配置、通知管理员 |

单体部署下始终使用进程内 Spring Event，**不引入 MQ**。

---

## 4. 外部系统适配

| 适配器 | 接口抽象 | 实现 |
|--------|----------|------|
| `WxMaClient` | 登录、手机号 | 微信小程序 SDK |
| `WxPayClient` | 下单/回调/退款 | 微信支付 V3 |
| `SmsClient` | send(template, phone, params) | 阿里云/腾讯云短信 |
| `OssClient` | upload/signUrl | OSS/COS |
| `DeviceGateway` | sendCommand / parseReport | MQTT 或 HTTP |

所有适配器置于 `infrastructure` 包，业务只依赖接口，便于 mock 与切换供应商。
