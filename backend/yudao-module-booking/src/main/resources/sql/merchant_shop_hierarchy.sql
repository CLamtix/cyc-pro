/*
  P1: 租户 → 多商户 → 多店铺(shop) 层级迁移（已有库执行）

  前置：已执行 booking.sql（或 tenant_merchant_split.sql），存在 rb_merchant。
  本脚本：
  1) system_tenant 增加 tenant_code 并回填
  2) rb_merchant 去掉 uk_tenant_id，增加 merchant_code/status
  3) 新建 rb_shop，每商户一条默认店（shop_code=原 tenant_code）
  4) 业务表增加 merchant_id/shop_id 并回填

  行为兼容：不改 Java 开业/首页逻辑；旧 tenant_code 仍在 rb_merchant，C 端旧入口仍可用。
  新库若直接用更新后的 booking.sql，无需再跑本脚本（或跑了也因 IF 判断可跳过）。
*/

SET NAMES utf8mb4;
SET @db := DATABASE();

-- ============================================================
-- 0. 辅助：按列是否存在执行 DDL
-- ============================================================
-- （下方各段用 information_schema + PREPARE）

-- ============================================================
-- 1. system_tenant.tenant_code
-- ============================================================
SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'system_tenant' AND COLUMN_NAME = 'tenant_code') > 0,
    'SELECT 1',
    'ALTER TABLE `system_tenant` ADD COLUMN `tenant_code` varchar(32) NULL DEFAULT NULL COMMENT ''租户对内编码'' AFTER `name`'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'system_tenant' AND INDEX_NAME = 'uk_tenant_code') > 0,
    'SELECT 1',
    'ALTER TABLE `system_tenant` ADD UNIQUE KEY `uk_tenant_code` (`tenant_code`)'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 回填：优先商户上原 tenant_code；否则 t+租户id
UPDATE `system_tenant` t
INNER JOIN `rb_merchant` m ON m.`tenant_id` = t.`id` AND m.`deleted` = b'0'
SET t.`tenant_code` = m.`tenant_code`
WHERE t.`tenant_code` IS NULL
  AND m.`tenant_code` IS NOT NULL
  AND t.`deleted` = b'0';

UPDATE `system_tenant` t
SET t.`tenant_code` = CONCAT('t', LPAD(t.`id`, 7, '0'))
WHERE t.`tenant_code` IS NULL
  AND t.`deleted` = b'0'
  AND t.`tenant_type` = 2;

-- ============================================================
-- 2. rb_merchant: merchant_code / status / 去 uk_tenant_id
-- ============================================================
SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_merchant' AND COLUMN_NAME = 'merchant_code') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_merchant` ADD COLUMN `merchant_code` varchar(32) NULL DEFAULT NULL COMMENT ''商户入口 code'' AFTER `tenant_id`'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_merchant' AND COLUMN_NAME = 'status') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_merchant` ADD COLUMN `status` varchar(16) NOT NULL DEFAULT ''DRAFT'' COMMENT ''DRAFT/OPEN/CLOSED/CANCELLED'' AFTER `category`'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `rb_merchant`
SET `status` = IFNULL(`booking_status`, 'DRAFT')
WHERE (`status` IS NULL OR `status` = 'DRAFT')
  AND `booking_status` IS NOT NULL
  AND `booking_status` <> 'DRAFT';

UPDATE `rb_merchant`
SET `merchant_code` = CONCAT('m', LPAD(`id`, 7, '0'))
WHERE `merchant_code` IS NULL AND `deleted` = b'0';

SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_merchant' AND INDEX_NAME = 'uk_merchant_code') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_merchant` ADD UNIQUE KEY `uk_merchant_code` (`merchant_code`)'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_merchant' AND INDEX_NAME = 'uk_tenant_id') > 0,
    'ALTER TABLE `rb_merchant` DROP INDEX `uk_tenant_id`',
    'SELECT 1'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_merchant' AND INDEX_NAME = 'idx_tenant_id') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_merchant` ADD KEY `idx_tenant_id` (`tenant_id`)'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_merchant' AND INDEX_NAME = 'idx_status') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_merchant` ADD KEY `idx_status` (`status`)'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ============================================================
-- 3. rb_shop + 默认店
-- ============================================================
CREATE TABLE IF NOT EXISTS `rb_shop` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `merchant_id` bigint NOT NULL COMMENT '商户编号',
  `shop_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '店铺入口 code',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '店铺名称',
  `logo_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Logo',
  `address` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '地址',
  `latitude` decimal(10,7) NULL DEFAULT NULL COMMENT '纬度',
  `longitude` decimal(10,7) NULL DEFAULT NULL COMMENT '经度',
  `config_json` json NULL COMMENT '主页配置',
  `booking_status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/OPEN/CLOSED/CANCELLED',
  `opened_at` datetime NULL DEFAULT NULL COMMENT '开业时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_shop_code` (`shop_code`) USING BTREE,
  KEY `idx_tenant_id` (`tenant_id`) USING BTREE,
  KEY `idx_merchant_id` (`merchant_id`) USING BTREE,
  KEY `idx_booking_status` (`booking_status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '店铺';

-- 每商户一条默认店；shop_code 优先原 tenant_code，保证旧扫码进店
INSERT INTO `rb_shop` (
  `tenant_id`, `merchant_id`, `shop_code`, `name`, `logo_url`, `address`, `latitude`, `longitude`,
  `config_json`, `booking_status`, `opened_at`, `creator`, `create_time`, `updater`, `update_time`, `deleted`
)
SELECT
  m.`tenant_id`,
  m.`id`,
  IFNULL(NULLIF(m.`tenant_code`, ''), CONCAT('s', LPAD(m.`id`, 7, '0'))),
  IFNULL(m.`short_name`, '默认店'),
  m.`logo_url`,
  m.`address`,
  m.`latitude`,
  m.`longitude`,
  m.`config_json`,
  IFNULL(m.`booking_status`, 'DRAFT'),
  m.`opened_at`,
  m.`creator`,
  m.`create_time`,
  m.`updater`,
  m.`update_time`,
  m.`deleted`
FROM `rb_merchant` m
WHERE m.`deleted` = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM `rb_shop` s WHERE s.`merchant_id` = m.`id` AND s.`deleted` = b'0'
  );

-- ============================================================
-- 4. 业务表挂靠列 + 回填
-- ============================================================

-- ---- rb_room ----
SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_room' AND COLUMN_NAME = 'merchant_id') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_room` ADD COLUMN `merchant_id` bigint NULL DEFAULT NULL COMMENT ''商户编号'' AFTER `tenant_id`, ADD COLUMN `shop_id` bigint NULL DEFAULT NULL COMMENT ''店铺编号'' AFTER `merchant_id`'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `rb_room` r
INNER JOIN `rb_shop` s ON s.`tenant_id` = r.`tenant_id` AND s.`deleted` = b'0'
SET r.`merchant_id` = s.`merchant_id`, r.`shop_id` = s.`id`
WHERE r.`shop_id` IS NULL AND r.`deleted` = b'0';

SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_room' AND INDEX_NAME = 'idx_shop_status') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_room` ADD KEY `idx_shop_status` (`shop_id`, `status`)'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---- rb_order ----
SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_order' AND COLUMN_NAME = 'merchant_id') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_order` ADD COLUMN `merchant_id` bigint NULL DEFAULT NULL COMMENT ''商户编号'' AFTER `tenant_id`, ADD COLUMN `shop_id` bigint NULL DEFAULT NULL COMMENT ''店铺编号'' AFTER `merchant_id`'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `rb_order` o
INNER JOIN `rb_room` r ON r.`id` = o.`room_id` AND r.`deleted` = b'0'
SET o.`merchant_id` = r.`merchant_id`, o.`shop_id` = r.`shop_id`
WHERE o.`shop_id` IS NULL AND o.`deleted` = b'0' AND r.`shop_id` IS NOT NULL;

UPDATE `rb_order` o
INNER JOIN `rb_shop` s ON s.`tenant_id` = o.`tenant_id` AND s.`deleted` = b'0'
SET o.`merchant_id` = s.`merchant_id`, o.`shop_id` = s.`id`
WHERE o.`shop_id` IS NULL AND o.`deleted` = b'0';

SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_order' AND INDEX_NAME = 'idx_shop_user') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_order` ADD KEY `idx_shop_user` (`shop_id`, `user_id`, `create_time`)'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---- rb_payment ----
SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_payment' AND COLUMN_NAME = 'merchant_id') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_payment` ADD COLUMN `merchant_id` bigint NULL DEFAULT NULL COMMENT ''商户编号'' AFTER `tenant_id`, ADD COLUMN `shop_id` bigint NULL DEFAULT NULL COMMENT ''店铺编号'' AFTER `merchant_id`'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `rb_payment` p
INNER JOIN `rb_order` o ON o.`id` = p.`order_id` AND o.`deleted` = b'0'
SET p.`merchant_id` = o.`merchant_id`, p.`shop_id` = o.`shop_id`
WHERE p.`shop_id` IS NULL AND p.`deleted` = b'0';

-- ---- rb_refund ----
SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_refund' AND COLUMN_NAME = 'merchant_id') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_refund` ADD COLUMN `merchant_id` bigint NULL DEFAULT NULL COMMENT ''商户编号'' AFTER `tenant_id`, ADD COLUMN `shop_id` bigint NULL DEFAULT NULL COMMENT ''店铺编号'' AFTER `merchant_id`'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `rb_refund` rf
INNER JOIN `rb_order` o ON o.`id` = rf.`order_id` AND o.`deleted` = b'0'
SET rf.`merchant_id` = o.`merchant_id`, rf.`shop_id` = o.`shop_id`
WHERE rf.`shop_id` IS NULL AND rf.`deleted` = b'0';

-- ---- rb_member ----
SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_member' AND COLUMN_NAME = 'merchant_id') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_member` ADD COLUMN `merchant_id` bigint NULL DEFAULT NULL COMMENT ''商户编号'' AFTER `tenant_id`'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `rb_member` mb
INNER JOIN `rb_merchant` m ON m.`tenant_id` = mb.`tenant_id` AND m.`deleted` = b'0'
SET mb.`merchant_id` = m.`id`
WHERE mb.`merchant_id` IS NULL AND mb.`deleted` = b'0';

SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_member' AND INDEX_NAME = 'uk_merchant_user') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_member` ADD UNIQUE KEY `uk_merchant_user` (`merchant_id`, `user_id`)'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- P4 已在文件末尾 DROP uk_tenant_user；新库直接用 uk_merchant_user

-- ---- rb_member_level ----
SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_member_level' AND COLUMN_NAME = 'merchant_id') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_member_level` ADD COLUMN `merchant_id` bigint NULL DEFAULT NULL COMMENT ''商户编号'' AFTER `tenant_id`'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `rb_member_level` lv
INNER JOIN `rb_merchant` m ON m.`tenant_id` = lv.`tenant_id` AND m.`deleted` = b'0'
SET lv.`merchant_id` = m.`id`
WHERE lv.`merchant_id` IS NULL AND lv.`deleted` = b'0';

SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_member_level' AND INDEX_NAME = 'uk_merchant_level') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_member_level` ADD UNIQUE KEY `uk_merchant_level` (`merchant_id`, `level_code`)'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---- rb_point_account ----
SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_point_account' AND COLUMN_NAME = 'merchant_id') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_point_account` ADD COLUMN `merchant_id` bigint NULL DEFAULT NULL COMMENT ''商户编号'' AFTER `tenant_id`'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `rb_point_account` pa
INNER JOIN `rb_merchant` m ON m.`tenant_id` = pa.`tenant_id` AND m.`deleted` = b'0'
SET pa.`merchant_id` = m.`id`
WHERE pa.`merchant_id` IS NULL AND pa.`deleted` = b'0';

SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_point_account' AND INDEX_NAME = 'uk_merchant_user') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_point_account` ADD UNIQUE KEY `uk_merchant_user` (`merchant_id`, `user_id`)'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---- rb_point_ledger ----
SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_point_ledger' AND COLUMN_NAME = 'merchant_id') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_point_ledger` ADD COLUMN `merchant_id` bigint NULL DEFAULT NULL COMMENT ''商户编号'' AFTER `tenant_id`'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `rb_point_ledger` pl
INNER JOIN `rb_merchant` m ON m.`tenant_id` = pl.`tenant_id` AND m.`deleted` = b'0'
SET pl.`merchant_id` = m.`id`
WHERE pl.`merchant_id` IS NULL AND pl.`deleted` = b'0';

SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_point_ledger' AND INDEX_NAME = 'uk_merchant_biz') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_point_ledger` ADD UNIQUE KEY `uk_merchant_biz` (`merchant_id`, `biz_type`, `biz_id`)'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---- rb_iot_device ----
SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_iot_device' AND COLUMN_NAME = 'merchant_id') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_iot_device` ADD COLUMN `merchant_id` bigint NULL DEFAULT NULL COMMENT ''商户编号'' AFTER `tenant_id`, ADD COLUMN `shop_id` bigint NULL DEFAULT NULL COMMENT ''店铺编号'' AFTER `merchant_id`'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `rb_iot_device` d
INNER JOIN `rb_shop` s ON s.`tenant_id` = d.`tenant_id` AND s.`deleted` = b'0'
SET d.`merchant_id` = s.`merchant_id`, d.`shop_id` = s.`id`
WHERE d.`shop_id` IS NULL AND d.`deleted` = b'0';

-- ---- rb_cs_session ----
SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_cs_session' AND COLUMN_NAME = 'merchant_id') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_cs_session` ADD COLUMN `merchant_id` bigint NULL DEFAULT NULL COMMENT ''商户编号'' AFTER `tenant_id`, ADD COLUMN `shop_id` bigint NULL DEFAULT NULL COMMENT ''店铺编号'' AFTER `merchant_id`'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `rb_cs_session` cs
INNER JOIN `rb_shop` s ON s.`tenant_id` = cs.`tenant_id` AND s.`deleted` = b'0'
SET cs.`merchant_id` = s.`merchant_id`, cs.`shop_id` = s.`id`
WHERE cs.`shop_id` IS NULL AND cs.`deleted` = b'0';

-- ---- P4: 会员/积分唯一键切到 merchant（去掉租户级 UK）----
SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_member' AND INDEX_NAME = 'uk_tenant_user') > 0,
    'ALTER TABLE `rb_member` DROP INDEX `uk_tenant_user`',
    'SELECT 1'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_point_account' AND INDEX_NAME = 'uk_tenant_user') > 0,
    'ALTER TABLE `rb_point_account` DROP INDEX `uk_tenant_user`',
    'SELECT 1'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_member_level' AND INDEX_NAME = 'uk_tenant_level') > 0,
    'ALTER TABLE `rb_member_level` DROP INDEX `uk_tenant_level`',
    'SELECT 1'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ============================================================
-- P5: 子账号 Scope — system_users.merchant_id / shop_id + 角色模板
-- ============================================================
SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'system_users' AND COLUMN_NAME = 'merchant_id') > 0,
    'SELECT 1',
    'ALTER TABLE `system_users` ADD COLUMN `merchant_id` bigint NULL DEFAULT NULL COMMENT ''绑定商户编号'' AFTER `dept_id`, ADD COLUMN `shop_id` bigint NULL DEFAULT NULL COMMENT ''绑定店铺编号'' AFTER `merchant_id`'
  )
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 每个普通租户补 merchant_admin / shop_manager 系统角色（已有则跳过）
INSERT INTO `system_role` (`name`, `code`, `sort`, `data_scope`, `data_scope_dept_ids`, `status`, `type`, `remark`,
  `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT '商户管理员', 'merchant_admin', 10, 1, '', 0, 1, '系统自动生成',
  '1', NOW(), '1', NOW(), b'0', t.`id`
FROM `system_tenant` t
WHERE t.`deleted` = b'0' AND t.`tenant_type` = 2
  AND NOT EXISTS (
    SELECT 1 FROM `system_role` r
    WHERE r.`tenant_id` = t.`id` AND r.`code` = 'merchant_admin' AND r.`deleted` = b'0'
  );

INSERT INTO `system_role` (`name`, `code`, `sort`, `data_scope`, `data_scope_dept_ids`, `status`, `type`, `remark`,
  `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT '店长', 'shop_manager', 20, 1, '', 0, 1, '系统自动生成',
  '1', NOW(), '1', NOW(), b'0', t.`id`
FROM `system_tenant` t
WHERE t.`deleted` = b'0' AND t.`tenant_type` = 2
  AND NOT EXISTS (
    SELECT 1 FROM `system_role` r
    WHERE r.`tenant_id` = t.`id` AND r.`code` = 'shop_manager' AND r.`deleted` = b'0'
  );

-- 商户管理员菜单：5100 + 房间/订单/设备/积分/客服/短信 + 店铺
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.`id`, m.`id`, '1', NOW(), '1', NOW(), b'0', r.`tenant_id`
FROM `system_role` r
INNER JOIN `system_menu` m ON m.`id` IN (5100,5105,5106,5107,5108,5109,5110,5111,5112,5113,5114,5115,5116,5117,5121,5122,5123,5124,5125)
  AND m.`deleted` = b'0'
WHERE r.`code` = 'merchant_admin' AND r.`deleted` = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.`id` AND rm.`menu_id` = m.`id` AND rm.`deleted` = b'0'
  );

-- 店长菜单：5100 + 房间/订单/设备/客服 + 店铺查询/更新
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.`id`, m.`id`, '1', NOW(), '1', NOW(), b'0', r.`tenant_id`
FROM `system_role` r
INNER JOIN `system_menu` m ON m.`id` IN (5100,5105,5106,5107,5108,5109,5110,5111,5112,5114,5115,5121,5123)
  AND m.`deleted` = b'0'
WHERE r.`code` = 'shop_manager' AND r.`deleted` = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.`id` AND rm.`menu_id` = m.`id` AND rm.`deleted` = b'0'
  );

-- ============================================================
-- P6: admin 商户/店铺菜单 + 运营店铺巡检权限
-- ============================================================
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5118, '商户管理', 'booking:merchant:query', 2, 0, 5100, 'merchant', 'ep:office-building', 'booking/merchant/index', NULL, 0, b'0', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5118);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5119, '商户创建', 'booking:merchant:create', 3, 1, 5118, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5119);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5120, '商户更新', 'booking:merchant:update', 3, 2, 5118, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5120);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5121, '店铺管理', 'booking:shop:query', 2, 1, 5100, 'shop', 'ep:shop', 'booking/shop/index', NULL, 0, b'0', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5121);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5122, '店铺创建', 'booking:shop:create', 3, 1, 5121, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5122);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5123, '店铺更新', 'booking:shop:update', 3, 2, 5121, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5123);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5124, '店铺开业', 'booking:shop:open', 3, 3, 5121, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5124);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5125, '店铺歇业', 'booking:shop:close', 3, 4, 5121, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5125);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5205, '店铺巡检', 'booking:ops-shop:query', 2, 0, 5200, 'shop', 'ep:shop', 'booking/ops/shop/index', NULL, 0, b'0', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5205);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5206, '强制开业', 'booking:ops-shop:force-open', 3, 1, 5205, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5206);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5207, '强制歇业(店)', 'booking:ops-shop:force-close', 3, 2, 5205, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5207);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5208, '注销店铺', 'booking:ops-shop:cancel', 3, 3, 5205, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5208);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5209, '注销商户', 'booking:ops-merchant:cancel', 3, 4, 5205, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5209);

UPDATE `system_tenant_package`
SET `menu_ids` = CONCAT(TRIM(TRAILING ']' FROM `menu_ids`), ',5118,5119,5120,5121,5122,5123,5124,5125]')
WHERE `deleted` = b'0'
  AND `menu_ids` LIKE '%5100%'
  AND `menu_ids` NOT LIKE '%5118%';

INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.`id`, m.`id`, '1', NOW(), '1', NOW(), b'0', r.`tenant_id`
FROM `system_role` r
INNER JOIN `system_menu` m ON m.`id` BETWEEN 5118 AND 5125 AND m.`deleted` = b'0'
WHERE r.`code` = 'tenant_admin' AND r.`deleted` = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.`id` AND rm.`menu_id` = m.`id` AND rm.`deleted` = b'0'
  );

INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.`id`, m.`id`, '1', NOW(), '1', NOW(), b'0', r.`tenant_id`
FROM `system_role` r
INNER JOIN `system_menu` m ON m.`id` IN (5121,5122,5123,5124,5125) AND m.`deleted` = b'0'
WHERE r.`code` = 'merchant_admin' AND r.`deleted` = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.`id` AND rm.`menu_id` = m.`id` AND rm.`deleted` = b'0'
  );

INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.`id`, m.`id`, '1', NOW(), '1', NOW(), b'0', r.`tenant_id`
FROM `system_role` r
INNER JOIN `system_menu` m ON m.`id` IN (5121,5123) AND m.`deleted` = b'0'
WHERE r.`code` = 'shop_manager' AND r.`deleted` = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.`id` AND rm.`menu_id` = m.`id` AND rm.`deleted` = b'0'
  );

INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.`id`, m.`id`, '1', NOW(), '1', NOW(), b'0', r.`tenant_id`
FROM `system_role` r
INNER JOIN `system_menu` m ON m.`id` IN (5205, 5206, 5207, 5208, 5209) AND m.`deleted` = b'0'
WHERE r.`code` = 'super_admin' AND r.`deleted` = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.`id` AND rm.`menu_id` = m.`id` AND rm.`deleted` = b'0'
  );
