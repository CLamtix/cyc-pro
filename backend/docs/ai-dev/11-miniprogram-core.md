# 11 · 小程序 · 核心流程

## 目标

- booking 小程序：企业主页、房间详情、选时段
- 下单、支付、订单详情（不含开闸）
- `utils/request.js` 封装（GET/POST + JSON）

## 前置条件

[03-tenant-auth.md](03-tenant-auth.md)、[04-room.md](04-room.md)、[05-order-payment.md](05-order-payment.md)

## 参考实现

- 目录：[booking/README.md](../../../booking/README.md)
- 请求：现有 `booking/src/utils/request.js`
- 页面设计：[07-miniprogram.md](../07-miniprogram.md)

## 数据与接口

- 页面结构：[07-miniprogram.md](../07-miniprogram.md) §2–§4
- 接口：home、rooms、availability、orders/create、payments/prepay

## 实现清单

```
booking/src/
  api/tenant.js, room.js, order.js, payment.js
  pages/tenant/home.vue
  pages/room/detail.vue
  pages/order/create.vue, pay.vue, detail.vue
  utils/request.js       # 统一 GET/POST JSON
  store/tenant.js        # currentTenantCode
  pages.json             # 路由注册
```

## 约束提醒

- **仅 GET/POST**；POST 必须 JSON body + `Content-Type: application/json`
- 金额展示 `/100` 转元
- 未开业 20002 占位页
- 写接口带 `Idempotency-Key`

## 验收标准

- [ ] 扫码 `?code=` 进入主页展示房间
- [ ] 选时段 → 确认 → 创建订单
- [ ] prepay → wx.requestPayment 成功跳转详情
- [ ] Token 过期重登保留 tenantCode

## 本批次不做

- 开闸按钮（12 批）
- 会员、客服（12 批）
- 订阅消息
