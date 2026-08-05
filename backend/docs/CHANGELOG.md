# 文档修订记录

| 版本 | 日期 | 说明 |
|------|------|------|
| v0.1 | 2026-07-24 | 初稿：架构、模块、库表、调用链、接口与约定、小程序与管理端 |
| v0.2 | 2026-08-06 | 单体部署精简：去掉 MQ，改用 @Async + @Scheduled；对齐 yudao-module-booking；新增 pay_expire_at；HTTP 仅 GET/POST（POST JSON Body）；新增 Cursor 规则（deployment / code-style / api）；新增 ai-dev 分步开发文档 01–12 |
| v0.2.1 | 2026-08-06 | 数据库复用 init.sql；booking 字段 ALTER 到 system_tenant |
| v0.2.2 | 2026-08-06 | 删除入驻申请（rb_tenant_apply）；取消 rb_tenant_profile，扩展字段并入 system_tenant |
