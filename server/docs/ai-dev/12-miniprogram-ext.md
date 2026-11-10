# 12 · 小程序 · 扩展功能

## 目标

- 订单开闸/结束、订单列表
- 会员与积分页
- 客服聊天
- 个人中心

## 前置条件

[06-iot.md](06-iot.md)、[07-member-point.md](07-member-point.md)、[08-sms-cs.md](08-sms-cs.md)、[11-miniprogram-core.md](11-miniprogram-core.md)

## 参考实现

- 11 批 request 封装与页面风格
- [07-miniprogram.md](../07-miniprogram.md) §5、§7

## 数据与接口

- 开闸：[04-call-chains.md](../04-call-chains.md) §4
- 接口：orders/start|finish|page、members/me、points、cs

## 实现清单

```
miniapp/src/
  api/order.js（扩展）, member.js, point.js, cs.js
  pages/order/list.vue
  pages/order/detail.vue   # 增加开闸/结束按钮
  pages/member/index.vue
  pages/cs/chat.vue
  pages/user/index.vue
```

## 约束提醒

- `POST /orders/start` Body `{ "orderId": "..." }`
- 开闸按钮防重复点击；错误码 26002 引导客服
- CS 首期 HTTP 轮询拉消息

## 验收标准

- [ ] PAID 且在时段内可开闸，IN_USE 可结束
- [ ] 订单列表分页
- [ ] 会员页展示等级与积分
- [ ] 客服发文本消息

## 本批次不做

- 员工核销分包 package-merchant
- 订阅消息
- 平台首页附近企业（可选）
