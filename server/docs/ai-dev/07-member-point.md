# 07 · 会员与积分

## 目标

- 企业下会员档案（微信登录静默开通）
- 积分账户、流水记账
- 下单算价：会员折扣、积分抵扣预览与确认
- 支付成功 `OrderPaidEvent` → 积分赠送

## 前置条件

[05-order-payment.md](05-order-payment.md)

## 参考实现

- 芋道 member 模块（如有）或自研简单账户模型
- 事件监听：Spring `@EventListener` + `@Async`

## 数据与接口

- 表：[03-database.md](../03-database.md) §5
- 接口：[06-api-catalog.md](../06-api-catalog.md) §6
- 链路：[04-call-chains.md](../04-call-chains.md) §6

## 实现清单

```
service/member/           MemberService
service/point/            PointService, PointLedgerService
controller/app/member/    AppMemberController
controller/app/point/     AppPointController
controller/admin/merchant/ MerchantPointController  # adjust
dal/dataobject/member/    MemberDO, MemberLevelDO, PointAccountDO, PointLedgerDO
listener/OrderPaidPointListener.java
```

集成点：

- `OrderService.create` 调用 `PointService.previewDeduct`
- 支付成功 listener 调用 `PointService.rewardByOrder`（biz_id 幂等）

## 约束提醒

- 流水 `(biz_type, biz_id)` 唯一，禁止直接改余额
- `POST /merchant/points/adjust` JSON Body
- 注释规范

## 验收标准

- [ ] 带 tenantCode 登录后存在 rb_member
- [ ] 下单展示积分抵扣，支付后赠送积分
- [ ] 关单回滚预扣积分
- [ ] 商家调账写流水

## 本批次不做

- 会员等级复杂策略 UI
- 小程序会员页（12 批）
- admin 会员列表（09 批）
