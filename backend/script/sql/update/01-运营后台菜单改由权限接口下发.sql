-- 需求背景：H5 运营后台原先写在 remaining 静态路由里，所有登录用户都能看到。
--           改为由 get-permission-info 下发 system_menu（5200+），仅有权限的角色可见。
-- 影响表：system_menu
-- 是否可重复执行：是（按主键 id 更新）

UPDATE `system_menu`
SET `path` = '/booking-ops',
    `visible` = b'1',
    `update_time` = NOW()
WHERE `id` = 5200
  AND `deleted` = b'0';

-- 企业管理(旧) 仍隐藏，仅补组件名避免路由 name 冲突
UPDATE `system_menu`
SET `component_name` = 'BookingOpsTenant',
    `update_time` = NOW()
WHERE `id` = 5201
  AND `deleted` = b'0';

UPDATE `system_menu`
SET `visible` = b'1',
    `component_name` = 'BookingOpsOrder',
    `update_time` = NOW()
WHERE `id` = 5203
  AND `deleted` = b'0';

UPDATE `system_menu`
SET `visible` = b'1',
    `component_name` = 'BookingOpsShop',
    `update_time` = NOW()
WHERE `id` = 5205
  AND `deleted` = b'0';
