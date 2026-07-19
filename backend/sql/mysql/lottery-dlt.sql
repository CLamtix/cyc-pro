-- ----------------------------
-- 大乐透开奖相关表
-- ----------------------------

CREATE TABLE IF NOT EXISTS `dlt_draw` (
    `id`                    bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `lottery_draw_num`      varchar(20)  NOT NULL COMMENT '期号',
    `lottery_draw_time`     date         NOT NULL COMMENT '开奖日期',
    `lottery_draw_status`   int                   DEFAULT NULL COMMENT '开奖状态',
    `lottery_game_name`     varchar(50)           DEFAULT NULL COMMENT '游戏名称',
    `lottery_game_num`      varchar(10)           DEFAULT NULL COMMENT '游戏编号',
    `total_sale_amount`     decimal(18, 2)        DEFAULT NULL COMMENT '销售总额',
    `pool_balance`          decimal(18, 2)        DEFAULT NULL COMMENT '开奖前奖池',
    `pool_balance_afterdraw` decimal(18, 2)       DEFAULT NULL COMMENT '开奖后奖池',
    `draw_pdf_url`          varchar(512)          DEFAULT NULL COMMENT '开奖 PDF 链接',
    `creator`               varchar(64)           DEFAULT '' COMMENT '创建者',
    `create_time`           datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`               varchar(64)           DEFAULT '' COMMENT '更新者',
    `update_time`           datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`               bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`             bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tenant_lottery_draw_num` (`tenant_id`, `lottery_draw_num`),
    KEY `idx_lottery_draw_time` (`lottery_draw_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '大乐透开奖主表';

CREATE TABLE IF NOT EXISTS `dlt_draw_number` (
    `id`          bigint      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `draw_id`     bigint      NOT NULL COMMENT '开奖主表 ID',
    `sort_type`   varchar(20) NOT NULL COMMENT '排序类型：draw_order / natural_sort',
    `red1`        tinyint     NOT NULL COMMENT '红球 1',
    `red2`        tinyint     NOT NULL COMMENT '红球 2',
    `red3`        tinyint     NOT NULL COMMENT '红球 3',
    `red4`        tinyint     NOT NULL COMMENT '红球 4',
    `red5`        tinyint     NOT NULL COMMENT '红球 5',
    `blue1`       tinyint     NOT NULL COMMENT '蓝球 1',
    `blue2`       tinyint     NOT NULL COMMENT '蓝球 2',
    `creator`     varchar(64)          DEFAULT '' COMMENT '创建者',
    `create_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`     varchar(64)          DEFAULT '' COMMENT '更新者',
    `update_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     bit(1)      NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`   bigint      NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tenant_draw_id_sort_type` (`tenant_id`, `draw_id`, `sort_type`),
    KEY `idx_draw_id` (`draw_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '大乐透开奖号码表';

CREATE TABLE IF NOT EXISTS `dlt_prize_level` (
    `id`                  bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `draw_id`             bigint        NOT NULL COMMENT '开奖主表 ID',
    `prize_level`         varchar(50)   NOT NULL COMMENT '奖级名称',
    `sort`                int           NOT NULL COMMENT '排序',
    `group_code`          varchar(20)            DEFAULT NULL COMMENT '奖级分组编码',
    `award_type`          int                    DEFAULT NULL COMMENT '奖项类型',
    `stake_count`         bigint                 DEFAULT NULL COMMENT '中奖注数',
    `stake_amount`        decimal(18, 2)         DEFAULT NULL COMMENT '单注奖金',
    `stake_amount_format` varchar(32)            DEFAULT NULL COMMENT '单注奖金格式化值',
    `total_prize_amount`  decimal(18, 2)         DEFAULT NULL COMMENT '总奖金',
    `lottery_condition`   varchar(255)           DEFAULT NULL COMMENT '中奖条件',
    `creator`             varchar(64)            DEFAULT '' COMMENT '创建者',
    `create_time`         datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`             varchar(64)            DEFAULT '' COMMENT '更新者',
    `update_time`         datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`             bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`           bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tenant_draw_id_sort` (`tenant_id`, `draw_id`, `sort`),
    KEY `idx_draw_id` (`draw_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '大乐透奖级明细表';

CREATE TABLE IF NOT EXISTS `dlt_number_carry_stat` (
    `id`                bigint      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `main_number`       tinyint     NOT NULL COMMENT '主号码',
    `zone_type`         varchar(10) NOT NULL COMMENT '分区类型：red / blue',
    `carry_count_json`  json        NOT NULL COMMENT '带出号码次数，如 {"6": 120, "7": 115}',
    `carry_sorted_json` json        NOT NULL COMMENT '按次数降序的带出号码，如 [{"number": 6, "count": 120}]',
    `creator`           varchar(64)          DEFAULT '' COMMENT '创建者',
    `create_time`       datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           varchar(64)          DEFAULT '' COMMENT '更新者',
    `update_time`       datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           bit(1)      NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         bigint      NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tenant_main_number_zone_type` (`tenant_id`, `main_number`, `zone_type`),
    KEY `idx_zone_type` (`zone_type`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '大乐透号码带出统计表';

-- ----------------------------
-- 菜单 + 权限
-- ----------------------------

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1062000, '彩票管理', '', 1, 56, 0, '/lottery', 'ep:ticket', NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1062001, '大乐透开奖', 'lottery:dlt-draw:query', 2, 1, 1062000, 'dlt-draw', '', 'lottery/dlt/index', 'LotteryDltDraw', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1062002, '大乐透查询', 'lottery:dlt-draw:query', 3, 1, 1062001, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1062003, '大乐透导入', 'lottery:dlt-draw:import', 3, 2, 1062001, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1062004, '号码带出统计', 'lottery:dlt-carry-stat:query', 2, 2, 1062000, 'dlt-carry-stat', '', 'lottery/dlt/carryStat/index', 'LotteryDltCarryStat', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1062005, '带出统计查询', 'lottery:dlt-carry-stat:query', 3, 1, 1062004, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1062006, '带出统计计算', 'lottery:dlt-carry-stat:compute', 3, 2, 1062004, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1062007, '大乐透走势图', 'lottery:dlt-trend:query', 2, 3, 1062000, 'dlt-trend', '', 'lottery/dlt/trend/index', 'LotteryDltTrend', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1062008, '走势图查询', 'lottery:dlt-trend:query', 3, 1, 1062007, '', '', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 超级管理员角色授权
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (1, 1062000, 'admin', NOW(), 'admin', NOW(), b'0', 1);
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (1, 1062001, 'admin', NOW(), 'admin', NOW(), b'0', 1);
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (1, 1062002, 'admin', NOW(), 'admin', NOW(), b'0', 1);
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (1, 1062003, 'admin', NOW(), 'admin', NOW(), b'0', 1);
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (1, 1062004, 'admin', NOW(), 'admin', NOW(), b'0', 1);
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (1, 1062005, 'admin', NOW(), 'admin', NOW(), b'0', 1);
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (1, 1062006, 'admin', NOW(), 'admin', NOW(), b'0', 1);
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (1, 1062007, 'admin', NOW(), 'admin', NOW(), b'0', 1);
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (1, 1062008, 'admin', NOW(), 'admin', NOW(), b'0', 1);

-- ----------------------------
-- 已建表环境升级（无 tenant_id 时执行）
-- ----------------------------
-- ALTER TABLE `dlt_draw` ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号' AFTER `deleted`;
-- ALTER TABLE `dlt_draw` DROP INDEX `uk_lottery_draw_num`;
-- ALTER TABLE `dlt_draw` ADD UNIQUE KEY `uk_tenant_lottery_draw_num` (`tenant_id`, `lottery_draw_num`);
-- ALTER TABLE `dlt_draw_number` ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号' AFTER `deleted`;
-- ALTER TABLE `dlt_draw_number` DROP INDEX `uk_draw_id_sort_type`;
-- ALTER TABLE `dlt_draw_number` ADD UNIQUE KEY `uk_tenant_draw_id_sort_type` (`tenant_id`, `draw_id`, `sort_type`);
-- ALTER TABLE `dlt_prize_level` ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号' AFTER `deleted`;
-- ALTER TABLE `dlt_prize_level` DROP INDEX `uk_draw_id_sort`;
-- ALTER TABLE `dlt_prize_level` ADD UNIQUE KEY `uk_tenant_draw_id_sort` (`tenant_id`, `draw_id`, `sort`);
