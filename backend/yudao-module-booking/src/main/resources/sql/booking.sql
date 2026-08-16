/*
  booking 模块业务增量 SQL（在 init.sql 初始化库上执行）
  1) system_tenant 增加 tenant_type、tenant_code
  2) 新建 rb_merchant（1:N 租户）、rb_shop（1:N 商户）
  3) CREATE rb_* 业务表（含 merchant_id / shop_id）

  已有库若曾把商家字段挂在 system_tenant，先执行 tenant_merchant_split.sql
  已有库已是「租户 1:1 商户」结构，执行 merchant_shop_hierarchy.sql（P1 层级迁移）
*/

SET NAMES utf8mb4;

-- ----------------------------
-- 1. 租户类型（1=系统 2=普通；全库仅允许 1 个系统租户）
-- ----------------------------
ALTER TABLE `system_tenant`
  ADD COLUMN `tenant_type` tinyint NOT NULL DEFAULT 2 COMMENT '1=系统租户 2=普通租户' AFTER `name`;

ALTER TABLE `system_tenant`
  ADD COLUMN `tenant_code` varchar(32) NULL DEFAULT NULL COMMENT '租户对内编码' AFTER `tenant_type`;

ALTER TABLE `system_tenant`
  ADD UNIQUE KEY `uk_tenant_code` (`tenant_code`);

UPDATE `system_tenant` SET `tenant_type` = 1 WHERE `package_id` = 0 AND `deleted` = b'0';
UPDATE `system_tenant` SET `tenant_type` = 2 WHERE (`package_id` IS NULL OR `package_id` <> 0) AND `deleted` = b'0';

-- ----------------------------
-- 2. 商家（租户 1:N；经营字段暂保留至 P3 下沉到 shop）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `rb_merchant` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `merchant_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '商户入口 code',
  `tenant_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '兼容旧入口 code，P7 前保留',
  `short_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '展示简称',
  `logo_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Logo',
  `category` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '业态',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/OPEN/CLOSED/CANCELLED',
  `booking_status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DRAFT' COMMENT '兼容旧开业字段，P3 后停写',
  `opened_at` datetime NULL DEFAULT NULL COMMENT '开业时间（兼容）',
  `address` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '地址（兼容，P3 下沉 shop）',
  `latitude` decimal(10,7) NULL DEFAULT NULL COMMENT '纬度（兼容）',
  `longitude` decimal(10,7) NULL DEFAULT NULL COMMENT '经度（兼容）',
  `wx_mch_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '微信商户号',
  `config_json` json NULL COMMENT '主页配置（兼容，P3 下沉 shop）',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_merchant_code` (`merchant_code`) USING BTREE,
  UNIQUE KEY `uk_tenant_code` (`tenant_code`) USING BTREE,
  KEY `idx_tenant_id` (`tenant_id`) USING BTREE,
  KEY `idx_status` (`status`) USING BTREE,
  KEY `idx_booking_status` (`booking_status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商家';

-- 为已有普通租户补空商家行（P2 起应用层不再自动建；本段仅照顾先有租户后跑 SQL 的库）
INSERT INTO `rb_merchant` (`tenant_id`, `merchant_code`, `booking_status`, `status`)
SELECT t.`id`, CONCAT('m', LPAD(t.`id`, 7, '0')), 'DRAFT', 'DRAFT'
FROM `system_tenant` t
WHERE t.`tenant_type` = 2
  AND t.`deleted` = b'0'
  AND NOT EXISTS (SELECT 1 FROM `rb_merchant` m WHERE m.`tenant_id` = t.`id` AND m.`deleted` = b'0');

UPDATE `system_tenant` t
INNER JOIN `rb_merchant` m ON m.`tenant_id` = t.`id` AND m.`deleted` = b'0'
SET t.`tenant_code` = CONCAT('t', LPAD(t.`id`, 7, '0'))
WHERE t.`tenant_code` IS NULL AND t.`tenant_type` = 2 AND t.`deleted` = b'0';

-- ----------------------------
-- 2b. 店铺（商户 1:N；C 端主入口 shop_code）
-- ----------------------------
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

INSERT INTO `rb_shop` (`tenant_id`, `merchant_id`, `shop_code`, `name`, `booking_status`)
SELECT m.`tenant_id`, m.`id`,
       IFNULL(NULLIF(m.`tenant_code`, ''), CONCAT('s', LPAD(m.`id`, 7, '0'))),
       IFNULL(m.`short_name`, '默认店'),
       IFNULL(m.`booking_status`, 'DRAFT')
FROM `rb_merchant` m
WHERE m.`deleted` = b'0'
  AND NOT EXISTS (SELECT 1 FROM `rb_shop` s WHERE s.`merchant_id` = m.`id` AND s.`deleted` = b'0');

-- ----------------------------
-- 3. 房间
-- ----------------------------
CREATE TABLE IF NOT EXISTS `rb_room` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '房间编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `merchant_id` bigint NULL DEFAULT NULL COMMENT '商户编号',
  `shop_id` bigint NULL DEFAULT NULL COMMENT '店铺编号',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '房间名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '房间描述',
  `cover_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '封面图',
  `capacity` int NULL DEFAULT NULL COMMENT '容纳人数',
  `tags` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '标签',
  `area_sqm` decimal(8,2) NULL DEFAULT NULL COMMENT '面积(平方米)',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/ON_SHELF/OFF_SHELF',
  `sort_no` int NOT NULL DEFAULT 0 COMMENT '排序',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_tenant_status` (`tenant_id`, `status`) USING BTREE,
  INDEX `idx_shop_status` (`shop_id`, `status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '房间';

CREATE TABLE IF NOT EXISTS `rb_room_image` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `room_id` bigint NOT NULL COMMENT '房间编号',
  `url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '图片地址',
  `sort_no` int NOT NULL DEFAULT 0 COMMENT '排序',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_room` (`room_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '房间图片';

CREATE TABLE IF NOT EXISTS `rb_room_price_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `room_id` bigint NOT NULL COMMENT '房间编号',
  `rule_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'HOURLY/SLOT/PACKAGE',
  `day_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ALL' COMMENT 'ALL/WEEKDAY/WEEKEND',
  `start_time` time NULL DEFAULT NULL COMMENT '规则开始时刻',
  `end_time` time NULL DEFAULT NULL COMMENT '规则结束时刻',
  `duration_minutes` int NULL DEFAULT NULL COMMENT '时长(分钟)，PACKAGE 等使用',
  `price_fen` int NOT NULL DEFAULT 0 COMMENT '价格(分)',
  `deposit_fen` int NOT NULL DEFAULT 0 COMMENT '押金(分)',
  `member_price_fen` int NULL DEFAULT NULL COMMENT '会员价(分)',
  `priority` int NOT NULL DEFAULT 0 COMMENT '优先级，越大越优先',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ENABLE' COMMENT 'ENABLE/DISABLE',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_room_priority` (`room_id`, `priority`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '房间价格规则';

CREATE TABLE IF NOT EXISTS `rb_room_busy` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `room_id` bigint NOT NULL COMMENT '房间编号',
  `start_at` datetime NOT NULL COMMENT '占用开始时间',
  `end_at` datetime NOT NULL COMMENT '占用结束时间',
  `order_id` bigint NULL DEFAULT NULL COMMENT '关联订单编号',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'HOLD' COMMENT 'HOLD/CONFIRMED/RELEASED',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_room_time` (`room_id`, `start_at`, `end_at`) USING BTREE,
  INDEX `idx_order` (`order_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '房间占用区间';

-- ----------------------------
-- 3. 订单与支付
-- ----------------------------
CREATE TABLE IF NOT EXISTS `rb_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单编号',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '业务单号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `merchant_id` bigint NULL DEFAULT NULL COMMENT '商户编号',
  `shop_id` bigint NULL DEFAULT NULL COMMENT '店铺编号',
  `user_id` bigint NOT NULL COMMENT 'C 端用户编号',
  `room_id` bigint NOT NULL COMMENT '房间编号',
  `start_at` datetime NOT NULL COMMENT '预约开始时间',
  `end_at` datetime NOT NULL COMMENT '预约结束时间',
  `amount_fen` int NOT NULL DEFAULT 0 COMMENT '应付金额(分)',
  `discount_fen` int NOT NULL DEFAULT 0 COMMENT '优惠金额(分)',
  `point_deduct_fen` int NOT NULL DEFAULT 0 COMMENT '积分抵扣金额(分)',
  `pay_amount_fen` int NOT NULL DEFAULT 0 COMMENT '实付金额(分)',
  `deposit_fen` int NOT NULL DEFAULT 0 COMMENT '押金(分)',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'CREATED' COMMENT 'CREATED/PAID/IN_USE/COMPLETED/CANCELLED/CLOSED',
  `pay_status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'UNPAID' COMMENT 'UNPAID/PAID/REFUNDING/REFUNDED',
  `power_status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'UNKNOWN' COMMENT 'UNKNOWN/ON/OFF',
  `contact_mobile` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系手机',
  `remark` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `paid_at` datetime NULL DEFAULT NULL COMMENT '支付时间',
  `cancel_at` datetime NULL DEFAULT NULL COMMENT '取消时间',
  `start_use_at` datetime NULL DEFAULT NULL COMMENT '开始使用时间',
  `end_use_at` datetime NULL DEFAULT NULL COMMENT '结束使用时间',
  `pay_expire_at` datetime NULL DEFAULT NULL COMMENT '支付截止时间',
  `cancel_reason` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '取消原因',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no` (`order_no`) USING BTREE,
  INDEX `idx_tenant_user` (`tenant_id`, `user_id`, `create_time`) USING BTREE,
  INDEX `idx_shop_user` (`shop_id`, `user_id`, `create_time`) USING BTREE,
  INDEX `idx_room_time` (`room_id`, `start_at`) USING BTREE,
  INDEX `idx_status` (`status`) USING BTREE,
  INDEX `idx_status_expire` (`status`, `pay_expire_at`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '预约订单';

CREATE TABLE IF NOT EXISTS `rb_payment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `merchant_id` bigint NULL DEFAULT NULL COMMENT '商户编号',
  `shop_id` bigint NULL DEFAULT NULL COMMENT '店铺编号',
  `order_id` bigint NOT NULL COMMENT '订单编号',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '业务单号',
  `pay_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '支付单号',
  `channel` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'WECHAT' COMMENT '支付渠道',
  `transaction_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '渠道交易号',
  `amount_fen` int NOT NULL DEFAULT 0 COMMENT '支付金额(分)',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'INIT' COMMENT 'INIT/SUCCESS/FAIL/CLOSED',
  `prepay_id` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '预支付标识',
  `notify_raw` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '回调原文',
  `paid_at` datetime NULL DEFAULT NULL COMMENT '支付成功时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_pay_no` (`pay_no`) USING BTREE,
  INDEX `idx_order` (`order_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '支付单';

CREATE TABLE IF NOT EXISTS `rb_refund` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `merchant_id` bigint NULL DEFAULT NULL COMMENT '商户编号',
  `shop_id` bigint NULL DEFAULT NULL COMMENT '店铺编号',
  `order_id` bigint NOT NULL COMMENT '订单编号',
  `payment_id` bigint NOT NULL COMMENT '支付单编号',
  `refund_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '退款单号',
  `amount_fen` int NOT NULL DEFAULT 0 COMMENT '退款金额(分)',
  `reason` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '退款原因',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'INIT' COMMENT 'INIT/SUCCESS/FAIL',
  `wx_refund_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '微信退款单号',
  `notify_raw` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '回调原文',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_refund_no` (`refund_no`) USING BTREE,
  INDEX `idx_order` (`order_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '退款单';

-- ----------------------------
-- 4. 会员与积分
-- ----------------------------
CREATE TABLE IF NOT EXISTS `rb_member` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `merchant_id` bigint NULL DEFAULT NULL COMMENT '商户编号',
  `user_id` bigint NOT NULL COMMENT 'C 端用户编号',
  `level_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '会员等级编码',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ENABLE' COMMENT 'ENABLE/DISABLE',
  `joined_at` datetime NULL DEFAULT NULL COMMENT '入会时间',
  `expire_at` datetime NULL DEFAULT NULL COMMENT '会员到期时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_merchant_user` (`merchant_id`, `user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '企业会员档案';

CREATE TABLE IF NOT EXISTS `rb_member_level` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `merchant_id` bigint NULL DEFAULT NULL COMMENT '商户编号',
  `level_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '等级编码',
  `level_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '等级名称',
  `discount_bp` int NOT NULL DEFAULT 10000 COMMENT '折扣基点，10000=100%',
  `min_point` int NOT NULL DEFAULT 0 COMMENT '最低积分门槛',
  `privileges_json` json NULL COMMENT '权益配置',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_merchant_level` (`merchant_id`, `level_code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '会员等级';

CREATE TABLE IF NOT EXISTS `rb_point_account` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `merchant_id` bigint NULL DEFAULT NULL COMMENT '商户编号',
  `user_id` bigint NOT NULL COMMENT 'C 端用户编号',
  `balance` int NOT NULL DEFAULT 0 COMMENT '可用积分',
  `frozen` int NOT NULL DEFAULT 0 COMMENT '冻结积分',
  `updated_at` datetime NULL DEFAULT NULL COMMENT '余额更新时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_merchant_user` (`merchant_id`, `user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '积分账户';

CREATE TABLE IF NOT EXISTS `rb_point_ledger` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `merchant_id` bigint NULL DEFAULT NULL COMMENT '商户编号',
  `user_id` bigint NOT NULL COMMENT 'C 端用户编号',
  `account_id` bigint NOT NULL COMMENT '积分账户编号',
  `change_amount` int NOT NULL COMMENT '变动积分(+/-)',
  `balance_after` int NOT NULL COMMENT '变动后余额',
  `biz_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'ORDER_REWARD/DEDUCT/ADJUST/EXCHANGE',
  `biz_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '业务单号',
  `remark` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_tenant_biz` (`tenant_id`, `biz_type`, `biz_id`) USING BTREE,
  UNIQUE INDEX `uk_merchant_biz` (`merchant_id`, `biz_type`, `biz_id`) USING BTREE,
  INDEX `idx_account` (`account_id`, `create_time`) USING BTREE,
  INDEX `idx_user` (`tenant_id`, `user_id`, `create_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '积分流水';

-- ----------------------------
-- 5. 物联网
-- ----------------------------
CREATE TABLE IF NOT EXISTS `rb_iot_device` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `merchant_id` bigint NULL DEFAULT NULL COMMENT '商户编号',
  `shop_id` bigint NULL DEFAULT NULL COMMENT '店铺编号',
  `device_sn` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '设备序列号',
  `device_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '设备名称',
  `gateway_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'MQTT' COMMENT 'MQTT/HTTP',
  `online_status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'OFFLINE' COMMENT 'ONLINE/OFFLINE',
  `last_heartbeat_at` datetime NULL DEFAULT NULL COMMENT '最后心跳时间',
  `meta_json` json NULL COMMENT '设备元数据',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ENABLE' COMMENT 'ENABLE/DISABLE',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_device_sn` (`device_sn`) USING BTREE,
  INDEX `idx_tenant` (`tenant_id`) USING BTREE,
  INDEX `idx_shop` (`shop_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '物联网设备';

CREATE TABLE IF NOT EXISTS `rb_room_device` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `room_id` bigint NOT NULL COMMENT '房间编号',
  `device_id` bigint NOT NULL COMMENT '设备编号',
  `bind_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'POWER' COMMENT '绑定类型 POWER',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_room_device` (`room_id`, `device_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '房间设备绑定';

CREATE TABLE IF NOT EXISTS `rb_iot_command` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `device_id` bigint NOT NULL COMMENT '设备编号',
  `room_id` bigint NULL DEFAULT NULL COMMENT '房间编号',
  `order_id` bigint NULL DEFAULT NULL COMMENT '订单编号',
  `command` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'POWER_ON/POWER_OFF/QUERY',
  `request_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '请求唯一标识',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SENT/ACK_OK/ACK_FAIL/TIMEOUT',
  `request_payload` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '请求载荷',
  `response_payload` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '响应载荷',
  `retry_count` int NOT NULL DEFAULT 0 COMMENT '重试次数',
  `finished_at` datetime NULL DEFAULT NULL COMMENT '完成时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_request_id` (`request_id`) USING BTREE,
  INDEX `idx_order` (`order_id`) USING BTREE,
  INDEX `idx_device_status` (`device_id`, `status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '物联网指令';

-- ----------------------------
-- 6. 客服
-- ----------------------------
CREATE TABLE IF NOT EXISTS `rb_cs_session` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `merchant_id` bigint NULL DEFAULT NULL COMMENT '商户编号',
  `shop_id` bigint NULL DEFAULT NULL COMMENT '店铺编号',
  `user_id` bigint NOT NULL COMMENT 'C 端用户编号',
  `staff_id` bigint NULL DEFAULT NULL COMMENT '接待员工编号(system_users.id)',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN/CLOSED',
  `last_msg_at` datetime NULL DEFAULT NULL COMMENT '最后消息时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_tenant_user` (`tenant_id`, `user_id`) USING BTREE,
  INDEX `idx_shop_user` (`shop_id`, `user_id`) USING BTREE,
  INDEX `idx_status` (`status`, `last_msg_at`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '客服会话';

CREATE TABLE IF NOT EXISTS `rb_cs_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `session_id` bigint NOT NULL COMMENT '会话编号',
  `tenant_id` bigint NOT NULL COMMENT '租户编号',
  `sender_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'USER/STAFF/SYSTEM',
  `sender_id` bigint NULL DEFAULT NULL COMMENT '发送人编号',
  `msg_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'TEXT' COMMENT 'TEXT/IMAGE',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息内容',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_session` (`session_id`, `create_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '客服消息';

-- ----------------------------
-- 7. 幂等（可选）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `rb_idempotent` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `idem_key` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '幂等键',
  `response_hash` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '响应摘要',
  `response_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '首次成功响应 JSON',
  `expire_at` datetime NOT NULL COMMENT '过期时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_idem_key` (`idem_key`) USING BTREE,
  INDEX `idx_expire` (`expire_at`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '接口幂等';

-- 已建库补列（列已存在时跳过）
SET @db := DATABASE();
SET @ddl := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rb_idempotent' AND COLUMN_NAME = 'response_json') > 0,
    'SELECT 1',
    'ALTER TABLE `rb_idempotent` ADD COLUMN `response_json` text NULL COMMENT ''首次成功响应 JSON'' AFTER `response_hash`'
  )
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ----------------------------
-- 8. 菜单权限（企业管理后台；ID 5100–5117，挂到租户套餐与 tenant_admin）
-- 目录/页面 visible=0：侧边栏由 admin remaining.ts 静态路由提供，避免与动态菜单重复。
-- 本段用于 @PreAuthorize、v-hasPermi、租户套餐；执行后需重新登录（权限缓存）。
-- ----------------------------
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5100, '房间预约', '', 1, 90, 0, '/booking-perm', 'ep:office-building', NULL, NULL, 0, b'0', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5100);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5101, '企业信息', 'booking:merchant-tenant:query', 2, 1, 5100, 'tenant', 'ep:shop', 'booking/tenant/index', NULL, 0, b'0', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5101);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5102, '企业资料更新', 'booking:merchant-tenant:update', 3, 1, 5101, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5102);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5103, '企业开业', 'booking:merchant-tenant:open', 3, 2, 5101, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5103);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5104, '企业歇业', 'booking:merchant-tenant:close', 3, 3, 5101, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5104);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5105, '房间管理', 'booking:merchant-room:query', 2, 2, 5100, 'room', 'ep:house', 'booking/room/index', NULL, 0, b'0', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5105);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5106, '房间创建', 'booking:merchant-room:create', 3, 1, 5105, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5106);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5107, '房间更新', 'booking:merchant-room:update', 3, 2, 5105, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5107);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5108, '房间删除', 'booking:merchant-room:delete', 3, 3, 5105, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5108);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5109, '订单管理', 'booking:merchant-order:query', 2, 3, 5100, 'order', 'ep:list', 'booking/order/index', NULL, 0, b'0', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5109);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5110, '代客开闸', 'booking:merchant-order:power', 3, 1, 5109, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5110);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5111, '设备管理', 'booking:merchant-device:query', 2, 4, 5100, 'device', 'ep:cpu', 'booking/device/index', NULL, 0, b'0', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5111);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5112, '设备登记', 'booking:merchant-device:create', 3, 1, 5111, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5112);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5113, '会员积分', 'booking:merchant-point:query', 2, 5, 5100, 'point', 'ep:coin', 'booking/point/index', NULL, 0, b'0', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5113);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5114, '客服会话', 'booking:merchant-cs:query', 2, 6, 5100, 'cs', 'ep:chat-dot-round', 'booking/cs/index', NULL, 0, b'0', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5114);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5115, '客服回复', 'booking:merchant-cs:reply', 3, 1, 5114, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5115);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5116, '短信记录', 'booking:merchant-sms:query', 2, 7, 5100, 'sms', 'ep:message', 'booking/sms/index', NULL, 0, b'0', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5116);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5117, '积分调账', 'booking:merchant-point:adjust', 3, 1, 5113, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5117);

-- P6: 商户/店铺管理菜单（替换旧「企业信息」主路径；5101–5104 保留权限兼容）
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

-- 若 5113 已按旧脚本写入，纠正名称与查询权限
UPDATE `system_menu`
SET `name` = '会员积分', `permission` = 'booking:merchant-point:query', `updater` = '1', `update_time` = NOW()
WHERE `id` = 5113 AND `deleted` = b'0';

-- 套餐追加企业管理菜单（已含 5100 则跳过）
UPDATE `system_tenant_package`
SET `menu_ids` = CASE
  WHEN `menu_ids` IS NULL OR `menu_ids` IN ('', '[]') THEN
    '[5100,5101,5102,5103,5104,5105,5106,5107,5108,5109,5110,5111,5112,5113,5114,5115,5116,5117,5118,5119,5120,5121,5122,5123,5124,5125]'
  ELSE
    CONCAT(TRIM(TRAILING ']' FROM `menu_ids`), ',5100,5101,5102,5103,5104,5105,5106,5107,5108,5109,5110,5111,5112,5113,5114,5115,5116,5117,5118,5119,5120,5121,5122,5123,5124,5125]')
END
WHERE `deleted` = b'0'
  AND `menu_ids` NOT LIKE '%5100%';

-- 已含 5100 的套餐补 5116/5117
UPDATE `system_tenant_package`
SET `menu_ids` = CONCAT(TRIM(TRAILING ']' FROM `menu_ids`), ',5116,5117]')
WHERE `deleted` = b'0'
  AND `menu_ids` LIKE '%5100%'
  AND `menu_ids` NOT LIKE '%5116%';

-- 已含 5100 的套餐补 5118–5125（商户/店铺）
UPDATE `system_tenant_package`
SET `menu_ids` = CONCAT(TRIM(TRAILING ']' FROM `menu_ids`), ',5118,5119,5120,5121,5122,5123,5124,5125]')
WHERE `deleted` = b'0'
  AND `menu_ids` LIKE '%5100%'
  AND `menu_ids` NOT LIKE '%5118%';

-- 租户管理员补齐角色菜单
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.`id`, m.`id`, '1', NOW(), '1', NOW(), b'0', r.`tenant_id`
FROM `system_role` r
INNER JOIN `system_menu` m ON m.`id` BETWEEN 5100 AND 5125 AND m.`deleted` = b'0'
WHERE r.`code` = 'tenant_admin' AND r.`deleted` = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.`id` AND rm.`menu_id` = m.`id` AND rm.`deleted` = b'0'
  );

-- 08: 预约成功短信模板（渠道取已有第一条；管理端可再改 channel / api_template_id）
INSERT INTO `system_sms_template` (
  `type`, `status`, `code`, `name`, `content`, `params`, `remark`,
  `api_template_id`, `channel_id`, `channel_code`, `creator`, `create_time`, `updater`, `update_time`, `deleted`
)
SELECT 2, 0, 'booking-order-paid', '预约支付成功',
  '您预约的{roomName}已支付成功，时段{startAt}至{endAt}，单号{orderNo}。',
  '["roomName","startAt","endAt","orderNo"]',
  'booking 08 批业务通知',
  'booking-order-paid', c.`id`, c.`code`, '1', NOW(), '1', NOW(), b'0'
FROM `system_sms_channel` c
WHERE c.`deleted` = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM `system_sms_template` t WHERE t.`code` = 'booking-order-paid' AND t.`deleted` = b'0'
  )
ORDER BY c.`id`
LIMIT 1;

-- 07: 已有库补流水唯一索引（新建库 CREATE 已含 uk_tenant_biz）
SET @exist := (
  SELECT COUNT(1) FROM information_schema.statistics
  WHERE table_schema = DATABASE() AND table_name = 'rb_point_ledger' AND index_name = 'uk_tenant_biz'
);
SET @sqlstmt := IF(@exist = 0,
  'ALTER TABLE `rb_point_ledger` ADD UNIQUE INDEX `uk_tenant_biz` (`tenant_id`, `biz_type`, `biz_id`)',
  'SELECT 1');
PREPARE stmt FROM @sqlstmt;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ----------------------------
-- 10. 运营后台 booking 扩展菜单（ID 5200–5203）
-- 不写入租户套餐：仅平台 super_admin 可见权限；侧边栏由 remaining.ts 静态路由提供。
-- ----------------------------
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5200, '运营后台', '', 1, 91, 0, '/booking-ops-perm', 'ep:monitor', NULL, NULL, 0, b'0', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5200);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5201, '企业管理', 'booking:ops-tenant:query', 2, 1, 5200, 'tenant', 'ep:office-building', 'booking/ops/tenant/index', NULL, 0, b'0', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5201);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5202, '强制歇业', 'booking:ops-tenant:force-close', 3, 1, 5201, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5202);
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5204, '代维商家资料', 'booking:ops-tenant:update', 3, 2, 5201, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5204);

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5203, '订单巡检', 'booking:ops-order:query', 2, 2, 5200, 'order', 'ep:search', 'booking/ops/order/index', NULL, 0, b'0', b'1', b'1', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `id` = 5203);

-- P6: 运营店铺巡检（按店强制操作）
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

-- 平台超级管理员补齐运营菜单（不写入租户套餐，避免企业账号获得强制歇业）
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.`id`, m.`id`, '1', NOW(), '1', NOW(), b'0', r.`tenant_id`
FROM `system_role` r
INNER JOIN `system_menu` m ON m.`id` IN (5200, 5201, 5202, 5203, 5204, 5205, 5206, 5207, 5208, 5209) AND m.`deleted` = b'0'
WHERE r.`code` = 'super_admin' AND r.`deleted` = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM `system_role_menu` rm
    WHERE rm.`role_id` = r.`id` AND rm.`menu_id` = m.`id` AND rm.`deleted` = b'0'
  );
