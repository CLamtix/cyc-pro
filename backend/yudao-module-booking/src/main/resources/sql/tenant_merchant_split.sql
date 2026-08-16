/*
  租户 / 商家信息拆分迁移（已有库执行）
  1) system_tenant 增加 tenant_type
  2) 新建 rb_merchant，迁入原 booking 扩展字段
  3) 删除 system_tenant 上的商家列
*/

SET NAMES utf8mb4;

-- 1. 租户类型
ALTER TABLE `system_tenant`
  ADD COLUMN `tenant_type` tinyint NOT NULL DEFAULT 2 COMMENT '1=系统租户 2=普通租户' AFTER `name`;

UPDATE `system_tenant`
SET `tenant_type` = 1
WHERE `package_id` = 0 AND `deleted` = b'0';

UPDATE `system_tenant`
SET `tenant_type` = 2
WHERE (`package_id` IS NULL OR `package_id` <> 0) AND `deleted` = b'0';

-- 2. 商家表
CREATE TABLE IF NOT EXISTS `rb_merchant` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `tenant_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '小程序入口 code，开业后生成',
  `short_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '展示简称',
  `logo_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Logo',
  `category` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '业态',
  `booking_status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/OPEN/CLOSED',
  `opened_at` datetime NULL DEFAULT NULL COMMENT '开业时间',
  `address` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '地址',
  `latitude` decimal(10,7) NULL DEFAULT NULL COMMENT '纬度',
  `longitude` decimal(10,7) NULL DEFAULT NULL COMMENT '经度',
  `wx_mch_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '微信商户号',
  `config_json` json NULL COMMENT '主页配置',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_tenant_id` (`tenant_id`) USING BTREE,
  UNIQUE KEY `uk_tenant_code` (`tenant_code`) USING BTREE,
  KEY `idx_booking_status` (`booking_status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商家经营资料';

-- 3. 从 system_tenant 迁入（普通租户；列不存在时本段需人工跳过）
INSERT INTO `rb_merchant` (
  `tenant_id`, `tenant_code`, `short_name`, `logo_url`, `category`, `booking_status`, `opened_at`,
  `address`, `latitude`, `longitude`, `wx_mch_id`, `config_json`, `creator`, `create_time`, `updater`, `update_time`, `deleted`
)
SELECT
  t.`id`, t.`tenant_code`, t.`short_name`, t.`logo_url`, t.`category`,
  IFNULL(t.`booking_status`, 'DRAFT'), t.`opened_at`,
  t.`address`, t.`latitude`, t.`longitude`, t.`wx_mch_id`, t.`config_json`,
  t.`creator`, t.`create_time`, t.`updater`, t.`update_time`, t.`deleted`
FROM `system_tenant` t
WHERE t.`tenant_type` = 2
  AND t.`deleted` = b'0'
  AND NOT EXISTS (SELECT 1 FROM `rb_merchant` m WHERE m.`tenant_id` = t.`id` AND m.`deleted` = b'0');

-- 4. 清理 system_tenant 商家列与索引（若列已删可忽略报错）
ALTER TABLE `system_tenant` DROP INDEX `uk_tenant_code`;
ALTER TABLE `system_tenant` DROP INDEX `idx_booking_status`;
ALTER TABLE `system_tenant`
  DROP COLUMN `tenant_code`,
  DROP COLUMN `short_name`,
  DROP COLUMN `logo_url`,
  DROP COLUMN `category`,
  DROP COLUMN `booking_status`,
  DROP COLUMN `opened_at`,
  DROP COLUMN `address`,
  DROP COLUMN `latitude`,
  DROP COLUMN `longitude`,
  DROP COLUMN `wx_mch_id`,
  DROP COLUMN `config_json`;

-- 5. 代维商家资料权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5204, '代维商家资料', 'booking:ops-tenant:update', 3, 2, 5201, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5204);

INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.`id`, 5204, '1', NOW(), '1', NOW(), b'0', r.`tenant_id`
FROM `system_role` r
WHERE r.`code` = 'super_admin' AND r.`deleted` = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.`id` AND rm.`menu_id` = 5204 AND rm.`deleted` = b'0'
  );
