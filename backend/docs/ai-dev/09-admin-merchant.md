# 09 · 管理端 · 企业后台

## 目标

- admin 前端：企业管理后台菜单与页面
- 对接 03–08 批 merchant API
- 房间、订单、设备、会员积分、客服、短信记录

## 前置条件

后端对应模块至少完成：

- 03 租户、04 房间、05 订单、06 IoT、07 积分、08 客服

## 参考实现

- API：[admin/src/api/system/user/index.ts](../../../admin/src/api/system/user/index.ts)
- 页面：[admin/src/views/system/user/index.vue](../../../admin/src/views/system/user/index.vue)
- 菜单路由：admin 现有 router 配置

## 数据与接口

- 菜单结构：[08-admin.md](../08-admin.md) §1.1
- 接口：[06-api-catalog.md](../06-api-catalog.md) merchant 段
- HTTP 约定：[05-api-convention.md](../05-api-convention.md) §1.10

## 实现清单

```
admin/src/
  api/booking/
    tenant.ts, room.ts, order.ts, device.ts, point.ts, cs.ts
  views/booking/
    tenant/          # 企业信息、开业
    room/            # 列表、表单
    order/           # 列表、详情、开闸
    device/          # 设备、绑定
    point/           # 积分调账
    cs/              # 会话列表、聊天
  router/modules/booking.ts
```

## 约束提醒

- Axios：**仅 GET/POST**；写操作用 `data` 传 JSON，不用 PUT/DELETE
- 与后端路径、字段 camelCase 对齐
- 开闸/关闸二次确认 + reason

## 验收标准

- [ ] 登录 merchant 账号可见 booking 菜单
- [ ] 房间 CRUD、上下架流程通
- [ ] 订单列表、代客开/关闸
- [ ] 设备绑定、指令日志只读
- [ ] 客服回复会话

## 本批次不做

- 运营后台（10 批）
- 复杂报表、导出
