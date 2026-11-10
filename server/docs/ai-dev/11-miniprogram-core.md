# 11 · 小程序 · 核心流程

## 目标

- booking 小程序：店铺主页、房间详情、选时段
- 下单、支付、订单详情（不含开闸）
- `utils/request.js` 封装（GET/POST + JSON）

## 前置条件

[03-tenant-auth.md](03-tenant-auth.md)、[04-room.md](04-room.md)、[05-order-payment.md](05-order-payment.md)

## 参考实现

- 目录：[miniapp/README.md](../../../miniapp/README.md)
- 请求：现有 `miniapp/src/utils/request.js`
- 页面设计：[07-miniprogram.md](../07-miniprogram.md)

## 数据与接口

- 页面结构：[07-miniprogram.md](../07-miniprogram.md) §2–§4
- 接口：`/booking/entry/resolve`、`/booking/shop/home`、`/booking/merchant/shops`、rooms、orders/create、payments/prepay

## 实现清单

```
miniapp/src/
  api/shop.js, room.js, order.js, payment.js
  pages/shop/home.vue
  pages/merchant/shops.vue
  pages/tenant/home.vue   # 兼容 redirect
  pages/room/detail.vue
  pages/order/create.vue, pay.vue, detail.vue
  utils/request.js
  store/shop.js           # currentShopCode
  pages.json
```

## 约束提醒

- **仅 GET/POST**；POST 必须 JSON body + `Content-Type: application/json`
- 金额展示 `/100` 转元
- 未开业 20002；租户停用 20009
- 写接口带 `Idempotency-Key`
- 主参数 `shopCode`；Header 仍可带 `X-Tenant-Code`（值为 shopCode）

## 验收标准

- [ ] 扫码 `?code=`（店码）进入主页展示房间
- [ ] 商户码进入选店页
- [ ] 旧 `pages/tenant/home?code=` 仍可进原店
- [ ] 选时段 → 确认 → 创建订单
- [ ] Token 过期重登保留 shopCode

## 本批次不做

- 开闸按钮（12 批）
- 会员、客服（12 批）
- 订阅消息
