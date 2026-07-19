-- ----------------------------
-- IoT 物联网模块建表脚本（缺失表补全）
-- 共 15 张表
-- 说明：h2-test-sql=由模块测试 SQL 转换；do-generated=由 DO 类字段推断生成
-- ----------------------------

-- ----------------------------
-- iot_alert_config (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `iot_alert_config` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '配置编号',
    `name` varchar(255) NULL COMMENT '配置名称',
    `description` varchar(255) NULL COMMENT '配置描述',
    `level` int NULL COMMENT '配置状态',
    `status` tinyint NULL COMMENT '配置状态',
    `scene_rule_ids` varchar(2000) NULL COMMENT '关联的场景联动规则编号数组',
    `receive_user_ids` varchar(2000) NULL COMMENT '接收的用户编号数组',
    `receive_types` varchar(2000) NULL COMMENT '接收的类型数组',
    `sms_template_code` varchar(255) NULL COMMENT '短信模板编号',
    `mail_template_code` varchar(255) NULL COMMENT '邮件模板编号',
    `notify_template_code` varchar(255) NULL COMMENT '站内信模板编号',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'IoT 告警配置';

-- ----------------------------
-- iot_alert_record (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `iot_alert_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录编号',
    `config_id` bigint NULL COMMENT '告警名称',
    `config_name` varchar(255) NULL COMMENT '告警名称',
    `config_level` int NULL COMMENT '告警级别',
    `scene_rule_id` bigint NULL COMMENT '场景规则编号',
    `product_id` bigint NULL COMMENT '产品编号',
    `device_id` bigint NULL COMMENT '设备编号',
    `device_message` varchar(2000) NULL COMMENT '触发的设备消息',
    `process_status` bit(1) NULL COMMENT '是否处理',
    `process_remark` varchar(255) NULL COMMENT '处理结果（备注）',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'IoT 告警记录';

-- ----------------------------
-- iot_data_rule (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `iot_data_rule` (
    `id` bigint NULL COMMENT '数据流转规格编号',
    `name` varchar(255) NULL COMMENT '数据流转规格名称',
    `description` varchar(255) NULL COMMENT '数据流转规格描述',
    `status` tinyint NULL COMMENT '数据流转规格状态',
    `source_configs` varchar(2000) NULL COMMENT '数据源配置数组',
    `sink_ids` varchar(2000) NULL COMMENT '数据目的编号数组',
    `method` varchar(255) NULL COMMENT '消息方法',
    `product_id` bigint NULL COMMENT '产品编号',
    `device_id` bigint NULL COMMENT '设备编号',
    `identifier` varchar(255) NULL COMMENT '标识符',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'IoT 数据流转规则';

-- ----------------------------
-- iot_data_sink (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `iot_data_sink` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '数据流转目的编号',
    `name` varchar(255) NULL COMMENT '数据流转目的名称',
    `description` varchar(255) NULL COMMENT '数据流转目的描述',
    `status` tinyint NULL COMMENT '数据流转目的状态',
    `type` tinyint NULL COMMENT '数据流转目的类型',
    `config` varchar(2000) NULL COMMENT '数据流转目的配置',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'IoT 数据流转目的';

-- ----------------------------
-- iot_device (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `iot_device` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '设备 ID，主键，自增',
    `device_name` varchar(255) NULL COMMENT '设备名称，在产品内唯一，用于标识设备',
    `nickname` varchar(255) NULL COMMENT '设备备注名称',
    `serial_number` varchar(255) NULL COMMENT '设备序列号',
    `pic_url` varchar(1024) NULL COMMENT '设备图片',
    `group_ids` varchar(2000) NULL COMMENT '设备分组编号集合',
    `product_id` bigint NULL COMMENT '产品编号',
    `product_key` varchar(255) NULL COMMENT '产品标识',
    `device_type` tinyint NULL COMMENT '设备类型',
    `gateway_id` bigint NULL COMMENT '网关设备编号',
    `state` int NULL COMMENT '设备状态',
    `online_time` datetime NULL COMMENT '最后上线时间',
    `offline_time` datetime NULL COMMENT '最后离线时间',
    `active_time` datetime NULL COMMENT '设备激活时间',
    `firmware_id` bigint NULL COMMENT '固件编号',
    `device_secret` varchar(255) NULL COMMENT '设备密钥，用于设备认证',
    `latitude` decimal(24,6) NULL COMMENT '设备位置的纬度',
    `longitude` decimal(24,6) NULL COMMENT '设备位置的经度',
    `config` varchar(255) NULL COMMENT '设备配置',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'IoT 设备';

-- ----------------------------
-- iot_device_group (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `iot_device_group` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分组 ID',
    `name` varchar(255) NULL COMMENT '分组名字',
    `status` tinyint NULL COMMENT '分组状态',
    `description` varchar(255) NULL COMMENT '分组描述',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'IoT 设备分组';

-- ----------------------------
-- iot_device_modbus_config (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `iot_device_modbus_config` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    `product_id` bigint NULL COMMENT '产品编号',
    `device_id` bigint NULL COMMENT '设备编号',
    `ip` varchar(255) NULL COMMENT 'Modbus 服务器 IP 地址',
    `port` int NULL COMMENT 'Modbus 服务器端口',
    `slave_id` int NULL COMMENT '从站地址',
    `timeout` int NULL COMMENT '连接超时时间，单位：毫秒',
    `retry_interval` int NULL COMMENT '重试间隔，单位：毫秒',
    `mode` int NULL COMMENT '模式',
    `frame_format` int NULL COMMENT '数据帧格式',
    `status` tinyint NULL COMMENT '状态',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'IoT 设备 Modbus 连接配置';

-- ----------------------------
-- iot_device_modbus_point (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `iot_device_modbus_point` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    `device_id` bigint NULL COMMENT '设备编号',
    `thing_model_id` bigint NULL COMMENT '物模型属性编号',
    `identifier` varchar(255) NULL COMMENT '属性标识符',
    `name` varchar(255) NULL COMMENT '属性名称',
    `function_code` int NULL COMMENT 'Modbus 功能码',
    `register_address` int NULL COMMENT '寄存器起始地址',
    `register_count` int NULL COMMENT '寄存器数量',
    `byte_order` varchar(255) NULL COMMENT '字节序',
    `raw_data_type` varchar(255) NULL COMMENT '原始数据类型',
    `scale` decimal(24,6) NULL COMMENT '缩放因子',
    `poll_interval` int NULL COMMENT '轮询间隔（毫秒）',
    `status` tinyint NULL COMMENT '状态',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'IoT 设备 Modbus 点位配置';

-- ----------------------------
-- iot_ota_firmware (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `iot_ota_firmware` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '固件编号',
    `name` varchar(255) NULL COMMENT '固件名称',
    `description` varchar(255) NULL COMMENT '固件描述',
    `version` varchar(255) NULL COMMENT '版本号',
    `product_id` bigint NULL COMMENT '产品编号',
    `file_url` varchar(1024) NULL COMMENT '固件文件 URL',
    `file_size` bigint NULL COMMENT '固件文件大小',
    `file_digest_algorithm` varchar(255) NULL COMMENT '固件文件签名算法',
    `file_digest_value` varchar(255) NULL COMMENT '固件文件签名结果',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'IoT OTA 固件';

-- ----------------------------
-- iot_ota_task (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `iot_ota_task` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务编号',
    `name` varchar(255) NULL COMMENT '任务名称',
    `description` varchar(255) NULL COMMENT '任务描述',
    `firmware_id` bigint NULL COMMENT '固件编号',
    `status` tinyint NULL COMMENT '任务状态',
    `device_scope` int NULL COMMENT '设备升级范围',
    `device_total_count` int NULL COMMENT '设备总数数量',
    `device_success_count` int NULL COMMENT '设备成功数量',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'IoT OTA 升级任务';

-- ----------------------------
-- iot_ota_task_record (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `iot_ota_task_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '升级记录编号',
    `firmware_id` bigint NULL COMMENT '固件编号',
    `task_id` bigint NULL COMMENT '任务编号',
    `device_id` bigint NULL COMMENT '设备编号',
    `from_firmware_id` bigint NULL COMMENT '来源的固件编号',
    `status` tinyint NULL COMMENT '升级状态',
    `progress` int NULL COMMENT '升级进度，百分比',
    `description` varchar(255) NULL COMMENT '升级进度描述',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'IoT OTA 升级任务记录';

-- ----------------------------
-- iot_product (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `iot_product` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '产品 ID',
    `name` varchar(255) NULL COMMENT '产品名称',
    `product_key` varchar(255) NULL COMMENT '产品标识',
    `product_secret` varchar(255) NULL COMMENT '产品密钥，用于一型一密动态注册',
    `register_enabled` bit(1) NULL COMMENT '是否开启动态注册',
    `category_id` bigint NULL COMMENT '产品分类编号',
    `icon` varchar(255) NULL COMMENT '产品图标',
    `pic_url` varchar(1024) NULL COMMENT '产品图片',
    `description` varchar(255) NULL COMMENT '产品描述',
    `status` tinyint NULL COMMENT '产品状态',
    `device_type` tinyint NULL COMMENT '设备类型',
    `net_type` tinyint NULL COMMENT '联网方式',
    `protocol_type` varchar(255) NULL COMMENT '协议类型',
    `serialize_type` varchar(255) NULL COMMENT '序列化类型',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'IoT 产品';

-- ----------------------------
-- iot_product_category (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `iot_product_category` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类 ID',
    `name` varchar(255) NULL COMMENT '分类名字',
    `sort` int NULL COMMENT '分类排序',
    `status` tinyint NULL COMMENT '分类状态',
    `description` varchar(255) NULL COMMENT '分类描述',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'IoT 产品分类';

-- ----------------------------
-- iot_scene_rule (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `iot_scene_rule` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '场景联动编号',
    `name` varchar(255) NULL COMMENT '场景联动名称',
    `description` varchar(255) NULL COMMENT '场景联动描述',
    `status` tinyint NULL COMMENT '场景联动状态',
    `last_trigger_time` datetime NULL COMMENT '最后触发时间',
    `triggers` varchar(2000) NULL COMMENT '场景定义配置',
    `actions` varchar(2000) NULL COMMENT '场景动作配置',
    `type` tinyint NULL COMMENT '场景事件类型',
    `product_id` bigint NULL COMMENT '产品编号',
    `device_id` bigint NULL COMMENT '设备编号',
    `identifier` varchar(255) NULL COMMENT '物模型标识符',
    `operator` varchar(255) NULL COMMENT '操作符',
    `value` varchar(255) NULL COMMENT '参数（属性值、在线状态）',
    `cron_expression` varchar(255) NULL COMMENT 'CRON 表达式',
    `condition_groups` varchar(2000) NULL COMMENT '触发条件分组（状态条件分组）的数组',
    `type` tinyint NULL COMMENT '触发条件类型',
    `product_id` bigint NULL COMMENT '产品编号',
    `device_id` bigint NULL COMMENT '设备编号',
    `identifier` varchar(255) NULL COMMENT '标识符（属性）',
    `operator` varchar(255) NULL COMMENT '操作符',
    `param` varchar(255) NULL COMMENT '参数',
    `type` tinyint NULL COMMENT '执行类型',
    `product_id` bigint NULL COMMENT '产品编号',
    `device_id` bigint NULL COMMENT '设备编号',
    `identifier` varchar(255) NULL COMMENT '标识符（服务）',
    `params` varchar(255) NULL COMMENT '请求参数',
    `alert_config_id` bigint NULL COMMENT '告警配置编号',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'IoT 场景联动规则';

-- ----------------------------
-- iot_thing_model (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `iot_thing_model` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '物模型功能编号',
    `identifier` varchar(255) NULL COMMENT '功能标识',
    `name` varchar(255) NULL COMMENT '功能名称',
    `description` varchar(255) NULL COMMENT '功能描述',
    `product_id` bigint NULL COMMENT '产品标识',
    `product_key` varchar(255) NULL COMMENT '产品标识',
    `type` tinyint NULL COMMENT '功能类型',
    `property` varchar(2000) NULL COMMENT '属性',
    `event` varchar(2000) NULL COMMENT '事件',
    `service` varchar(2000) NULL COMMENT '服务',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'IoT 产品物模型功能';
