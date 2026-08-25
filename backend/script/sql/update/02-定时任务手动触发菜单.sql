-- 需求背景：定时任务仅 prod 自动执行；系统租户 super_admin 可在运营后台手动触发。
-- 影响表：system_menu、system_role_menu
-- 是否可重复执行：是（按主键 id upsert / 存在则跳过）

-- 定时任务管理（菜单）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`,
                           `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`,
                           `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5210, '定时任务', 'infra:scheduled-job:query', 2, 3, 5200, 'scheduled-job', 'ep:timer',
        'booking/ops/scheduledJob/index', 'BookingOpsScheduledJob', 0, b'1', b'1', b'1',
        '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE
    `name`           = VALUES(`name`),
    `permission`     = VALUES(`permission`),
    `type`           = VALUES(`type`),
    `sort`           = VALUES(`sort`),
    `parent_id`      = VALUES(`parent_id`),
    `path`           = VALUES(`path`),
    `icon`           = VALUES(`icon`),
    `component`      = VALUES(`component`),
    `component_name` = VALUES(`component_name`),
    `status`         = VALUES(`status`),
    `visible`        = VALUES(`visible`),
    `updater`        = VALUES(`updater`),
    `update_time`    = VALUES(`update_time`),
    `deleted`        = b'0';

-- 手动触发（按钮权限）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`,
                           `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`,
                           `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5211, '手动触发', 'infra:scheduled-job:trigger', 3, 1, 5210, '', '',
        '', NULL, 0, b'1', b'1', b'1',
        '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE
    `name`        = VALUES(`name`),
    `permission`  = VALUES(`permission`),
    `type`        = VALUES(`type`),
    `sort`        = VALUES(`sort`),
    `parent_id`   = VALUES(`parent_id`),
    `updater`     = VALUES(`updater`),
    `update_time` = VALUES(`update_time`),
    `deleted`     = b'0';

-- 仅系统租户 super_admin（role_id=1, tenant_id=1）
INSERT INTO `system_role_menu` (`id`, `role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`,
                                `deleted`, `tenant_id`)
VALUES (6490, 1, 5210, '1', NOW(), '1', NOW(), b'0', 1)
ON DUPLICATE KEY UPDATE
    `role_id`     = VALUES(`role_id`),
    `menu_id`     = VALUES(`menu_id`),
    `tenant_id`   = VALUES(`tenant_id`),
    `updater`     = VALUES(`updater`),
    `update_time` = VALUES(`update_time`),
    `deleted`     = b'0';

INSERT INTO `system_role_menu` (`id`, `role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`,
                                `deleted`, `tenant_id`)
VALUES (6491, 1, 5211, '1', NOW(), '1', NOW(), b'0', 1)
ON DUPLICATE KEY UPDATE
    `role_id`     = VALUES(`role_id`),
    `menu_id`     = VALUES(`menu_id`),
    `tenant_id`   = VALUES(`tenant_id`),
    `updater`     = VALUES(`updater`),
    `update_time` = VALUES(`update_time`),
    `deleted`     = b'0';
