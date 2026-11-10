# 03 · 数据库设计

> 约定：主键均为 `BIGINT`；金额单位 **分**；时间字段与芋道一致用 `create_time` / `update_time`；逻辑删除 `deleted`（bit）；多租户业务表含 `tenant_id`。  
> 表名前缀：booking 业务表 `rb_`；**租户、员工、短信、审计等复用 `system_*` / `infra_*`（见 [script/sql/init.sql](../../script/sql/init.sql)）**。

## 表复用总览

| 类别 | 复用（init.sql 已有） | booking 增量 |
|------|------------------------|--------------|
| 租户主体 | `system_tenant`（**ALTER 增列** booking 字段） | — |
| 员工/权限 | `system_users`、`system_role`、`system_user_role` | — |
| C 端登录 | `system_social_user`、`system_social_user_bind` | — |
| 短信 | `system_sms_code/log/template/channel` | — |
| 审计/文件 | `system_operate_log`、`infra_file` | — |
| 房间/订单/IoT/客服/积分 | — | 见下文各节 |

## ER 关系（核心）

```
system_tenant（含 booking 扩展字段）
    │
    ├──* rb_room 1──* rb_room_image
    │         *── rb_room_device ──* rb_iot_device
    │
    ├──* rb_member ──* rb_point_account ──* rb_point_ledger
    ├──* rb_order ──1 rb_payment
    └──* rb_cs_session ──* rb_cs_message

system_users (tenant_id) ── 企业员工，经 system_user_role 授权
system_social_user_bind (user_type=MEMBER) ── C 端用户，rb_member.user_id 关联
```

---

## 1. 租户与组织

### system_tenant · 企业主体（复用 + 扩展字段）

init.sql 已有字段：`id`, `name`, `contact_user_id`, `contact_name`, `contact_mobile`, `status`, `package_id`, `expire_time`, `account_count` 等。

booking 模块通过 **ALTER TABLE** 在同一表上增加以下列（见 [ai-dev/02-database.md](ai-dev/02-database.md) 迁移脚本）；同步扩展 `TenantDO`：

| 字段 | 类型 | 说明 |
|------|------|------|
| tenant_code | VARCHAR(32) UK NULL | 开业后对外 code，小程序入口 |
| short_name | VARCHAR(32) NULL | 展示简称 |
| logo_url | VARCHAR(512) NULL | |
| category | VARCHAR(32) NULL | 业态：STUDY/CHESS/BILLIARD/MEETING... |
| booking_status | VARCHAR(16) NULL | DRAFT / OPEN / CLOSED（默认 DRAFT） |
| opened_at | DATETIME NULL | 开业时间 |
| address | VARCHAR(256) NULL | |
| latitude | DECIMAL(10,7) NULL | |
| longitude | DECIMAL(10,7) NULL | |
| wx_mch_id | VARCHAR(32) NULL | 微信支付商户号 |
| config_json | JSON NULL | 主页主题、公告、营业时间等 |

索引：`uk_tenant_code`（tenant_code 非空唯一）；`idx_booking_status`。

> **无入驻申请流程**：租户由平台在芋道「租户管理」中直接创建；企业管理员登录后完善资料并开业。**不建** `rb_tenant_apply`、`rb_tenant_profile`。

### 企业员工（复用 system_users，勿新建 rb_staff）

- 员工即 `system_users`（`tenant_id` 指向所属企业）
- 角色通过 `system_user_role` → `system_role` 配置（OWNER/ADMIN/STAFF 用角色编码区分）
- 登录走芋道管理端 `AdminAuthService`

---

## 2. 用户与鉴权

### C 端用户（复用 system_social_*）

- 微信小程序：`system_social_user`（openid 等）+ `system_social_user_bind`（`user_type=1` MEMBER）
- booking 不建 `rb_user`；订单 `user_id`、会员 `rb_member.user_id` 关联 MEMBER 类型用户编号

### 管理端用户（复用 system_users）

- 平台运营 / 企业管理员：`system_users` + OAuth2 Token
- 不建 `rb_admin_user`

### RBAC（复用 system_role 等）

- `system_role`、`system_role_menu`、`system_menu` — 菜单与接口权限
- 不建 `rb_role` / `rb_permission`

---

## 3. 房间与价格

### rb_room

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | |
| tenant_id | BIGINT | |
| name | VARCHAR(64) | |
| description | TEXT | |
| cover_url | VARCHAR(512) | |
| capacity | INT | 容纳人数 |
| tags | VARCHAR(256) | 逗号或 JSON |
| area_sqm | DECIMAL(8,2) | 可选 |
| status | VARCHAR(16) | DRAFT/ON_SHELF/OFF_SHELF |
| sort_no | INT | |
| create_time / update_time / deleted | | |

索引：`idx_tenant_status (tenant_id, status)`。

### rb_room_image

| 字段 | 说明 |
|------|------|
| id, tenant_id, room_id, url, sort_no, create_time |

### rb_room_price_rule · 价格规则

| 字段 | 说明 |
|------|------|
| id, tenant_id, room_id, rule_type(HOURLY/SLOT/PACKAGE), day_type(ALL/WEEKDAY/WEEKEND), start_time, end_time, duration_minutes, price_fen, deposit_fen, member_price_fen, priority, status |

同一房间可多条规则，算价按优先级匹配。

### rb_room_slot · 可预约时段库存（若采用 Slot 模式）

| 字段 | 说明 |
|------|------|
| id, tenant_id, room_id, slot_date, start_time, end_time, status(OPEN/LOCKED/SOLD/CLOSED), order_id(可空), version |

UK：`(room_id, slot_date, start_time, end_time)`。  
乐观锁：`version`。

> **连续时长模式**可不落 slot 表，改用 `rb_room_busy` 记录占用区间，下单时做区间冲突检测。

### rb_room_busy · 占用区间（连续时长模式推荐）

| 字段 | 说明 |
|------|------|
| id, tenant_id, room_id, start_at, end_at, order_id, status(HOLD/CONFIRMED/RELEASED) |

索引：`(room_id, start_at, end_at)`。

---

## 4. 订单与支付

### rb_order

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | |
| order_no | VARCHAR(32) UK | 业务单号 |
| tenant_id | BIGINT | |
| user_id | BIGINT | |
| room_id | BIGINT | |
| start_at / end_at | DATETIME | 预约时段 |
| amount_fen | INT | 应付 |
| discount_fen | INT | 优惠 |
| point_deduct_fen | INT | 积分抵扣金额 |
| pay_amount_fen | INT | 实付 |
| deposit_fen | INT | 押金 |
| status | VARCHAR(16) | 见状态机 |
| pay_status | VARCHAR(16) | UNPAID/PAID/REFUNDING/REFUNDED |
| power_status | VARCHAR(16) | UNKNOWN/ON/OFF |
| contact_mobile | VARCHAR(20) | |
| remark | VARCHAR(256) | |
| paid_at / cancel_at / start_use_at / end_use_at | DATETIME | |
| pay_expire_at | DATETIME | 支付截止时间，供超时关单 Job 扫描 |
| cancel_reason | VARCHAR(128) | |
| create_time / update_time / deleted | | |

索引：`idx_tenant_user (tenant_id, user_id, create_time)`；`idx_room_time (room_id, start_at)`；`idx_status`；`idx_status_expire (status, pay_expire_at)`。

### rb_order_item（可选，多房间扩展）

首期一单一房，可省略；预留表结构：`order_id, room_id, start_at, end_at, price_fen`。

### 订单状态机

```
CREATED（待支付）
  ├─→ PAID（已支付待使用）
  │     ├─→ IN_USE（使用中，已通电）
  │     │     └─→ COMPLETED（已结束，已断电）
  │     └─→ CANCELLED（支付后取消 → 退款中/已退款）
  ├─→ CANCELLED（超时未付 / 用户取消）
  └─→ CLOSED（系统关单）
```

### rb_payment

| 字段 | 说明 |
|------|------|
| id, tenant_id, order_id, order_no, pay_no UK, channel(WECHAT), transaction_id, amount_fen, status(INIT/SUCCESS/FAIL/CLOSED), prepay_id, notify_raw, paid_at, create_time |

### rb_refund

| 字段 | 说明 |
|------|------|
| id, tenant_id, order_id, payment_id, refund_no UK, amount_fen, reason, status(INIT/SUCCESS/FAIL), wx_refund_id, notify_raw, create_time |

---

## 5. 会员与积分

### rb_member · 企业下会员档案（新建）

| 字段 | 说明 |
|------|------|
| id, tenant_id, user_id, level_code, status, joined_at, expire_at |

- `user_id`：C 端 MEMBER 用户编号（来自 `system_social_user_bind.user_id`，非 `system_users`）
- UK：`(tenant_id, user_id)`

### rb_member_level

| 字段 | 说明 |
|------|------|
| id, tenant_id, level_code, level_name, discount_bp(基点,10000=100%), min_point, privileges_json |

### rb_point_account

| 字段 | 说明 |
|------|------|
| id, tenant_id, user_id, balance, frozen, updated_at |

UK：`(tenant_id, user_id)`。

### rb_point_ledger

| 字段 | 说明 |
|------|------|
| id, tenant_id, user_id, account_id, change_amount(+/-), balance_after, biz_type(ORDER_REWARD/DEDUCT/ADJUST/EXCHANGE), biz_id, remark, create_time |

---

## 6. 短信（复用 system_sms_*，勿新建 rb_sms_*）

| 复用表 | 用途 |
|--------|------|
| `system_sms_code` | 验证码 |
| `system_sms_template` | 模板 |
| `system_sms_log` | 发送记录 |
| `system_sms_channel` | 渠道配置 |

booking 模块调用 `SmsSendService` / `SmsCodeService`；业务模板编码在 `system_sms_template.code` 中配置（如 `booking-order-paid`）。

---

## 7. 物联网

### rb_iot_device

| 字段 | 说明 |
|------|------|
| id, tenant_id, device_sn UK, device_name, gateway_type(MQTT/HTTP), online_status, last_heartbeat_at, meta_json, status, create_time |

### rb_room_device

| 字段 | 说明 |
|------|------|
| id, tenant_id, room_id, device_id, bind_type(POWER), create_time |

UK：`(room_id, device_id)`。

### rb_iot_command

| 字段 | 说明 |
|------|------|
| id, tenant_id, device_id, room_id, order_id, command(POWER_ON/POWER_OFF/QUERY), request_id UK, status(PENDING/SENT/ACK_OK/ACK_FAIL/TIMEOUT), request_payload, response_payload, retry_count, create_time, finished_at |

索引：`idx_order (order_id)`；`idx_device_status`。

---

## 8. 客服

### rb_cs_session

| 字段 | 说明 |
|------|------|
| id, tenant_id, user_id, staff_id(可空), status(OPEN/CLOSED), last_msg_at, create_time |

### rb_cs_message

| 字段 | 说明 |
|------|------|
| id, session_id, tenant_id, sender_type(USER/STAFF/SYSTEM), sender_id, msg_type(TEXT/IMAGE), content, create_time |

---

## 9. 其他

### 文件上传（复用 infra_file）

使用 `infra_file` + `infra_file_config`；不建 `rb_oss_object`。

### 操作审计（复用 system_operate_log）

关键操作写 `system_operate_log`；不建 `rb_audit_log`。

### rb_idempotent（可选，新建）

接口幂等：`id, idem_key UK, response_hash, expire_at`。

---

## 10. 关键枚举汇总

| 实体 | 枚举值 |
|------|--------|
| tenant_profile.booking_status | DRAFT, OPEN, CLOSED |
| room.status | DRAFT, ON_SHELF, OFF_SHELF |
| order.status | CREATED, PAID, IN_USE, COMPLETED, CANCELLED, CLOSED |
| order.pay_status | UNPAID, PAID, REFUNDING, REFUNDED |
| payment.status | INIT, SUCCESS, FAIL, CLOSED |
| iot_command.status | PENDING, SENT, ACK_OK, ACK_FAIL, TIMEOUT |
| cs_session.status | OPEN, CLOSED |
