-- ----------------------------
-- 会员中心模块建表脚本（缺失表补全）
-- 共 11 张表
-- 说明：h2-test-sql=由模块测试 SQL 转换；do-generated=由 DO 类字段推断生成
-- ----------------------------

-- ----------------------------
-- member_address (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `member_address` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL,
    `name` varchar(10) NOT NULL,
    `mobile` varchar(20) NOT NULL,
    `area_id` bigint NOT NULL,
    `detail_address` varchar(250) NOT NULL,
    `default_status` bit(1) NOT NULL,
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `creator` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `updater` varchar(64) DEFAULT '',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户收件地址';

-- ----------------------------
-- member_config (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `member_config` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `point_trade_deduct_enable` bit(1) NULL COMMENT '积分抵扣开关',
    `point_trade_deduct_unit_price` int NULL COMMENT '积分抵扣，单位：分',
    `point_trade_deduct_max_price` int NULL COMMENT '积分抵扣最大值',
    `point_trade_give_point` int NULL COMMENT '1 元赠送多少分',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '会员配置';

-- ----------------------------
-- member_experience_record (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `member_experience_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `user_id` bigint NULL COMMENT '用户编号',
    `biz_type` tinyint NULL COMMENT '业务类型',
    `biz_id` varchar(255) NULL COMMENT '业务编号',
    `title` varchar(255) NULL COMMENT '标题',
    `description` varchar(255) NULL COMMENT '描述',
    `experience` int NULL COMMENT '经验',
    `total_experience` int NULL COMMENT '变更后的经验',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '会员经验记录';

-- ----------------------------
-- member_group (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `member_group` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `name`        varchar(255)  NOT NULL,
    `remark`      varchar(255)  NOT NULL,
    `status` tinyint NOT NULL DEFAULT '0',
    `creator`     varchar(255)           DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater`     varchar(255)           DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     bit(1) NOT NULL DEFAULT b'0',
    `tenant_id`      bigint   not null default '0',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户分组';

-- ----------------------------
-- member_level (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `member_level` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `name`           varchar(255)  NOT NULL,
    `experience`     int      NOT NULL,
    `level`          int      NOT NULL,
    `discount_percent`       int      NOT NULL,
    `icon`           varchar(255)  NOT NULL,
    `background_url` varchar(255)  NOT NULL,
    `creator`        varchar(255)           DEFAULT '',
    `create_time`    datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater`        varchar(255)           DEFAULT '',
    `update_time`    datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`        bit(1) NOT NULL DEFAULT b'0',
    `tenant_id`      bigint   not null default '0',
    `status` tinyint NOT NULL DEFAULT '0',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '会员等级';

-- ----------------------------
-- member_level_record (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `member_level_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `user_id` bigint NULL COMMENT '用户编号',
    `level_id` bigint NULL COMMENT '等级编号',
    `level` int NULL COMMENT '会员等级',
    `discount_percent` int NULL COMMENT '享受折扣',
    `experience` int NULL COMMENT '升级经验',
    `user_experience` int NULL COMMENT '会员此时的经验',
    `remark` varchar(500) NULL COMMENT '备注',
    `description` varchar(255) NULL COMMENT '描述',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '会员等级记录';

-- ----------------------------
-- member_point_record (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `member_point_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `user_id` bigint NULL COMMENT '用户编号',
    `biz_id` varchar(255) NULL COMMENT '业务编码',
    `biz_type` tinyint NULL COMMENT '业务类型',
    `title` varchar(255) NULL COMMENT '积分标题',
    `description` varchar(255) NULL COMMENT '积分描述',
    `point` int NULL COMMENT '变动积分',
    `total_point` int NULL COMMENT '变动后的积分',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户积分记录';

-- ----------------------------
-- member_sign_in_config (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `member_sign_in_config` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '规则自增主键',
    `day` int NULL COMMENT '签到第 x 天',
    `point` int NULL COMMENT '奖励积分',
    `experience` int NULL COMMENT '奖励经验',
    `status` tinyint NULL COMMENT '状态',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '签到规则';

-- ----------------------------
-- member_sign_in_record (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `member_sign_in_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `user_id` bigint NULL COMMENT '签到用户',
    `day` int NULL COMMENT '第几天签到',
    `point` int NULL COMMENT '签到的积分',
    `experience` int NULL COMMENT '签到的经验',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '签到记录';

-- ----------------------------
-- member_tag (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `member_tag` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `name`        varchar(255)  NOT NULL,
    `creator`     varchar(255)           DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater`     varchar(255)           DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     bit(1) NOT NULL DEFAULT b'0',
    `tenant_id`   bigint   NOT NULL default '0',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '会员标签';

-- ----------------------------
-- member_user (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `member_user` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `nickname`    varchar(30)  NOT NULL DEFAULT '' ,
    `name`        varchar(30)  NULL ,
    sex           tinyint      null ,
    birthday      datetime     null ,
    area_id       int          null ,
    mark          varchar(255) null ,
    point         int                   default 0 null ,
    `avatar`      varchar(255) NOT NULL DEFAULT '' ,
    `status`      tinyint      NOT NULL ,
    `mobile`      varchar(11)  NOT NULL ,
    `email`       varchar(50)  NULL ,
    `password`    varchar(100) NOT NULL DEFAULT '' ,
    `register_ip` varchar(32)  NOT NULL ,
    `login_ip`    varchar(50)  NULL     DEFAULT '' ,
    `login_date`  datetime     NULL     DEFAULT NULL ,
    `tag_ids`     varchar(255) NULL     DEFAULT NULL ,
    `level_id`    bigint       NULL     DEFAULT NULL ,
    `experience`  bigint       NULL     DEFAULT NULL ,
    `group_id`    bigint       NULL     DEFAULT NULL ,
    `creator`     varchar(64)  NULL     DEFAULT '' ,
    `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ,
    `updater`     varchar(64)  NULL     DEFAULT '' ,
    `update_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP ,
    `deleted`     bit(1)       NOT NULL DEFAULT '0' ,
    `tenant_id`   bigint       not null default '0',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';
