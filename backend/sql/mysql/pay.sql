-- ----------------------------
-- 支付模块建表脚本（yudao-module-pay）
-- ----------------------------

-- ----------------------------
-- 支付应用
-- ----------------------------
CREATE TABLE IF NOT EXISTS `pay_app` (
    `id`                   bigint       NOT NULL AUTO_INCREMENT COMMENT '应用编号',
    `app_key`              varchar(64)  NOT NULL COMMENT '应用标识',
    `name`                 varchar(64)  NOT NULL COMMENT '应用名',
    `status`               tinyint      NOT NULL COMMENT '开启状态',
    `remark`               varchar(255)          DEFAULT NULL COMMENT '备注',
    `order_notify_url`     varchar(1024) NOT NULL COMMENT '支付结果回调地址',
    `refund_notify_url`    varchar(1024) NOT NULL COMMENT '退款结果回调地址',
    `transfer_notify_url`  varchar(1024)          DEFAULT NULL COMMENT '转账结果回调地址',
    `creator`              varchar(64)            DEFAULT '' COMMENT '创建者',
    `create_time`          datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`              varchar(64)            DEFAULT '' COMMENT '更新者',
    `update_time`          datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`              bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`            bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_app_key` (`app_key`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '支付应用';

-- ----------------------------
-- 支付渠道
-- ----------------------------
CREATE TABLE IF NOT EXISTS `pay_channel` (
    `id`          bigint        NOT NULL AUTO_INCREMENT COMMENT '渠道编号',
    `code`        varchar(32)   NOT NULL COMMENT '渠道编码',
    `status`      tinyint       NOT NULL COMMENT '开启状态',
    `remark`      varchar(255)           DEFAULT NULL COMMENT '备注',
    `fee_rate`    double        NOT NULL DEFAULT 0 COMMENT '渠道费率，单位：百分比',
    `app_id`      bigint        NOT NULL COMMENT '应用编号',
    `config`      varchar(10240) NOT NULL COMMENT '支付渠道配置',
    `creator`     varchar(64)            DEFAULT '' COMMENT '创建者',
    `create_time` datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`     varchar(64)            DEFAULT '' COMMENT '更新者',
    `update_time` datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`   bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_app_id` (`app_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '支付渠道';

-- ----------------------------
-- 支付订单
-- ----------------------------
CREATE TABLE IF NOT EXISTS `pay_order` (
    `id`                 bigint        NOT NULL AUTO_INCREMENT COMMENT '订单编号',
    `app_id`             bigint        NOT NULL COMMENT '应用编号',
    `channel_id`         bigint                 DEFAULT NULL COMMENT '渠道编号',
    `channel_code`       varchar(32)            DEFAULT NULL COMMENT '渠道编码',
    `user_id`            bigint                 DEFAULT NULL COMMENT '用户编号',
    `user_type`          tinyint                DEFAULT NULL COMMENT '用户类型',
    `merchant_order_id`  varchar(64)   NOT NULL COMMENT '商户订单编号',
    `subject`            varchar(32)   NOT NULL COMMENT '商品标题',
    `body`               varchar(128)  NOT NULL COMMENT '商品描述信息',
    `notify_url`         varchar(1024) NOT NULL COMMENT '异步通知地址',
    `price`              int           NOT NULL COMMENT '支付金额，单位：分',
    `channel_fee_rate`   double                 DEFAULT 0 COMMENT '渠道手续费，单位：百分比',
    `channel_fee_price`  int                    DEFAULT 0 COMMENT '渠道手续金额，单位：分',
    `status`             tinyint       NOT NULL COMMENT '支付状态',
    `user_ip`            varchar(50)   NOT NULL COMMENT '用户 IP',
    `expire_time`        datetime      NOT NULL COMMENT '订单失效时间',
    `success_time`       datetime               DEFAULT NULL COMMENT '订单支付成功时间',
    `extension_id`       bigint                 DEFAULT NULL COMMENT '支付成功的订单拓展单编号',
    `no`                 varchar(64)            DEFAULT NULL COMMENT '支付成功的外部订单号',
    `refund_price`       int           NOT NULL DEFAULT 0 COMMENT '退款总金额，单位：分',
    `channel_user_id`    varchar(255)           DEFAULT NULL COMMENT '渠道用户编号',
    `channel_order_no`   varchar(64)            DEFAULT NULL COMMENT '渠道订单号',
    `creator`            varchar(64)            DEFAULT '' COMMENT '创建者',
    `create_time`        datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`            varchar(64)            DEFAULT '' COMMENT '更新者',
    `update_time`        datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`            bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`          bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_app_merchant_order_id` (`app_id`, `merchant_order_id`),
    KEY `idx_no` (`no`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '支付订单';

-- ----------------------------
-- 支付订单拓展
-- ----------------------------
CREATE TABLE IF NOT EXISTS `pay_order_extension` (
    `id`                   bigint       NOT NULL AUTO_INCREMENT COMMENT '订单拓展编号',
    `no`                   varchar(64)  NOT NULL COMMENT '外部订单号',
    `order_id`             bigint       NOT NULL COMMENT '订单编号',
    `channel_id`           bigint       NOT NULL COMMENT '渠道编号',
    `channel_code`         varchar(32)  NOT NULL COMMENT '渠道编码',
    `user_ip`              varchar(50)           DEFAULT NULL COMMENT '用户 IP',
    `status`               tinyint      NOT NULL COMMENT '支付状态',
    `channel_extras`       varchar(1024)         DEFAULT NULL COMMENT '支付渠道的额外参数',
    `channel_error_code`   varchar(64)           DEFAULT NULL COMMENT '调用渠道的错误码',
    `channel_error_msg`    varchar(256)          DEFAULT NULL COMMENT '调用渠道的错误提示',
    `channel_notify_data`  varchar(4096)         DEFAULT NULL COMMENT '支付渠道的通知内容',
    `creator`              varchar(64)           DEFAULT '' COMMENT '创建者',
    `create_time`          datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`              varchar(64)           DEFAULT '' COMMENT '更新者',
    `update_time`          datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`              bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`            bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_no` (`no`),
    KEY `idx_order_id` (`order_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '支付订单拓展';

-- ----------------------------
-- 退款订单
-- ----------------------------
CREATE TABLE IF NOT EXISTS `pay_refund` (
    `id`                   bigint        NOT NULL AUTO_INCREMENT COMMENT '退款单编号',
    `no`                   varchar(64)   NOT NULL COMMENT '外部退款号',
    `app_id`               bigint        NOT NULL COMMENT '应用编号',
    `channel_id`           bigint        NOT NULL COMMENT '渠道编号',
    `channel_code`         varchar(32)   NOT NULL COMMENT '渠道编码',
    `order_id`             bigint        NOT NULL COMMENT '订单编号',
    `order_no`             varchar(64)   NOT NULL COMMENT '支付订单编号',
    `user_id`              bigint                 DEFAULT NULL COMMENT '用户编号',
    `user_type`            tinyint                DEFAULT NULL COMMENT '用户类型',
    `merchant_order_id`    varchar(64)   NOT NULL COMMENT '商户订单编号',
    `merchant_refund_id`   varchar(64)   NOT NULL COMMENT '商户退款订单号',
    `notify_url`           varchar(1024) NOT NULL COMMENT '异步通知地址',
    `status`               tinyint       NOT NULL COMMENT '退款状态',
    `pay_price`            int           NOT NULL COMMENT '支付金额，单位：分',
    `refund_price`         int           NOT NULL COMMENT '退款金额，单位：分',
    `reason`               varchar(256)  NOT NULL COMMENT '退款原因',
    `user_ip`              varchar(50)            DEFAULT NULL COMMENT '用户 IP',
    `channel_order_no`     varchar(64)   NOT NULL COMMENT '渠道订单号',
    `channel_refund_no`    varchar(64)            DEFAULT NULL COMMENT '渠道退款单号',
    `success_time`         datetime               DEFAULT NULL COMMENT '退款成功时间',
    `channel_error_code`   varchar(128)           DEFAULT NULL COMMENT '调用渠道的错误码',
    `channel_error_msg`    varchar(256)           DEFAULT NULL COMMENT '调用渠道的错误提示',
    `channel_notify_data`  varchar(4096)          DEFAULT NULL COMMENT '支付渠道的通知内容',
    `creator`              varchar(64)            DEFAULT '' COMMENT '创建者',
    `create_time`          datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`              varchar(64)            DEFAULT '' COMMENT '更新者',
    `update_time`          datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`              bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`            bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_no` (`no`),
    KEY `idx_app_merchant_refund_id` (`app_id`, `merchant_refund_id`),
    KEY `idx_order_id` (`order_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '退款订单';

-- ----------------------------
-- 支付通知任务
-- ----------------------------
CREATE TABLE IF NOT EXISTS `pay_notify_task` (
    `id`                    bigint        NOT NULL AUTO_INCREMENT COMMENT '通知任务编号',
    `app_id`                bigint        NOT NULL COMMENT '应用编号',
    `type`                  tinyint       NOT NULL COMMENT '通知类型',
    `data_id`               bigint        NOT NULL COMMENT '数据编号',
    `merchant_order_id`     varchar(64)            DEFAULT NULL COMMENT '商户订单编号',
    `merchant_refund_id`    varchar(64)            DEFAULT NULL COMMENT '商户退款编号',
    `merchant_transfer_id`  varchar(64)            DEFAULT NULL COMMENT '商户转账编号',
    `status`                tinyint       NOT NULL COMMENT '通知状态',
    `next_notify_time`      datetime               DEFAULT NULL COMMENT '下一次通知时间',
    `last_execute_time`     datetime               DEFAULT NULL COMMENT '最后一次执行时间',
    `notify_times`          int           NOT NULL COMMENT '当前通知次数',
    `max_notify_times`      int           NOT NULL COMMENT '最大可通知次数',
    `notify_url`            varchar(1024) NOT NULL COMMENT '通知地址',
    `creator`               varchar(64)            DEFAULT '' COMMENT '创建者',
    `create_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`               varchar(64)            DEFAULT '' COMMENT '更新者',
    `update_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`               bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`             bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_status_next_notify_time` (`status`, `next_notify_time`),
    KEY `idx_app_id` (`app_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '支付通知任务';

-- ----------------------------
-- 支付通知日志
-- ----------------------------
CREATE TABLE IF NOT EXISTS `pay_notify_log` (
    `id`           bigint        NOT NULL AUTO_INCREMENT COMMENT '日志编号',
    `task_id`      bigint        NOT NULL COMMENT '通知任务编号',
    `notify_times` int           NOT NULL COMMENT '第几次被通知',
    `response`     varchar(2048) NOT NULL COMMENT 'HTTP 响应结果',
    `status`       tinyint       NOT NULL COMMENT '通知状态',
    `creator`      varchar(64)            DEFAULT '' COMMENT '创建者',
    `create_time`  datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`      varchar(64)            DEFAULT '' COMMENT '更新者',
    `update_time`  datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`      bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`    bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_task_id` (`task_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '支付通知日志';

-- ----------------------------
-- 转账单
-- ----------------------------
CREATE TABLE IF NOT EXISTS `pay_transfer` (
    `id`                    bigint        NOT NULL AUTO_INCREMENT COMMENT '编号',
    `no`                    varchar(64)   NOT NULL COMMENT '转账单号',
    `app_id`                bigint        NOT NULL COMMENT '应用编号',
    `channel_id`            bigint        NOT NULL COMMENT '转账渠道编号',
    `channel_code`          varchar(32)   NOT NULL COMMENT '转账渠道编码',
    `user_id`               bigint                 DEFAULT NULL COMMENT '用户编号',
    `user_type`             tinyint                DEFAULT NULL COMMENT '用户类型',
    `merchant_transfer_id`  varchar(64)   NOT NULL COMMENT '商户转账单编号',
    `subject`               varchar(256)  NOT NULL COMMENT '转账标题',
    `price`                 int           NOT NULL COMMENT '转账金额，单位：分',
    `user_account`          varchar(256)  NOT NULL COMMENT '收款人账号',
    `user_name`             varchar(64)            DEFAULT NULL COMMENT '收款人姓名',
    `status`                tinyint       NOT NULL COMMENT '转账状态',
    `success_time`          datetime               DEFAULT NULL COMMENT '转账成功时间',
    `notify_url`            varchar(1024)          DEFAULT NULL COMMENT '异步通知地址',
    `user_ip`               varchar(50)            DEFAULT NULL COMMENT '用户 IP',
    `channel_extras`        varchar(1024)          DEFAULT NULL COMMENT '渠道的额外参数',
    `channel_transfer_no`   varchar(64)            DEFAULT NULL COMMENT '渠道转账单号',
    `channel_error_code`    varchar(128)           DEFAULT NULL COMMENT '调用渠道的错误码',
    `channel_error_msg`     varchar(256)           DEFAULT NULL COMMENT '调用渠道的错误提示',
    `channel_notify_data`   varchar(4096)          DEFAULT NULL COMMENT '渠道的通知内容',
    `channel_package_info`  varchar(1024)          DEFAULT NULL COMMENT '渠道 package 信息',
    `creator`               varchar(64)            DEFAULT '' COMMENT '创建者',
    `create_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`               varchar(64)            DEFAULT '' COMMENT '更新者',
    `update_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`               bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`             bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_no` (`no`),
    KEY `idx_app_merchant_transfer_id` (`app_id`, `merchant_transfer_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '转账单';

-- ----------------------------
-- 会员钱包
-- ----------------------------
CREATE TABLE IF NOT EXISTS `pay_wallet` (
    `id`             bigint   NOT NULL AUTO_INCREMENT COMMENT '编号',
    `user_id`        bigint   NOT NULL COMMENT '用户编号',
    `user_type`      tinyint  NOT NULL COMMENT '用户类型',
    `balance`        int      NOT NULL DEFAULT 0 COMMENT '余额，单位：分',
    `freeze_price`   int      NOT NULL DEFAULT 0 COMMENT '冻结金额，单位：分',
    `total_expense`  int      NOT NULL DEFAULT 0 COMMENT '累计支出，单位：分',
    `total_recharge` int      NOT NULL DEFAULT 0 COMMENT '累计充值，单位：分',
    `creator`        varchar(64)       DEFAULT '' COMMENT '创建者',
    `create_time`    datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`        varchar(64)       DEFAULT '' COMMENT '更新者',
    `update_time`    datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`        bit(1)   NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`      bigint   NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id_type` (`user_id`, `user_type`, `deleted`, `tenant_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '会员钱包';

-- ----------------------------
-- 会员钱包流水
-- ----------------------------
CREATE TABLE IF NOT EXISTS `pay_wallet_transaction` (
    `id`          bigint      NOT NULL AUTO_INCREMENT COMMENT '编号',
    `no`          varchar(64) NOT NULL COMMENT '流水号',
    `wallet_id`   bigint      NOT NULL COMMENT '钱包编号',
    `biz_type`    tinyint     NOT NULL COMMENT '关联业务分类',
    `biz_id`      varchar(64) NOT NULL COMMENT '关联业务编号',
    `title`       varchar(128) NOT NULL COMMENT '流水说明',
    `price`       int         NOT NULL COMMENT '交易金额，单位：分',
    `balance`     int         NOT NULL COMMENT '交易后余额，单位：分',
    `creator`     varchar(64)          DEFAULT '' COMMENT '创建者',
    `create_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`     varchar(64)          DEFAULT '' COMMENT '更新者',
    `update_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     bit(1)      NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`   bigint      NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_no` (`no`),
    KEY `idx_wallet_id` (`wallet_id`),
    KEY `idx_biz` (`biz_id`, `biz_type`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '会员钱包流水';

-- ----------------------------
-- 会员钱包充值
-- ----------------------------
CREATE TABLE IF NOT EXISTS `pay_wallet_recharge` (
    `id`                  bigint      NOT NULL AUTO_INCREMENT COMMENT '编号',
    `wallet_id`           bigint      NOT NULL COMMENT '钱包编号',
    `total_price`         int         NOT NULL COMMENT '用户实际到账余额',
    `pay_price`           int         NOT NULL COMMENT '实际支付金额',
    `bonus_price`         int         NOT NULL DEFAULT 0 COMMENT '钱包赠送金额',
    `package_id`          bigint               DEFAULT NULL COMMENT '充值套餐编号',
    `pay_status`          bit(1)      NOT NULL DEFAULT b'0' COMMENT '是否已支付',
    `pay_order_id`        bigint               DEFAULT NULL COMMENT '支付订单编号',
    `pay_channel_code`    varchar(32)          DEFAULT NULL COMMENT '支付成功的支付渠道',
    `pay_time`            datetime             DEFAULT NULL COMMENT '订单支付时间',
    `pay_refund_id`       bigint               DEFAULT NULL COMMENT '支付退款单编号',
    `refund_total_price`  int         NOT NULL DEFAULT 0 COMMENT '退款金额，包含赠送金额',
    `refund_pay_price`    int         NOT NULL DEFAULT 0 COMMENT '退款支付金额',
    `refund_bonus_price`  int         NOT NULL DEFAULT 0 COMMENT '退款钱包赠送金额',
    `refund_time`         datetime             DEFAULT NULL COMMENT '退款时间',
    `refund_status`       tinyint     NOT NULL DEFAULT 0 COMMENT '退款状态',
    `creator`             varchar(64)          DEFAULT '' COMMENT '创建者',
    `create_time`         datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`             varchar(64)          DEFAULT '' COMMENT '更新者',
    `update_time`         datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`             bit(1)      NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`           bigint      NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_wallet_id` (`wallet_id`),
    KEY `idx_pay_order_id` (`pay_order_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '会员钱包充值';

-- ----------------------------
-- 会员钱包充值套餐
-- ----------------------------
CREATE TABLE IF NOT EXISTS `pay_wallet_recharge_package` (
    `id`          bigint      NOT NULL AUTO_INCREMENT COMMENT '编号',
    `name`        varchar(64) NOT NULL COMMENT '套餐名',
    `pay_price`   int         NOT NULL COMMENT '支付金额',
    `bonus_price` int         NOT NULL COMMENT '赠送金额',
    `status`      tinyint     NOT NULL COMMENT '状态',
    `creator`     varchar(64)          DEFAULT '' COMMENT '创建者',
    `create_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`     varchar(64)          DEFAULT '' COMMENT '更新者',
    `update_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     bit(1)      NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`   bigint      NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_name` (`name`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '会员钱包充值套餐';

-- ----------------------------
-- 示例订单（演示支付/退款接入）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `pay_demo_order` (
    `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '订单编号',
    `user_id`          bigint       NOT NULL COMMENT '用户编号',
    `spu_id`           bigint       NOT NULL COMMENT '商品编号',
    `spu_name`         varchar(255) NOT NULL COMMENT '商品名称',
    `price`            int          NOT NULL COMMENT '价格，单位：分',
    `pay_status`       bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否支付',
    `pay_order_id`     bigint                DEFAULT NULL COMMENT '支付订单编号',
    `pay_time`         datetime              DEFAULT NULL COMMENT '付款时间',
    `pay_channel_code` varchar(32)           DEFAULT NULL COMMENT '支付渠道',
    `pay_refund_id`    bigint                DEFAULT NULL COMMENT '支付退款单号',
    `refund_price`     int                   DEFAULT NULL COMMENT '退款金额，单位：分',
    `refund_time`      datetime              DEFAULT NULL COMMENT '退款完成时间',
    `creator`          varchar(64)           DEFAULT '' COMMENT '创建者',
    `create_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`          varchar(64)           DEFAULT '' COMMENT '更新者',
    `update_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`          bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`        bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_pay_order_id` (`pay_order_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '示例订单';

-- ----------------------------
-- 示例提现单（演示转账接入）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `pay_demo_withdraw` (
    `id`                     bigint       NOT NULL AUTO_INCREMENT COMMENT '提现单编号',
    `subject`                varchar(255) NOT NULL COMMENT '提现标题',
    `price`                  int          NOT NULL COMMENT '提现金额，单位：分',
    `user_account`           varchar(256) NOT NULL COMMENT '收款人账号',
    `user_name`              varchar(64)           DEFAULT NULL COMMENT '收款人姓名',
    `type`                   tinyint      NOT NULL COMMENT '提现方式',
    `status`                 tinyint      NOT NULL COMMENT '提现状态',
    `pay_transfer_id`        bigint                DEFAULT NULL COMMENT '转账单编号',
    `transfer_channel_code`  varchar(32)           DEFAULT NULL COMMENT '转账渠道',
    `transfer_time`          datetime              DEFAULT NULL COMMENT '转账成功时间',
    `transfer_error_msg`     varchar(4096)         DEFAULT NULL COMMENT '转账错误提示',
    `creator`                varchar(64)           DEFAULT '' COMMENT '创建者',
    `create_time`            datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`                varchar(64)           DEFAULT '' COMMENT '更新者',
    `update_time`            datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`                bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`              bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_pay_transfer_id` (`pay_transfer_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '示例提现单';
