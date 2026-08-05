# 04 · 房间与库存

## 目标

- 房间 CRUD（merchant 端）
- C 端房间列表、详情、availability 查询
- 价格规则、图片、上下架
- `rb_room_busy` 占用区间与 Redis 库存锁基础

## 前置条件

[03-tenant-auth.md](03-tenant-auth.md)

## 参考实现

- CRUD 风格：[UserController.java](../../yudao-module-system/src/main/java/cn/iocoder/yudao/module/system/controller/admin/user/UserController.java)
- Redis 锁：芋道 `Lock4j` 或 `StringRedisTemplate`

## 数据与接口

- 表：[03-database.md](../03-database.md) §3
- 接口：[06-api-catalog.md](../06-api-catalog.md) §3 房间
- 链路：[04-call-chains.md](../04-call-chains.md) §9

## 实现清单

```
service/room/           RoomService, RoomPriceService, RoomAvailabilityService
controller/app/room/    AppRoomController
controller/admin/merchant/ MerchantRoomController
dal/dataobject/room/    RoomDO, RoomImageDO, RoomPriceRuleDO, RoomBusyDO
dal/mysql/room/         对应 Mapper
job/                    （本批无 Job）
```

接口路径（POST 均为 JSON Body）：

- `GET /rooms?tenantCode=`、`GET /rooms/get?id=`
- `GET /rooms/availability?roomId=&date=`
- `POST /merchant/rooms/create|update|delete|update-status|update-price-rules|update-images`

## 约束提醒

- 禁止 PUT/DELETE
- Redis 锁 key：`booking:room:lock:{roomId}`，单体场景防并发即可
- 连续时长模式用 `rb_room_busy` 冲突检测

## 验收标准

- [ ] merchant 创建房间并上架
- [ ] C 端 availability 返回 slots 含 OPEN/SOLD
- [ ] 更新/删除/上下架均 POST + JSON Body

## 本批次不做

- 下单、支付
- IoT 设备绑定（06 批）
- admin 前端房间页面（09 批）
