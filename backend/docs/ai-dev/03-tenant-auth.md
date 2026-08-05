# 03 · 租户与认证

## 目标

- 企业入驻申请、平台审核、开业/歇业
- C 端企业主页聚合 `GET /tenant/home`
- 微信小程序登录 `POST /auth/wx-login`
- 对应 DO / Mapper / Service / Controller（app + admin）

## 前置条件

[02-database.md](02-database.md)

## 参考实现

- 用户模块：[UserController.java](../../yudao-module-system/src/main/java/cn/iocoder/yudao/module/system/controller/admin/user/UserController.java)
- 租户（芋道 SaaS）：`yudao-module-system` 下 tenant 相关（如已有则 booking 业务租户用 `rb_tenant` 独立）
- 微信登录：搜索 `SocialUser` / 小程序登录现有实现

## 数据与接口

- 表：[03-database.md](../03-database.md) §1、§2
- 接口：[06-api-catalog.md](../06-api-catalog.md) §1 认证、§2 租户
- 链路：[04-call-chains.md](../04-call-chains.md) §1、§2

## 实现清单

```
cn.iocoder.yudao.module.booking/
  dal/dataobject/tenant/     TenantDO, TenantApplyDO, StaffDO
  dal/dataobject/user/       BookingUserDO（如独立）
  dal/mysql/tenant/          TenantMapper, TenantApplyMapper
  service/tenant/            TenantService, TenantServiceImpl
  controller/app/tenant/     AppTenantController          # GET /home
  controller/app/auth/       AppAuthController            # POST /wx-login
  controller/admin/tenant/   AdminTenantApplyController   # ops 审核
  controller/admin/merchant/ MerchantTenantController     # apply/open/close/update-profile
  controller/.../vo/         各 ReqVO / RespVO
  convert/tenant/            TenantConvert
```

## 约束提醒

- 仅 GET/POST；更新用 `POST .../update-profile`，开业 `POST .../open`
- 未开业返回错误码 `20002`
- 类/方法 Javadoc + 方法内序号注释

## 验收标准

- [ ] `GET /app-api/booking/tenant/home?code=xxx` 返回 HomeVO（或统一前缀按项目配置）
- [ ] `POST .../merchant/tenant/open` 校验房间与支付配置，返回 `tenantCode`
- [ ] `POST .../auth/wx-login` Body JSON，返回 token
- [ ] ops 审核通过创建 `rb_tenant`

## 本批次不做

- 房间、订单
- admin/booking 前端页面（09/10/11 批）
- 短信通知（08 批）
