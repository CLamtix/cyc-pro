# 02 · 数据库建表

## 目标

- 编写 booking 模块全部 `rb_*` 建表 SQL
- 含 `rb_order.pay_expire_at` 与 `idx_status_expire` 索引
- 在芋道 SQL 目录或模块 `resources/sql/` 落地

## 前置条件

[01-scaffold.md](01-scaffold.md)

## 参考实现

- 现有 SQL 风格：`backend/sql/` 或 `yudao-module-system` 下 migration 文件
- 表设计：[03-database.md](../03-database.md) 全文

## 数据与接口

- [03-database.md](../03-database.md) — 全部 `rb_*` 表、字段、索引、枚举

## 实现清单

```
backend/yudao-module-booking/src/main/resources/sql/
  booking.sql                    # 或拆 booking-tenant.sql / booking-order.sql
```

需包含表（至少）：

- `rb_tenant`, `rb_tenant_apply`, `rb_staff`
- `rb_user`, `rb_admin_user`（或复用 system 用户表，文档注明）
- `rb_room`, `rb_room_image`, `rb_room_price_rule`, `rb_room_busy`
- `rb_order`（含 `pay_expire_at`）, `rb_payment`, `rb_refund`
- `rb_member`, `rb_member_level`, `rb_point_account`, `rb_point_ledger`
- `rb_sms_template`, `rb_sms_record`, `rb_sms_code`
- `rb_iot_device`, `rb_room_device`, `rb_iot_command`
- `rb_cs_session`, `rb_cs_message`
- `rb_audit_log`, `rb_idempotent`

## 约束提醒

- 金额字段 INT 分；时间 DATETIME(3)；逻辑删除 `deleted`
- 多租户表含 `tenant_id`
- 不建 MQ 相关表

## 验收标准

- [ ] SQL 可在 MySQL 8 执行无报错
- [ ] `rb_order` 含 `pay_expire_at` 及 `idx_status_expire (status, pay_expire_at)`
- [ ] 主键、唯一键与文档一致

## 本批次不做

- DO / Mapper Java 代码（下一批或 03 一起做）
- 菜单权限 SQL
