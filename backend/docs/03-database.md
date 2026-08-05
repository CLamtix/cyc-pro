# 03 · 数据库设计

> 约定：主键均为 `BIGINT` 雪花/号段；金额单位 **分**；时间 `DATETIME(3)`；逻辑删除 `deleted`（0/1）；多租户表含 `tenant_id`。  
> 表名前缀：`rb_`（room booking）。

## ER 关系（核心）

```
rb_tenant 1──* rb_room 1──* rb_room_image
    │              │
    │              *── rb_room_device ──* rb_iot_device
    │
    ├──* rb_member ──* rb_point_account ──* rb_point_ledger
    ├──* rb_order ──1 rb_payment
    │       └──* rb_order_item / 时段明细
    └──* rb_cs_session ──* rb_cs_message
```

---

## 1. 租户与组织

### rb_tenant · 企业

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | |
| tenant_code | VARCHAR(32) UK | 开业后对外 code，小程序入口 |
| name | VARCHAR(64) | 企业名称 |
| short_name | VARCHAR(32) | 展示简称 |
| logo_url | VARCHAR(512) | |
| contact_name | VARCHAR(32) | |
| contact_mobile | VARCHAR(20) | |
| category | VARCHAR(32) | 业态：STUDY/CHESS/BILLIARD/MEETING... |
| status | VARCHAR(16) | DRAFT/PENDING/APPROVED/OPEN/CLOSED/REJECTED |
| opened_at | DATETIME | 开业时间 |
| address | VARCHAR(256) | |
| latitude / longitude | DECIMAL(10,7) | |
| wx_mch_id | VARCHAR(32) | 微信支付商户号（或平台代收） |
| config_json | JSON | 主页主题、公告、营业时间等 |
| created_at / updated_at / deleted | | |

索引：`uk_tenant_code`；`idx_status`。

### rb_tenant_apply · 入驻申请

| 字段 | 说明 |
|------|------|
| id, applicant_user_id, company_name, license_no, license_image, contact_*, status(PENDING/APPROVED/REJECTED), audit_remark, tenant_id(通过后回填), created_at |

### rb_staff · 企业员工

| 字段 | 说明 |
|------|------|
| id, tenant_id, user_id, role(OWNER/ADMIN/STAFF), status, created_at |

UK：`(tenant_id, user_id)`。

---

## 2. 用户与鉴权

### rb_user · 平台用户（C 端/员工共用账号主体）

| 字段 | 说明 |
|------|------|
| id, openid, unionid, mobile, nickname, avatar, status, last_login_at, created_at |

UK：`openid`；`mobile`（可空唯一）。

### rb_admin_user · 平台运营账号

| 字段 | 说明 |
|------|------|
| id, username, password_hash, name, status, created_at |

### rb_role / rb_permission / rb_role_permission / rb_staff_role

标准 RBAC，略（按需展开）。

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
| created_at / updated_at / deleted | | |

索引：`idx_tenant_status (tenant_id, status)`。

### rb_room_image

| 字段 | 说明 |
|------|------|
| id, tenant_id, room_id, url, sort_no, created_at |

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
| created_at / updated_at / deleted | | |

索引：`idx_tenant_user (tenant_id, user_id, created_at)`；`idx_room_time (room_id, start_at)`；`idx_status`；`idx_status_expire (status, pay_expire_at)`。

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
| id, tenant_id, order_id, order_no, pay_no UK, channel(WECHAT), transaction_id, amount_fen, status(INIT/SUCCESS/FAIL/CLOSED), prepay_id, notify_raw, paid_at, created_at |

### rb_refund

| 字段 | 说明 |
|------|------|
| id, tenant_id, order_id, payment_id, refund_no UK, amount_fen, reason, status(INIT/SUCCESS/FAIL), wx_refund_id, notify_raw, created_at |

---

## 5. 会员与积分

### rb_member

| 字段 | 说明 |
|------|------|
| id, tenant_id, user_id, level_code, status, joined_at, expire_at |

UK：`(tenant_id, user_id)`。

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
| id, tenant_id, user_id, account_id, change_amount(+/-), balance_after, biz_type(ORDER_REWARD/DEDUCT/ADJUST/EXCHANGE), biz_id, remark, created_at |

---

## 6. 短信

### rb_sms_template

| 字段 | 说明 |
|------|------|
| id, code UK, channel_template_id, content_demo, status |

### rb_sms_record

| 字段 | 说明 |
|------|------|
| id, tenant_id, mobile, template_code, params_json, status(PENDING/SUCCESS/FAIL), provider_msg_id, error_msg, created_at |

### rb_sms_code（验证码）

| 字段 | 说明 |
|------|------|
| id, mobile, scene, code_hash, expire_at, used, created_at |

---

## 7. 物联网

### rb_iot_device

| 字段 | 说明 |
|------|------|
| id, tenant_id, device_sn UK, device_name, gateway_type(MQTT/HTTP), online_status, last_heartbeat_at, meta_json, status, created_at |

### rb_room_device

| 字段 | 说明 |
|------|------|
| id, tenant_id, room_id, device_id, bind_type(POWER), created_at |

UK：`(room_id, device_id)`。

### rb_iot_command

| 字段 | 说明 |
|------|------|
| id, tenant_id, device_id, room_id, order_id, command(POWER_ON/POWER_OFF/QUERY), request_id UK, status(PENDING/SENT/ACK_OK/ACK_FAIL/TIMEOUT), request_payload, response_payload, retry_count, created_at, finished_at |

索引：`idx_order (order_id)`；`idx_device_status`。

---

## 8. 客服

### rb_cs_session

| 字段 | 说明 |
|------|------|
| id, tenant_id, user_id, staff_id(可空), status(OPEN/CLOSED), last_msg_at, created_at |

### rb_cs_message

| 字段 | 说明 |
|------|------|
| id, session_id, tenant_id, sender_type(USER/STAFF/SYSTEM), sender_id, msg_type(TEXT/IMAGE), content, created_at |

---

## 9. 其他

### rb_oss_object（可选）

上传记录：`id, tenant_id, url, biz_type, biz_id, created_by`。

### rb_audit_log

关键操作：`id, tenant_id, operator_id, action, target_type, target_id, detail_json, ip, created_at`。

### rb_idempotent

接口幂等：`id, idem_key UK, response_hash, expire_at`。

---

## 10. 关键枚举汇总

| 实体 | 枚举值 |
|------|--------|
| tenant.status | DRAFT, PENDING, APPROVED, OPEN, CLOSED, REJECTED |
| room.status | DRAFT, ON_SHELF, OFF_SHELF |
| order.status | CREATED, PAID, IN_USE, COMPLETED, CANCELLED, CLOSED |
| order.pay_status | UNPAID, PAID, REFUNDING, REFUNDED |
| payment.status | INIT, SUCCESS, FAIL, CLOSED |
| iot_command.status | PENDING, SENT, ACK_OK, ACK_FAIL, TIMEOUT |
| cs_session.status | OPEN, CLOSED |
