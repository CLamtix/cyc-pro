# 02 · 数据库建表

## 目标

- 编写 booking 模块**业务增量** SQL（`rb_*` 前缀）
- **扩展** `system_tenant` 表字段（booking 业务信息直接加列，不建 `rb_tenant_profile`）
- **不建** 入驻申请表（无 `rb_tenant_apply`，租户由平台在芋道租户管理中创建）
- 含 `rb_order.pay_expire_at` 与 `idx_status_expire` 索引

## 前置条件

[01-scaffold.md](01-scaffold.md)

## 参考实现

- **已有表结构（必读）**：[script/sql/init.sql](../../script/sql/init.sql)
- 业务表设计：[03-database.md](../03-database.md)
- 租户 DO：[TenantDO.java](../../yudao-module-system/src/main/java/cn/iocoder/yudao/module/system/dal/dataobject/tenant/TenantDO.java)

## 复用 vs 新建

### 直接复用 init.sql（禁止重复建表）

| 业务概念 | 复用表 | 说明 |
|---------|--------|------|
| 企业/租户 | `system_tenant` | **ALTER 增列** booking 字段（见下节） |
| 企业员工 | `system_users` + `system_user_role` | 无 rb_staff |
| C 端微信登录 | `system_social_user` + `system_social_user_bind` | |
| 短信 | `system_sms_*` | 调用 SmsSendService |
| 审计/文件 | `system_operate_log` / `infra_file` | |

> **不建**：`rb_tenant`、`rb_tenant_profile`、`rb_tenant_apply`、`rb_staff`、`rb_user`、`rb_sms_*`

### booking 需新建表（`rb_*`）

- `rb_room` ~ `rb_room_busy`
- `rb_order` ~ `rb_refund`（含 `pay_expire_at`）
- `rb_member` ~ `rb_point_ledger`
- `rb_iot_*`、`rb_cs_*`
- `rb_idempotent`（可选）

## system_tenant 扩展（ALTER，非新表）

在 `booking.sql` 开头增加迁移（MySQL 8）：

```sql
-- booking：扩展 system_tenant，勿新建 rb_tenant_profile
ALTER TABLE `system_tenant`
  ADD COLUMN `tenant_code` varchar(32) NULL COMMENT '小程序入口 code，开业后生成' AFTER `name`,
  ADD COLUMN `short_name` varchar(32) NULL COMMENT '展示简称' AFTER `tenant_code`,
  ADD COLUMN `logo_url` varchar(512) NULL COMMENT 'Logo' AFTER `short_name`,
  ADD COLUMN `category` varchar(32) NULL COMMENT '业态' AFTER `logo_url`,
  ADD COLUMN `booking_status` varchar(16) NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/OPEN/CLOSED' AFTER `category`,
  ADD COLUMN `opened_at` datetime NULL COMMENT '开业时间' AFTER `booking_status`,
  ADD COLUMN `address` varchar(256) NULL COMMENT '地址' AFTER `opened_at`,
  ADD COLUMN `latitude` decimal(10,7) NULL COMMENT '纬度' AFTER `address`,
  ADD COLUMN `longitude` decimal(10,7) NULL COMMENT '经度' AFTER `latitude`,
  ADD COLUMN `wx_mch_id` varchar(32) NULL COMMENT '微信商户号' AFTER `longitude`,
  ADD COLUMN `config_json` json NULL COMMENT '主页配置' AFTER `wx_mch_id`;

ALTER TABLE `system_tenant`
  ADD UNIQUE INDEX `uk_tenant_code` (`tenant_code`),
  ADD INDEX `idx_booking_status` (`booking_status`);
```

同步修改 **`TenantDO`**（`yudao-module-system` 或 booking 模块扩展 DO 映射同表）增加上述字段。

## 实现清单

```
backend/yudao-module-booking/src/main/resources/sql/
  booking.sql    # 1) ALTER system_tenant  2) CREATE rb_* 业务表
```

`booking.sql` 业务表（不含 tenant 扩展表）：

- `rb_room`, `rb_room_image`, `rb_room_price_rule`, `rb_room_busy`
- `rb_order`, `rb_payment`, `rb_refund`
- `rb_member`, `rb_member_level`, `rb_point_account`, `rb_point_ledger`
- `rb_iot_device`, `rb_room_device`, `rb_iot_command`
- `rb_cs_session`, `rb_cs_message`
- `rb_idempotent`（可选）

## 约束提醒

- 字段命名与芋道一致：`create_time` / `update_time` / `creator` / `updater`
- SQL **不要** DROP 任何 `system_*` 表
- 无入驻申请相关表与接口

## 验收标准

- [ ] `booking.sql` 在 init.sql 库上增量执行成功
- [ ] `system_tenant` 含 booking 扩展列，**无** `rb_tenant_profile` / `rb_tenant_apply`
- [ ] `rb_order` 含 `pay_expire_at` 及 `idx_status_expire`

## 本批次不做

- DO / Mapper（03 批）
- 菜单权限 SQL
- 修改 init.sql 源文件（仅增量 migration）
