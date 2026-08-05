# 08 · 管理端设计

管理端分两套前端（可同仓多入口）：**企业管理后台**、**平台运营后台**。技术建议：Vue 3 + Vite + Element Plus + Axios，请求约定同 [05](05-api-convention.md)。

---

## 1. 企业管理后台（Merchant）

### 1.1 菜单结构

| 菜单 | 功能 |
|------|------|
| 工作台 | 今日订单、营收、在线设备、待回复客服 |
| 企业信息 | 资料、主页配置、开业/歇业、门店码 |
| 房间管理 | 列表、新建/编辑、图片、价格、上下架 |
| 订单管理 | 筛选、详情、代客开/关闸、退款发起 |
| 设备管理 | 电闸登记、绑定房间、指令日志、在线状态 |
| 会员积分 | 会员列表、积分调账、等级配置 |
| 客服 | 会话列表、回复 |
| 员工权限 | 员工邀请、角色 |
| 短信记录 | 发送查询（只读） |

### 1.2 开业流程 UI

```
平台在「租户管理」创建租户并分配管理员账号后：
  企业管理员登录 → 完善企业信息 → 配置收款 → 至少创建 1 个上架房间
       → 点击「开业」
       → 展示 tenantCode + 小程序码（path=pages/tenant/home?code=）
       → 可下载海报
```

开业失败展示 `20004` 及 `data` 缺项列表。

### 1.3 房间编辑表单

- 基础：名称、描述、容纳、标签、封面、相册（OSS 直传）
- 价格：规则列表（小时价/会员价/押金/适用日）
- 设备：选择未绑定电闸绑定
- 状态：草稿 / 上架 / 下架

保存调用 `POST /merchant/rooms/update` 等接口（JSON Body）；图片先上传再提交 URL。

### 1.4 订单运维

- 列表字段：单号、房间、用户脱敏手机、时段、金额、状态、电源状态
- 详情可操作：`power-on` / `power-off`（写审计日志）
- 退款：按规则可操作时调取消/退款接口

### 1.5 鉴权

登录后 Token 含 `tenantId`；Axios 拦截器加：

```
Authorization: Bearer ...
X-Tenant-Id: {tenantId}
X-Client: merchant
```

越权由后端 `40301` 拦截。

---

## 2. 平台运营后台（Ops）

### 2.1 菜单结构

| 菜单 | 功能 |
|------|------|
| 租户管理 | **复用** system 模块租户 CRUD、套餐、账号（不单独做入驻审核） |
| 企业管理 | 查看 booking_status、强制歇业、查看 tenant_code |
| 全局配置 | 短信模板、积分默认规则、IoT 厂商参数 |
| 订单巡检 | 跨租户只读（脱敏） |
| 管理员 | 运营账号 |

### 2.2 运营侧说明

租户创建与管理员账号：**直接使用芋道 system 租户管理**，booking 不重复开发。运营可在 booking 扩展页对租户执行「强制歇业」（`POST /ops/tenant/force-close`）。

---

## 3. 管理端请求封装

与小程序一致：**仅 GET / POST**；POST 写操作使用 JSON Body（`Content-Type: application/json`）。处理 `code !== 0`；`401` 跳登录；导出/大分页 `pageSize` 上限 100。

写操作统一弹确认；开闸/关闸等高危操作二次确认并填写原因（传给后端 `reason`，入审计表）。

---

## 4. 首期里程碑建议

| 阶段 | 范围 |
|------|------|
| M1 | 租户扩展字段、房间 CRUD、企业主页、下单支付、订单列表 |
| M2 | 开闸/关闸、设备绑定、超时关单、短信通知 |
| M3 | 会员积分、客服、退款策略、运营巡检 |
| M4 | 订阅消息、数据报表、分账/多商户号 |

---

## 5. 后端工程启动建议（Spring Boot 3）

基于芋道 `yudao-module-booking` 模块（本仓库当前仅文档）：

```
backend/
  yudao-module-booking/
    pom.xml
    src/main/java/cn/iocoder/yudao/module/booking/
      controller/admin/   # merchant / ops
      controller/app/     # 小程序 C 端
      service/
      dal/
      job/                # @Scheduled 定时任务
    src/main/resources/
      sql/                # 建表脚本
  yudao-server/pom.xml    # 引入 yudao-module-booking
```

关键依赖：`spring-boot-starter-web`、`validation`、`data-redis`、`mybatis-plus`、微信支付与微信小程序官方 SDK；启用 `@EnableScheduling`、`@EnableAsync`。

**不引入** `amqp` / RocketMQ / RabbitMQ。

多租户：复用芋道 `TenantContext` + MyBatis 租户插件；`@Async` / Job 线程需传递租户上下文。
