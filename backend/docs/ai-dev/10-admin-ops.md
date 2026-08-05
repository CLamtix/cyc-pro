# 10 · 管理端 · 运营后台

## 目标

- admin 前端：平台运营后台
- 入驻审核列表、通过/拒绝
- 企业巡检（只读）、强制歇业

## 前置条件

[03-tenant-auth.md](03-tenant-auth.md)

## 参考实现

- 审核类页面可参考 system 模块列表 + 详情弹窗
- API 风格同 09 批

## 数据与接口

- 菜单：[08-admin.md](../08-admin.md) §2.1
- 接口：[06-api-catalog.md](../06-api-catalog.md) §2 ops 段

## 实现清单

```
admin/src/
  api/booking/ops.ts
  views/booking/ops/
    apply/           # 入驻审核
    tenant/          # 企业列表、强制歇业
  router/modules/booking-ops.ts
```

接口示例：

- `GET /ops/tenant/applies/page`
- `POST /ops/tenant/apply/approve` Body `{ "id": "..." }`
- `POST /ops/tenant/apply/reject` Body `{ "id", "remark" }`

## 约束提醒

- 仅 GET/POST + JSON Body
- ops 角色权限 `@PreAuthorize`

## 验收标准

- [ ] 审核通过创建租户 APPROVED
- [ ] 拒绝填写 remark
- [ ] 跨租户列表脱敏展示

## 本批次不做

- 企业后台功能（09 批）
- 全局配置复杂表单（可后续迭代）
