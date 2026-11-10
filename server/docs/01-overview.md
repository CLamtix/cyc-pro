# 01 · 系统概述与架构

## 1. 产品定位

面向多家企业（棋牌室、自习室、台球厅、会议室等）的 **房间时段预约 SaaS**：

- 平台在管理后台创建租户、配置房间（价格/描述/图片），点击「开业」后生成小程序企业主页。
- C 端用户通过微信小程序浏览企业主页、选房选时段、下单支付；到店后系统可自动控制房间电闸通断电。
- 配套会员、积分、短信、客服能力。

## 2. 角色与权限

| 角色 | 端 | 能力 |
|------|----|------|
| 平台超管 | 运营后台 | 租户管理（system 模块）、套餐、全局配置、强制歇业 |
| 企业管理员 | 企业管理端 | 房间 CRUD、价格、开业/歇业、订单、会员、设备、员工 |
| 企业员工 | 企业管理端 / 小程序商家端 | 核销、客服、查看当日订单 |
| C 端用户 | 微信小程序 | 浏览、预约、支付、会员、积分、开闸申请、客服 |

## 3. 核心业务概念

```
平台 Platform
 └── 租户 Tenant（1 → N 商户 Merchant → 1 → N 店铺 Shop）
      ├── 店铺主页（小程序 pages/shop/home?code={shopCode}）
      ├── 商户选店（pages/merchant/shops?code={merchantCode}）
      ├── 房间 Room（挂靠 shop）
      ├── 订单 Order → 支付 Payment（wx_mch_id 挂靠 merchant）
      ├── 会员 Member / 积分 Point（挂靠 merchant）
      └── 客服会话 CsSession
```

**开业（Open）**：店铺 `booking_status=OPEN`，生成 `shop_code`；小程序通过店码进店，或通过商户码选店。旧 `pages/tenant/home?code=` 仍兼容映射到店铺主页。

租户停用时，下属店铺对外不可用（错误码 20009）。

## 4. 总体架构

```
┌─────────────┐  ┌──────────────┐  ┌────────────────┐
│ 微信小程序   │  │ 企业管理后台  │  │ 平台运营后台    │
└──────┬──────┘  └──────┬───────┘  └────────┬───────┘
       │ HTTPS/JSON     │                   │
       └────────────────┼───────────────────┘
                        ▼
              ┌─────────────────┐
              │  yudao-server   │  鉴权、租户解析、限流（单体）
              │ Spring Boot App │
              └────────┬────────┘
       ┌───────────────┼───────────────────────────────┐
       ▼               ▼               ▼               ▼
  Tenant/Room     Order/Pay      Member/Point     IoT/SMS/CS
  Catalog         Fulfillment    CRM              Integration
       │               │               │               │
       └───────────────┴───────────────┴───────────────┘
                        ▼
         MySQL · Redis · OSS · 微信支付 · 电闸网关 · 短信商
```

### 4.1 推荐工程形态（Spring Boot 3）

首期采用 **模块化单体（Modular Monolith）**，包结构按领域拆分，便于后期拆服务：

```
yudao-module-booking/
└── cn.iocoder.yudao.module.booking
    ├── controller/admin/   # 管理端 API（merchant / ops）
    ├── controller/app/     # 小程序 C 端 API
    ├── service/            # tenant / room / order / payment / member / point / sms / iot / cs
    ├── dal/dataobject/     # rb_* DO 实体
    ├── dal/mysql/          # Mapper
    ├── job/                # @Scheduled 定时任务（超时关单、自动开闸等）
    └── convert/            # MapStruct 转换
```

## 5. 多租户模型

- **隔离级别**：共享库共享表 + `tenant_id` 行级隔离。
- **解析来源**（优先级）：
  1. Header `X-Tenant-Id` / `X-Tenant-Code`（管理端登录后绑定）
  2. 路径/查询参数 `tenantCode`（小程序企业主页）
  3. 订单/房间等业务主键反查
- **平台级数据**：`tenant_id = 0` 或独立表（平台配置、套餐）。
- MyBatis 拦截器自动追加 `tenant_id` 条件；写操作强制校验。

## 6. 部署拓扑（建议）

| 组件 | 说明 |
|------|------|
| `yudao-server` | Spring Boot 单体应用，**单实例**部署 |
| MySQL | 业务库 |
| Redis | Session/Token、库存锁、验证码、限流 |
| OSS | 图片 CDN |
| IoT 网关 | 电闸设备 HTTP/MQTT 回调，由 booking 模块内 `@Async` 下发指令 |

> **不引入 MQ**（RabbitMQ/RocketMQ/Kafka）。异步任务用 `@Async` + `@Scheduled` + Spring Event；延迟关单用 `pay_expire_at` + 定时 Job 扫描。

## 7. 非功能要求

| 项 | 目标 |
|----|------|
| 库存一致性 | Redis 锁（单体防并发请求）+ DB 唯一约束，防超卖 |
| 支付幂等 | `out_trade_no` 唯一，回调可重入 |
| 电闸安全 | 指令鉴权、签名、操作审计、仅订单有效时段可通电 |
| 可用性 | 核心预约链路 P99 < 500ms（不含支付渠道） |
| 安全 | HTTPS、JWT、敏感字段脱敏、接口限流 |
