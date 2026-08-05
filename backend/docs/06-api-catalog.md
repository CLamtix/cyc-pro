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

## 2. 企业主页 / 租户 `tenant`

| 方法 | 路径 | 角色 | 说明 |
|------|------|------|------|
| GET | `/api/v1/tenant/home` | 公开 | 企业主页聚合 |
| POST | `/api/v1/merchant/tenant/apply` | C→申请人 | 提交入驻 |
| GET | `/api/v1/merchant/tenant/profile` | M | 本企业资料 |
| POST | `/api/v1/merchant/tenant/update-profile` | M | 更新资料/主页配置 |
| POST | `/api/v1/merchant/tenant/open` | M(OWNER) | 开业 |
| POST | `/api/v1/merchant/tenant/close` | M(OWNER) | 歇业 |
| GET | `/api/v1/ops/tenant/applies` | O | 入驻审核列表 |
| POST | `/api/v1/ops/tenant/applies/{id}/approve` | O | 通过 |
| POST | `/api/v1/ops/tenant/applies/{id}/reject` | O | 拒绝 |

### GET `/api/v1/tenant/home?code={tenantCode}`

响应 data：

```json
{
  "tenant": {
    "code": "abc123",
    "name": "星火自习室",
    "logoUrl": "https://...",
    "status": "OPEN",
    "address": "xx路xx号",
    "latitude": 31.2,
    "longitude": 121.5
  },
  "home": {
    "banners": ["https://..."],
    "notice": "今日营业 09:00-22:00",
    "themeColor": "#1F6FEB",
    "businessHours": "09:00-22:00",
    "csEnabled": true
  },
  "rooms": [
    {
      "id": "10",
      "name": "阳光房 A",
      "coverUrl": "https://...",
      "capacity": 4,
      "startingPriceFen": 3000,
      "tags": ["空调", "白板"]
    }
  ]
}
```

未开业：`code=20002`，或 `status!=OPEN` 且 `rooms=[]`（产品二选一，推荐明确错误码）。

### POST `/api/v1/merchant/tenant/open`

响应 data：

```json
{
  "tenantCode": "abc123",
  "miniProgramPath": "pages/tenant/home?code=abc123",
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
