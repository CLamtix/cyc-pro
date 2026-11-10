# 03 · 租户与认证

## 目标

- 企业资料维护、开业/歇业（读写 **`system_tenant` 扩展字段**）
- C 端企业主页 `GET /tenant/home`
- 微信小程序登录（复用 `SocialUserService`）
- **无入驻申请/审核**；租户由平台在芋道「租户管理」创建

## 前置条件

[02-database.md](02-database.md)（含 `system_tenant` ALTER）

## 参考实现

- 租户 Service：[TenantService.java](../../yudao-module-system/src/main/java/cn/iocoder/yudao/module/system/service/tenant/TenantService.java)
- 租户 DO（需扩展字段）：[TenantDO.java](../../yudao-module-system/src/main/java/cn/iocoder/yudao/module/system/dal/dataobject/tenant/TenantDO.java)
- 管理用户：[AdminUserDO.java](../../yudao-module-system/src/main/java/cn/iocoder/yudao/module/system/dal/dataobject/user/AdminUserDO.java)
- 微信登录：[SocialUserServiceImpl.java](../../yudao-module-system/src/main/java/cn/iocoder/yudao/module/system/service/social/SocialUserServiceImpl.java)
- 平台建租户：system 模块已有租户 CRUD（运营后台），booking **不重复实现**

## 数据与接口

- 表：[03-database.md](../03-database.md) §1
- 接口：[06-api-catalog.md](../06-api-catalog.md) §2 租户、§1 认证
- 链路：[04-call-chains.md](../04-call-chains.md) §1、§2

## 实现清单

```
cn.iocoder.yudao.module.booking/
  service/tenant/              BookingTenantService    # open/close/getHome/updateProfile
  controller/app/tenant/       AppTenantController
  controller/app/auth/         AppAuthController
  controller/admin/merchant/   MerchantTenantController   # update-profile / open / close / get
  controller/.../vo/

yudao-module-system（或 booking 内 TenantDO 扩展）：
  TenantDO                     # 增加 tenant_code、booking_status、config_json 等字段
```

**不实现**：`TenantApplyDO`、`rb_tenant_apply`、merchant/ops 入驻审核接口。

## 约束提醒

- 开业：`POST .../merchant/tenant/open` → 更新 `system_tenant.booking_status=OPEN`、生成 `tenant_code`
- 未开业：`booking_status != OPEN` → 错误码 20002
- 仅 GET/POST + JSON Body

## 验收标准

- [ ] 平台已有租户 + 企业管理员账号可登录 merchant 端
- [ ] `GET .../tenant/home?code=xxx` 读 `system_tenant` 扩展字段 + 房间摘要
- [ ] `POST .../open` 生成 tenant_code
- [ ] 无 apply/approve 相关 API 与表

## 本批次不做

- 房间、订单
- 复刻芋道租户 CRUD（直接用 system 模块）
- admin/booking 前端（09/11 批）
