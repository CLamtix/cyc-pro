# 06 · 接口清单

> 响应均为统一包 `{ code, message, data, requestId, timestamp }`，下表只描述 `data` 与入参。  
> 标注：**公开** = 可无登录；**C** = 小程序用户；**M** = 企业员工；**O** = 平台运营。

---

## 1. 认证 `auth`

| 方法 | 路径 | 角色 | 说明 |
|------|------|------|------|
| POST | `/api/v1/auth/wx-login` | 公开 | 微信登录 |
| POST | `/api/v1/auth/refresh` | C/M | 刷新 Token（可选） |
| POST | `/api/v1/merchant/auth/login` | 公开 | 商家账密/短信登录 |
| POST | `/api/v1/ops/auth/login` | 公开 | 运营登录 |
| GET | `/api/v1/auth/me` | C/M/O | 当前用户信息 |

### POST `/api/v1/auth/wx-login`

请求：

```json
{ "code": "wx_login_code", "tenantCode": "abc123" }
```

响应 data：

```json
{
  "token": "eyJ...",
  "expiresIn": 604800,
  "user": {
    "id": "1",
    "nickname": "张三",
    "avatar": "https://...",
    "mobileMasked": "138****5678"
  }
}
```

---

## 2. 店铺主页 / 入口 `shop` · `merchant` · `entry`

| 方法 | 路径 | 角色 | 说明 |
|------|------|------|------|
| GET | `/app-api/booking/entry/resolve` | 公开 | 解析入口码 SHOP / MERCHANT |
| GET | `/app-api/booking/shop/home` | 公开 | 店铺主页聚合 |
| GET | `/app-api/booking/merchant/shops` | 公开 | 商户下店铺列表（选店） |
| GET | `/app-api/booking/tenant/home` | 公开 | **兼容**旧企业主页（委托店铺） |

> 管理端开业请用 `/booking/merchant/shops/open`；旧 `/booking/merchant/tenant/open` 已 Deprecated。

### GET `/app-api/booking/shop/home?code={shopCode}`

响应 data：`{ shop, home, rooms }`（字段语义同原 tenant 主页，主体改为 shop）。

未开业：`code=20002`；歇业可返回 `shop.status=CLOSED`；租户停用：`code=20009`。

### GET `/app-api/booking/merchant/shops?code={merchantCode}`

响应 data：`{ merchantCode, name, logoUrl, shops:[{ shopCode, name, status, ... }] }`。

小程序路径示例：`pages/shop/home?code=s1a2b3c4` / `pages/merchant/shops?code=m1a2b3c4`。

---

## 2b. 企业主页 / 租户 `tenant`（兼容，勿作新开发入口）

| 方法 | 路径 | 角色 | 说明 |
|------|------|------|------|
| GET | `/api/v1/tenant/home` | 公开 | 兼容旧企业主页聚合 |
| GET | `/api/v1/merchant/tenant/get` | M | 本企业资料（Deprecated） |
| POST | `/api/v1/merchant/tenant/update-profile` | M | 更新资料（Deprecated） |
| POST | `/api/v1/merchant/tenant/open` | M | 开业（Deprecated，委托默认店） |
| POST | `/api/v1/merchant/tenant/close` | M | 歇业（Deprecated） |

> 租户创建、账号分配：复用芋道 system 模块「租户管理」，booking **不提供** 入驻申请/审核 API。

### GET `/api/v1/tenant/home?code={tenantCode}`

响应 data 仍为 `{ tenant, home, rooms }`（兼容字段名）。新客户端请用 `/booking/shop/home`。

### POST `/api/v1/merchant/tenant/open`

响应 data：

```json
{
  "tenantCode": "abc123",
  "miniProgramPath": "pages/shop/home?code=abc123",
  "openedAt": "2026-07-24T10:00:00+08:00"
}
```

---

## 3. 房间 `room`

| 方法 | 路径 | 角色 | 说明 |
|------|------|------|------|
| GET | `/api/v1/rooms` | 公开 | 房间列表 `tenantCode` |
| GET | `/api/v1/rooms/get?id={id}` | 公开 | 详情 |
| GET | `/api/v1/rooms/availability?roomId={id}&date=` | 公开 | 某日可约 |
| POST | `/api/v1/merchant/rooms/create` | M | 新建 |
| POST | `/api/v1/merchant/rooms/update` | M | 编辑 |
| POST | `/api/v1/merchant/rooms/update-status` | M | 上架/下架 |
| POST | `/api/v1/merchant/rooms/update-price-rules` | M | 价格规则 |
| POST | `/api/v1/merchant/rooms/update-images` | M | 图片绑定 |
| POST | `/api/v1/merchant/rooms/delete` | M | 逻辑删除 |

### GET `/api/v1/rooms/availability?roomId=10&date=2026-07-25`

```json
{
  "date": "2026-07-25",
  "slotMinutes": 60,
  "slots": [
    { "startAt": "2026-07-25T09:00:00+08:00", "endAt": "2026-07-25T10:00:00+08:00", "status": "OPEN", "priceFen": 3000 },
    { "startAt": "2026-07-25T10:00:00+08:00", "endAt": "2026-07-25T11:00:00+08:00", "status": "SOLD", "priceFen": 3000 }
  ]
}
```

### POST `/api/v1/merchant/rooms/create` 请求示例

```json
{
  "name": "阳光房 A",
  "description": "安静靠窗...",
  "coverUrl": "https://oss/.../a.jpg",
  "imageUrls": ["https://oss/.../a.jpg", "https://oss/.../b.jpg"],
  "capacity": 4,
  "tags": ["空调", "白板"],
  "priceRules": [
    {
      "ruleType": "HOURLY",
      "dayType": "ALL",
      "durationMinutes": 60,
      "priceFen": 3000,
      "memberPriceFen": 2700,
      "depositFen": 0
    }
  ]
}
```

---

## 4. 订单 `order`

| 方法 | 路径 | 角色 | 说明 |
|------|------|------|------|
| POST | `/api/v1/orders/create` | C | 创建订单 |
| GET | `/api/v1/orders/page` | C | 我的订单 |
| GET | `/api/v1/orders/get?id={id}` | C | 详情 |
| POST | `/api/v1/orders/cancel` | C | 取消 |
| POST | `/api/v1/orders/start` | C | 开始使用/开闸 |
| POST | `/api/v1/orders/finish` | C | 提前结束 |
| GET | `/api/v1/merchant/orders/page` | M | 企业订单 |
| POST | `/api/v1/merchant/orders/power-on` | M | 代客开闸 |
| POST | `/api/v1/merchant/orders/power-off` | M | 强制关闸 |

### POST `/api/v1/orders/create`

请求：

```json
{
  "tenantCode": "abc123",
  "roomId": "10",
  "startAt": "2026-07-25T14:00:00+08:00",
  "endAt": "2026-07-25T16:00:00+08:00",
  "pointDeduct": 100,
  "contactMobile": "13800138000",
  "remark": ""
}
```

响应 data：

```json
{
  "orderId": "10001",
  "orderNo": "RB202607250001",
  "amountFen": 6000,
  "discountFen": 0,
  "pointDeductFen": 100,
  "payAmountFen": 5900,
  "status": "CREATED",
  "payExpireAt": "2026-07-24T23:45:00+08:00"
}
```

Header 建议：`Idempotency-Key: {uuid}`。

---

## 5. 支付 `payment`

| 方法 | 路径 | 角色 | 说明 |
|------|------|------|------|
| POST | `/api/v1/payments/prepay` | C | 获取小程序支付参数 |
| POST | `/api/v1/payments/wx/notify` | 微信 | 支付回调 |
| POST | `/api/v1/payments/wx/refund-notify` | 微信 | 退款回调 |

### POST `/api/v1/payments/prepay`

请求：`{ "orderId": "10001" }`

响应 data（直传 `wx.requestPayment`）：

```json
{
  "timeStamp": "1721832000",
  "nonceStr": "xxx",
  "package": "prepay_id=xxx",
  "signType": "RSA",
  "paySign": "xxx"
}
```

---

## 6. 会员 / 积分

| 方法 | 路径 | 角色 | 说明 |
|------|------|------|------|
| GET | `/api/v1/members/me` | C | 当前企业会员 |
| GET | `/api/v1/points/me` | C | 积分余额 |
| GET | `/api/v1/points/ledgers` | C | 积分流水 |
| POST | `/api/v1/merchant/points/adjust` | M | 人工调账 |

`X-Tenant-Code` 必填。

---

## 7. 短信

| 方法 | 路径 | 角色 | 说明 |
|------|------|------|------|
| POST | `/api/v1/sms/code` | 公开 | 发送验证码 |
| POST | `/api/v1/sms/code/verify` | 公开 | 校验（或内嵌登录） |

请求：`{ "mobile": "13800138000", "scene": "LOGIN" }`  
错误：`25004` 频控。

---

## 8. 物联网

| 方法 | 路径 | 角色 | 说明 |
|------|------|------|------|
| GET | `/api/v1/merchant/devices` | M | 设备列表 |
| POST | `/api/v1/merchant/devices` | M | 登记设备 |
| POST | `/api/v1/merchant/rooms/bind-device` | M | 绑定房间 |
| POST | `/api/v1/merchant/devices/command` | M | 运维指令 |
| GET | `/api/v1/merchant/iot/commands` | M | 指令记录 |
| POST | `/api/v1/iot/callback` | 设备 | 回执 |
| POST | `/api/v1/iot/heartbeat` | 设备 | 心跳 |

### POST `/api/v1/merchant/devices/command`

```json
{ "deviceId": "1", "command": "POWER_OFF", "reason": "手动运维" }
```

响应：`{ "requestId": "...", "status": "PENDING" }`

---

## 9. 客服

| 方法 | 路径 | 角色 | 说明 |
|------|------|------|------|
| POST | `/api/v1/cs/sessions/create` | C | 创建/获取会话 |
| GET | `/api/v1/cs/messages/page?sessionId=` | C | 拉消息 |
| POST | `/api/v1/cs/messages/create` | C | 发消息 |
| GET | `/api/v1/merchant/cs/sessions/page` | M | 会话列表 |
| POST | `/api/v1/merchant/cs/messages/create` | M | 客服回复 |
| POST | `/api/v1/merchant/cs/sessions/close` | M | 关闭 |

---

## 10. 文件

| 方法 | 路径 | 角色 | 说明 |
|------|------|------|------|
| POST | `/api/v1/files/upload-token` | C/M | OSS 直传凭证 |

```json
// request
{ "bizType": "ROOM_IMAGE", "ext": "jpg" }
// data
{ "uploadUrl": "...", "fileUrl": "https://cdn/.../x.jpg", "headers": {} }
```
