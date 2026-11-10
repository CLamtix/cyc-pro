# 10 · 管理端 · 运营后台（booking 扩展）

## 目标

- **复用** admin 已有「租户管理」（system 模块），不开发入驻申请/审核
- booking 运营扩展：租户 booking 状态巡检、强制歇业
- 跨租户订单只读巡检（可选）

## 前置条件

[03-tenant-auth.md](03-tenant-auth.md)

## 参考实现

- 租户管理：admin 已有 `views/system/tenant/`（芋道内置）
- API 风格同 09 批

## 数据与接口

- 菜单：[08-admin.md](../08-admin.md) §2.1
- 强制歇业等 booking 接口见 [06-api-catalog.md](../06-api-catalog.md)（如有补充）

## 实现清单

```
admin/src/
  api/booking/ops.ts          # 仅 booking 扩展 API
  views/booking/ops/
    tenant/                   # booking_status 列表、强制歇业
  router/modules/booking-ops.ts   # 可选，挂载在运营菜单下
```

接口示例（booking 模块，如有需要）：

- `GET /ops/tenant/booking-page` — 带 booking_status、tenant_code 的租户列表
- `POST /ops/tenant/force-close` Body `{ "tenantId": "..." }`

**不实现**：入驻申请列表、approve/reject、apply 相关页面。

## 约束提醒

- 租户 CRUD 走 system 模块现有页面与 API
- 仅 GET/POST + JSON Body

## 验收标准

- [ ] 运营可在 system 租户管理创建租户（无 booking 重复页面）
- [ ] booking 扩展页可查看 booking_status / tenant_code
- [ ] 强制歇业后小程序主页显示歇业态

## 本批次不做

- 入驻审核全流程
- 企业 merchant 后台（09 批）
