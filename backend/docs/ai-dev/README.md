# AI 分步开发指南

本目录将微信预约项目拆分为 **13 个独立批次**，供多轮 AI 对话逐步实现。每批控制在约 1 个对话窗口（200k context）内可完成。

## 使用方式

1. 按序号顺序执行（01 → 12），勿跳过前置依赖
2. 新开对话，粘贴以下模板：

```
请按 backend/docs/ai-dev/XX-xxx.md 实现本批次功能。

必须遵循：
- backend/.cursor/rules/room-booking-deployment.mdc
- backend/.cursor/rules/room-booking-api.mdc
- backend/.cursor/rules/room-booking-code-style.mdc
- backend/.cursor/rules/yudao-fullstack.mdc（全栈同步改 admin / booking）
```

3. 完成后对照该文档「验收标准」自测，再进入下一批

## 全局约束（摘要）

| 项 | 约定 |
|----|------|
| 部署 | 单体 yudao-server，单实例，不集群 |
| 中间件 | 仅 MySQL + Redis，**禁止 MQ** |
| HTTP | 仅 GET / POST；POST 必须 JSON Body |
| 异步 | `@Async` + `@Scheduled` + Spring Event |
| 注释 | 类/方法 Javadoc；方法内 `// 1.` 序号步骤 |
| 工程 | `yudao-module-booking`；租户/员工/短信复用 `system_*`（见 init.sql） |

## 批次索引

| 序号 | 文件 | 内容 | 前置 |
|------|------|------|------|
| 01 | [01-scaffold.md](01-scaffold.md) | 模块脚手架、pom、Scheduling/Async | — |
| 02 | [02-database.md](02-database.md) | 增量 SQL（rb_*）；复用 init.sql 中 system_* 表 | 01 |
| 03 | [03-tenant-auth.md](03-tenant-auth.md) | 开业/资料/微信登录（无入驻申请） | 02 |
| 04 | [04-room.md](04-room.md) | 房间 CRUD、availability、库存锁 | 03 |
| 05 | [05-order-payment.md](05-order-payment.md) | 下单、支付、超时关单 Job | 04 |
| 06 | [06-iot.md](06-iot.md) | 设备、开闸/关闸、重试 Job | 05 |
| 07 | [07-member-point.md](07-member-point.md) | 会员、积分 | 05 |
| 08 | [08-sms-cs.md](08-sms-cs.md) | 短信、客服 | 03 |
| 09 | [09-admin-merchant.md](09-admin-merchant.md) | 管理端·企业后台 | 04–08 |
| 10 | [10-admin-ops.md](10-admin-ops.md) | 运营端 booking 扩展（复用 system 租户管理） | 03 |
| 11 | [11-miniprogram-core.md](11-miniprogram-core.md) | 小程序·主页/下单/支付 | 03–05 |
| 12 | [12-miniprogram-ext.md](12-miniprogram-ext.md) | 小程序·开闸/会员/客服 | 06–08 |

## 参考文档

- 架构：[01-overview.md](../01-overview.md)
- 模块：[02-modules.md](../02-modules.md)
- 数据库：[03-database.md](../03-database.md)
- 调用链：[04-call-chains.md](../04-call-chains.md)
- 接口约定：[05-api-convention.md](../05-api-convention.md)
- 接口清单：[06-api-catalog.md](../06-api-catalog.md)
- 小程序：[07-miniprogram.md](../07-miniprogram.md)
- 管理端：[08-admin.md](../08-admin.md)

## 文档模板说明

每份 `XX-*.md` 均包含：

1. **目标** — 本批交付物
2. **前置条件** — 依赖序号
3. **参考实现** — 芋道现有代码路径
4. **数据与接口** — 引用 docs 章节
5. **实现清单** — 文件列表
6. **约束提醒** — cursor rules 要点
7. **验收标准** — 可测检查项
8. **本批次不做** — out-of-scope
