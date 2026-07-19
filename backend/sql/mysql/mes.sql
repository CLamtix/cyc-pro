-- ----------------------------
-- MES 制造执行模块建表脚本（缺失表补全）
-- 共 133 张表
-- 说明：h2-test-sql=由模块测试 SQL 转换；do-generated=由 DO 类字段推断生成
-- ----------------------------

-- ----------------------------
-- mes_cal_holiday (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_cal_holiday` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `day` datetime NULL COMMENT '日期',
    `type` tinyint NULL COMMENT '日期类型',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 假期设置';

-- ----------------------------
-- mes_cal_plan (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_cal_plan` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(64) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `calendar_type` tinyint DEFAULT NULL,
    `start_date` datetime DEFAULT NULL,
    `end_date` datetime DEFAULT NULL,
    `shift_type` tinyint DEFAULT NULL,
    `shift_method` tinyint DEFAULT NULL,
    `shift_count` int DEFAULT NULL,
    `status` tinyint DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_cal_plan';

-- ----------------------------
-- mes_cal_plan_shift (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_cal_plan_shift` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `plan_id` bigint DEFAULT NULL,
    `sort` int DEFAULT NULL,
    `name` varchar(64) DEFAULT NULL,
    `start_time` varchar(10) DEFAULT NULL,
    `end_time` varchar(10) DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_cal_plan_shift';

-- ----------------------------
-- mes_cal_plan_team (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_cal_plan_team` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `plan_id` bigint DEFAULT NULL,
    `team_id` bigint DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_cal_plan_team';

-- ----------------------------
-- mes_cal_team (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_cal_team` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '班组编号',
    `code` varchar(64) NULL COMMENT '班组编码',
    `name` varchar(255) NULL COMMENT '班组名称',
    `calendar_type` tinyint NULL COMMENT '班组类型',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 班组';

-- ----------------------------
-- mes_cal_team_member (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_cal_team_member` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '班组成员编号',
    `team_id` bigint NULL COMMENT '班组编号',
    `user_id` bigint NULL COMMENT '用户编号',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 班组成员';

-- ----------------------------
-- mes_cal_team_shift (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_cal_team_shift` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `plan_id` bigint DEFAULT NULL,
    `team_id` bigint DEFAULT NULL,
    `shift_id` bigint DEFAULT NULL,
    `day` datetime DEFAULT NULL,
    `sort` int DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_cal_team_shift';

-- ----------------------------
-- mes_dv_check_plan (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_dv_check_plan` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '方案编码',
    `name` varchar(255) NULL COMMENT '方案名称',
    `type` tinyint NULL COMMENT '方案类型',
    `start_date` datetime NULL COMMENT '开始日期',
    `end_date` datetime NULL COMMENT '结束日期',
    `cycle_type` tinyint NULL COMMENT '周期类型',
    `cycle_count` int NULL COMMENT '周期数量',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 点检保养方案';

-- ----------------------------
-- mes_dv_check_plan_machinery (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_dv_check_plan_machinery` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `plan_id` bigint NULL COMMENT '方案编号',
    `machinery_id` bigint NULL COMMENT '设备编号',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 点检保养方案设备';

-- ----------------------------
-- mes_dv_check_plan_subject (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_dv_check_plan_subject` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `plan_id` bigint NULL COMMENT '方案编号',
    `subject_id` bigint NULL COMMENT '项目编号',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 点检保养方案项目';

-- ----------------------------
-- mes_dv_check_record (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_dv_check_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `plan_id` bigint NULL COMMENT '点检计划编号',
    `machinery_id` bigint NULL COMMENT '设备编号',
    `check_time` datetime NULL COMMENT '点检时间',
    `user_id` bigint NULL COMMENT '点检人编号',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 设备点检记录';

-- ----------------------------
-- mes_dv_check_record_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_dv_check_record_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `record_id` bigint NULL COMMENT '点检记录编号',
    `subject_id` bigint NULL COMMENT '点检项目编号',
    `check_status` tinyint NULL COMMENT '点检结果',
    `check_result` varchar(255) NULL COMMENT '异常描述',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 设备点检记录明细';

-- ----------------------------
-- mes_dv_machinery (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_dv_machinery` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '设备编码',
    `name` varchar(255) NULL COMMENT '设备名称',
    `brand` varchar(255) NULL COMMENT '品牌',
    `specification` varchar(255) NULL COMMENT '规格型号',
    `machinery_type_id` bigint NULL COMMENT '设备类型编号',
    `workshop_id` bigint NULL COMMENT '所属车间编号',
    `status` tinyint NULL COMMENT '设备状态',
    `last_mainten_time` datetime NULL COMMENT '最近保养时间',
    `last_check_time` datetime NULL COMMENT '最近点检时间',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 设备台账';

-- ----------------------------
-- mes_dv_machinery_type (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_dv_machinery_type` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '类型编码',
    `name` varchar(255) NULL COMMENT '类型名称',
    `parent_id` bigint NULL COMMENT '父类型编号',
    `status` tinyint NULL COMMENT '状态',
    `sort` int NULL COMMENT '显示排序',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 设备类型';

-- ----------------------------
-- mes_dv_mainten_record (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_dv_mainten_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `plan_id` bigint NULL COMMENT '计划编号',
    `machinery_id` bigint NULL COMMENT '设备编号',
    `mainten_time` datetime NULL COMMENT '保养时间',
    `user_id` bigint NULL COMMENT '用户编号',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 设备保养记录';

-- ----------------------------
-- mes_dv_mainten_record_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_dv_mainten_record_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `record_id` bigint NULL COMMENT '保养记录编号',
    `subject_id` bigint NULL COMMENT '项目编号',
    `status` tinyint NULL COMMENT '保养结果',
    `result` varchar(255) NULL COMMENT '异常描述',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 设备保养记录明细';

-- ----------------------------
-- mes_dv_repair (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_dv_repair` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '维修工单编码',
    `name` varchar(255) NULL COMMENT '维修工单名称',
    `machinery_id` bigint NULL COMMENT '设备编号',
    `require_date` datetime NULL COMMENT '报修日期',
    `finish_date` datetime NULL COMMENT '维修完成日期',
    `confirm_date` datetime NULL COMMENT '验收日期',
    `result` int NULL COMMENT '维修结果',
    `accepted_user_id` bigint NULL COMMENT '维修人用户编号',
    `confirm_user_id` bigint NULL COMMENT '验收人用户编号',
    `source_doc_type` tinyint NULL COMMENT '来源单据类型',
    `source_doc_id` bigint NULL COMMENT '来源单据编号',
    `source_doc_code` varchar(255) NULL COMMENT '来源单据编码',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 维修工单';

-- ----------------------------
-- mes_dv_repair_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_dv_repair_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `repair_id` bigint NULL COMMENT '维修工单编号',
    `subject_id` bigint NULL COMMENT '点检保养项目编号',
    `malfunction` varchar(255) NULL COMMENT '故障描述',
    `malfunction_url` varchar(1024) NULL COMMENT '故障图片 URL',
    `description` varchar(255) NULL COMMENT '维修描述',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 维修工单行';

-- ----------------------------
-- mes_dv_subject (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_dv_subject` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '项目编码',
    `name` varchar(255) NULL COMMENT '项目名称',
    `type` tinyint NULL COMMENT '项目类型',
    `content` varchar(2000) NULL COMMENT '项目内容',
    `standard` varchar(255) NULL COMMENT '标准',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 点检保养项目';

-- ----------------------------
-- mes_md_auto_code_part (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_auto_code_part` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `rule_id` bigint NOT NULL,
    `sort` int NOT NULL,
    `type` tinyint NOT NULL,
    `length` int NOT NULL,
    `date_format` varchar(20) DEFAULT NULL,
    `fix_character` varchar(64) DEFAULT NULL,
    `serial_start_no` int DEFAULT NULL,
    `serial_step` int DEFAULT NULL,
    `cycle_flag` bit(1) DEFAULT FALSE,
    `cycle_method` tinyint DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_md_auto_code_part';

-- ----------------------------
-- mes_md_auto_code_record (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_auto_code_record` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `rule_id` bigint NOT NULL,
    `result` varchar(64) DEFAULT NULL,
    `serial_no` bigint DEFAULT NULL,
    `input_char` varchar(64) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_md_auto_code_record';

-- ----------------------------
-- mes_md_auto_code_rule (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_auto_code_rule` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(64) NOT NULL,
    `name` varchar(64) NOT NULL,
    `description` varchar(255) DEFAULT NULL,
    `max_length` int DEFAULT NULL,
    `padded` bit(1) NOT NULL DEFAULT b'0',
    `padded_char` varchar(1) DEFAULT NULL,
    `padded_method` tinyint DEFAULT NULL,
    `status` tinyint NOT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_md_auto_code_rule';

-- ----------------------------
-- mes_md_client (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_client` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '客户编号',
    `code` varchar(64) NULL COMMENT '客户编码',
    `name` varchar(255) NULL COMMENT '客户名称',
    `nickname` varchar(255) NULL COMMENT '客户简称',
    `english_name` varchar(255) NULL COMMENT '客户英文名称',
    `description` varchar(255) NULL COMMENT '客户简介',
    `logo` varchar(255) NULL COMMENT '客户LOGO地址',
    `type` tinyint NULL COMMENT '客户类型',
    `address` varchar(255) NULL COMMENT '客户地址',
    `website` varchar(255) NULL COMMENT '客户官网地址',
    `email` varchar(255) NULL COMMENT '客户邮箱地址',
    `telephone` varchar(255) NULL COMMENT '客户电话',
    `contact1_name` varchar(255) NULL COMMENT '联系人1',
    `contact1_telephone` varchar(255) NULL COMMENT '联系人1-电话',
    `contact1_email` varchar(255) NULL COMMENT '联系人1-邮箱',
    `contact2_name` varchar(255) NULL COMMENT '联系人2',
    `contact2_telephone` varchar(255) NULL COMMENT '联系人2-电话',
    `contact2_email` varchar(255) NULL COMMENT '联系人2-邮箱',
    `credit_code` varchar(255) NULL COMMENT '统一社会信用代码',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 客户';

-- ----------------------------
-- mes_md_item (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_item` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '物料编号',
    `code` varchar(64) NULL COMMENT '物料编码',
    `name` varchar(255) NULL COMMENT '物料名称',
    `specification` varchar(255) NULL COMMENT '规格型号',
    `unit_measure_id` bigint NULL COMMENT '计量单位编号',
    `item_type_id` bigint NULL COMMENT '物料分类编号',
    `status` tinyint NULL COMMENT '状态',
    `safe_stock_flag` bit(1) NULL COMMENT '是否启用安全库存',
    `min_stock` decimal(24,6) NULL COMMENT '最低库存量',
    `max_stock` decimal(24,6) NULL COMMENT '最高库存量',
    `high_value` bit(1) NULL COMMENT '是否高值物料',
    `batch_flag` bit(1) NULL COMMENT '是否启用批次管理',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 物料产品';

-- ----------------------------
-- mes_md_item_batch_config (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_item_batch_config` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `item_id` bigint NULL COMMENT '物料编号',
    `produce_date_flag` bit(1) NULL COMMENT '批次属性-生产日期',
    `expire_date_flag` bit(1) NULL COMMENT '批次属性-有效期',
    `receipt_date_flag` bit(1) NULL COMMENT '批次属性-入库日期',
    `vendor_flag` bit(1) NULL COMMENT '批次属性-供应商',
    `client_flag` bit(1) NULL COMMENT '批次属性-客户',
    `sales_order_code_flag` bit(1) NULL COMMENT '批次属性-销售订单编号',
    `purchase_order_code_flag` bit(1) NULL COMMENT '批次属性-采购订单编号',
    `work_order_flag` bit(1) NULL COMMENT '批次属性-生产工单',
    `task_flag` bit(1) NULL COMMENT '批次属性-生产任务',
    `workstation_flag` bit(1) NULL COMMENT '批次属性-工作站',
    `tool_flag` bit(1) NULL COMMENT '批次属性-工具',
    `mold_flag` bit(1) NULL COMMENT '批次属性-模具',
    `lot_number_flag` bit(1) NULL COMMENT '批次属性-生产批号',
    `quality_status_flag` bit(1) NULL COMMENT '批次属性-质量状态',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 物料批次属性配置';

-- ----------------------------
-- mes_md_item_type (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_item_type` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类编号',
    `code` varchar(64) NULL COMMENT '分类编码',
    `name` varchar(255) NULL COMMENT '分类名称',
    `parent_id` bigint NULL COMMENT '父分类编号',
    `item_or_product` varchar(255) NULL COMMENT '物料/产品标识',
    `sort` int NULL COMMENT '显示排序',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 物料产品分类';

-- ----------------------------
-- mes_md_product_bom (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_product_bom` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'BOM编号',
    `item_id` bigint NULL COMMENT '物料产品编号',
    `bom_item_id` bigint NULL COMMENT 'BOM物料编号',
    `quantity` decimal(24,6) NULL COMMENT '物料使用比例',
    `status` tinyint NULL COMMENT '是否启用',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 产品 BOM';

-- ----------------------------
-- mes_md_product_sip (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_product_sip` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `item_id` bigint NULL COMMENT '物料产品编号',
    `sort` int NULL COMMENT '排列顺序',
    `process_id` bigint NULL COMMENT '工序编号',
    `title` varchar(255) NULL COMMENT '标题',
    `description` varchar(255) NULL COMMENT '详细描述',
    `url` varchar(255) NULL COMMENT '图片地址',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 产品SIP';

-- ----------------------------
-- mes_md_product_sop (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_product_sop` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `item_id` bigint NULL COMMENT '物料产品编号',
    `sort` int NULL COMMENT '排列顺序',
    `process_id` bigint NULL COMMENT '工序编号',
    `title` varchar(255) NULL COMMENT '标题',
    `description` varchar(255) NULL COMMENT '详细描述',
    `url` varchar(255) NULL COMMENT '图片地址',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 产品SOP';

-- ----------------------------
-- mes_md_unit_measure (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_unit_measure` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '单位编号',
    `code` varchar(64) NULL COMMENT '单位编码',
    `name` varchar(255) NULL COMMENT '单位名称',
    `primary_flag` bit(1) NULL COMMENT '是否主单位',
    `primary_id` bigint NULL COMMENT '主单位编号',
    `change_rate` decimal(24,6) NULL COMMENT '与主单位换算比例',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 计量单位';

-- ----------------------------
-- mes_md_vendor (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_vendor` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '供应商编号',
    `code` varchar(64) NULL COMMENT '供应商编码',
    `name` varchar(255) NULL COMMENT '供应商名称',
    `nickname` varchar(255) NULL COMMENT '供应商简称',
    `english_name` varchar(255) NULL COMMENT '供应商英文名称',
    `description` varchar(255) NULL COMMENT '供应商简介',
    `logo` varchar(255) NULL COMMENT '供应商LOGO地址',
    `level` varchar(255) NULL COMMENT '供应商等级',
    `score` int NULL COMMENT '供应商评分',
    `address` varchar(255) NULL COMMENT '供应商地址',
    `website` varchar(255) NULL COMMENT '供应商官网地址',
    `email` varchar(255) NULL COMMENT '供应商邮箱地址',
    `telephone` varchar(255) NULL COMMENT '供应商电话',
    `contact1_name` varchar(255) NULL COMMENT '联系人1',
    `contact1_telephone` varchar(255) NULL COMMENT '联系人1-电话',
    `contact1_email` varchar(255) NULL COMMENT '联系人1-邮箱',
    `contact2_name` varchar(255) NULL COMMENT '联系人2',
    `contact2_telephone` varchar(255) NULL COMMENT '联系人2-电话',
    `contact2_email` varchar(255) NULL COMMENT '联系人2-邮箱',
    `credit_code` varchar(255) NULL COMMENT '统一社会信用代码',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 供应商';

-- ----------------------------
-- mes_md_workshop (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_workshop` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '车间编码',
    `name` varchar(255) NULL COMMENT '车间名称',
    `area` decimal(24,6) NULL COMMENT '面积（平方米）',
    `charge_user_id` bigint NULL COMMENT '负责人用户编号',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 车间';

-- ----------------------------
-- mes_md_workstation (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_workstation` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '工作站编码',
    `name` varchar(255) NULL COMMENT '工作站名称',
    `address` varchar(255) NULL COMMENT '工作站地点',
    `workshop_id` bigint NULL COMMENT '所在车间编号',
    `process_id` bigint NULL COMMENT '工序编号',
    `warehouse_id` bigint NULL COMMENT '线边库编号',
    `location_id` bigint NULL COMMENT '库区编号',
    `area_id` bigint NULL COMMENT '库位编号',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 工作站';

-- ----------------------------
-- mes_md_workstation_machine (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_workstation_machine` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `workstation_id` bigint NULL COMMENT '工作站编号',
    `machinery_id` bigint NULL COMMENT '设备编号',
    `quantity` int NULL COMMENT '数量',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 设备资源';

-- ----------------------------
-- mes_md_workstation_tool (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_workstation_tool` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `workstation_id` bigint NULL COMMENT '工作站编号',
    `tool_type_id` bigint NULL COMMENT '工具类型编号',
    `quantity` int NULL COMMENT '数量',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 工装夹具资源';

-- ----------------------------
-- mes_md_workstation_worker (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_md_workstation_worker` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `workstation_id` bigint NULL COMMENT '工作站编号',
    `post_id` bigint NULL COMMENT '岗位编号',
    `quantity` int NULL COMMENT '数量',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 人力资源';

-- ----------------------------
-- mes_pro_andon_config (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_andon_config` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `reason` varchar(255) NULL COMMENT '呼叫原因',
    `level` int NULL COMMENT '级别',
    `handler_role_id` bigint NULL COMMENT '处置人角色编号',
    `handler_user_id` bigint NULL COMMENT '处置人编号',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 安灯呼叫配置';

-- ----------------------------
-- mes_pro_andon_record (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_andon_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `config_id` bigint NULL COMMENT '安灯配置编号',
    `workstation_id` bigint NULL COMMENT '工作站编号',
    `user_id` bigint NULL COMMENT '发起用户编号',
    `work_order_id` bigint NULL COMMENT '生产工单编号',
    `process_id` bigint NULL COMMENT '工序编号',
    `reason` varchar(255) NULL COMMENT '呼叫原因（快照值，不随配置变更）',
    `level` int NULL COMMENT '级别（快照值）',
    `status` tinyint NULL COMMENT '处置状态',
    `handle_time` datetime NULL COMMENT '处置时间',
    `handler_user_id` bigint NULL COMMENT '处置人编号',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 安灯呼叫记录';

-- ----------------------------
-- mes_pro_card (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_card` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '流转卡编码',
    `work_order_id` bigint NULL COMMENT '生产工单编号',
    `item_id` bigint NULL COMMENT '产品物料编号',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `transfered_quantity` decimal(24,6) NULL COMMENT '流转数量',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 生产流转卡';

-- ----------------------------
-- mes_pro_card_process (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_card_process` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `card_id` bigint NULL COMMENT '流转卡编号',
    `sort` int NULL COMMENT '序号',
    `process_id` bigint NULL COMMENT '工序编号',
    `input_time` datetime NULL COMMENT '进入工序时间',
    `output_time` datetime NULL COMMENT '出工序时间',
    `input_quantity` decimal(24,6) NULL COMMENT '投入数量',
    `output_quantity` decimal(24,6) NULL COMMENT '产出数量',
    `unqualified_quantity` decimal(24,6) NULL COMMENT '不合格品数量',
    `workstation_id` bigint NULL COMMENT '工位编号',
    `user_id` bigint NULL COMMENT '操作人编号',
    `ipqc_id` bigint NULL COMMENT '过程检验单编号',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 流转卡工序记录';

-- ----------------------------
-- mes_pro_feedback (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_feedback` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(64) DEFAULT NULL,
    `type` tinyint DEFAULT NULL,
    `channel` varchar(64) DEFAULT NULL,
    `feedback_time` datetime DEFAULT NULL,
    `workstation_id` bigint DEFAULT NULL,
    `route_id` bigint DEFAULT NULL,
    `process_id` bigint DEFAULT NULL,
    `work_order_id` bigint DEFAULT NULL,
    `task_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `expire_date` datetime DEFAULT NULL,
    `lot_number` varchar(64) DEFAULT NULL,
    `scheduled_quantity` decimal(14,2) DEFAULT NULL,
    `feedback_quantity` decimal(14,2) DEFAULT NULL,
    `qualified_quantity` decimal(14,2) DEFAULT NULL,
    `unqualified_quantity` decimal(14,2) DEFAULT NULL,
    `uncheck_quantity` decimal(14,2) DEFAULT NULL,
    `labor_scrap_quantity` decimal(14,2) DEFAULT NULL,
    `material_scrap_quantity` decimal(14,2) DEFAULT NULL,
    `other_scrap_quantity` decimal(14,2) DEFAULT NULL,
    `feedback_user_id` bigint DEFAULT NULL,
    `approve_user_id` bigint DEFAULT NULL,
    `status` tinyint DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_pro_feedback';

-- ----------------------------
-- mes_pro_process (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_process` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '工序编码',
    `name` varchar(255) NULL COMMENT '工序名称',
    `attention` varchar(255) NULL COMMENT '工艺要求',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 生产工序';

-- ----------------------------
-- mes_pro_process_content (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_process_content` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `process_id` bigint NULL COMMENT '工序编号',
    `sort` int NULL COMMENT '顺序编号',
    `content` varchar(2000) NULL COMMENT '步骤说明',
    `device` varchar(255) NULL COMMENT '辅助设备',
    `material` varchar(255) NULL COMMENT '辅助材料',
    `doc_url` varchar(1024) NULL COMMENT '材料文档 URL',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 生产工序内容';

-- ----------------------------
-- mes_pro_route (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_route` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '工艺路线编码',
    `name` varchar(255) NULL COMMENT '工艺路线名称',
    `description` varchar(255) NULL COMMENT '工艺路线说明',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 工艺路线';

-- ----------------------------
-- mes_pro_route_process (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_route_process` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `route_id` bigint DEFAULT NULL,
    `process_id` bigint DEFAULT NULL,
    `sort` int DEFAULT NULL,
    `next_process_id` bigint DEFAULT NULL,
    `link_type` int DEFAULT NULL,
    `prepare_time` int DEFAULT NULL,
    `wait_time` int DEFAULT NULL,
    `color_code` varchar(20) DEFAULT NULL,
    `key_flag` bit(1) DEFAULT FALSE,
    `check_flag` bit(1) DEFAULT FALSE,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_pro_route_process';

-- ----------------------------
-- mes_pro_route_product (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_route_product` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `route_id` bigint NULL COMMENT '工艺路线编号',
    `item_id` bigint NULL COMMENT '产品物料编号',
    `quantity` int NULL COMMENT '生产数量',
    `production_time` decimal(24,6) NULL COMMENT '生产用时',
    `time_unit_type` varchar(255) NULL COMMENT '时间单位',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 工艺路线产品';

-- ----------------------------
-- mes_pro_route_product_bom (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_route_product_bom` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `route_id` bigint NULL COMMENT '工艺路线编号',
    `process_id` bigint NULL COMMENT '工序编号',
    `product_id` bigint NULL COMMENT '产品物料编号',
    `item_id` bigint NULL COMMENT 'BOM 物料编号',
    `quantity` decimal(24,6) NULL COMMENT '用料比例',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 工艺路线产品 BOM';

-- ----------------------------
-- mes_pro_task (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_task` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(64) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `work_order_id` bigint DEFAULT NULL,
    `workstation_id` bigint DEFAULT NULL,
    `route_id` bigint DEFAULT NULL,
    `process_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(14,2) DEFAULT NULL,
    `produced_quantity` decimal(14,2) DEFAULT NULL,
    `qualify_quantity` decimal(14,2) DEFAULT NULL,
    `unqualify_quantity` decimal(14,2) DEFAULT NULL,
    `changed_quantity` decimal(14,2) DEFAULT NULL,
    `client_id` bigint DEFAULT NULL,
    `start_time` datetime DEFAULT NULL,
    `duration` int DEFAULT NULL,
    `end_time` datetime DEFAULT NULL,
    `color_code` varchar(20) DEFAULT NULL,
    `finish_date` datetime DEFAULT NULL,
    `cancel_date` datetime DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_pro_task';

-- ----------------------------
-- mes_pro_task_issue (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_task_issue` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `task_id` bigint NULL COMMENT '生产任务编号',
    `work_order_id` bigint NULL COMMENT '生产工单编号',
    `workstation_id` bigint NULL COMMENT '工作站编号',
    `source_doc_type` varchar(255) NULL COMMENT '来源单据类型',
    `source_doc_id` bigint NULL COMMENT '来源单据编号',
    `source_line_id` bigint NULL COMMENT '来源单据行编号',
    `source_doc_code` varchar(255) NULL COMMENT '来源单据编码',
    `batch_code` varchar(255) NULL COMMENT '投料批次',
    `item_id` bigint NULL COMMENT '产品物料编号',
    `unit_measure_id` bigint NULL COMMENT '单位编号',
    `issued_quantity` decimal(24,6) NULL COMMENT '总投料数量',
    `available_quantity` decimal(24,6) NULL COMMENT '当前可用数量',
    `used_quantity` decimal(24,6) NULL COMMENT '当前使用数量',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 生产任务投料';

-- ----------------------------
-- mes_pro_work_order (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_work_order` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '工单编码',
    `name` varchar(255) NULL COMMENT '工单名称',
    `type` tinyint NULL COMMENT '工单类型',
    `order_source_type` tinyint NULL COMMENT '来源类型',
    `order_source_code` varchar(255) NULL COMMENT '来源单据编号',
    `product_id` bigint NULL COMMENT '产品编号',
    `quantity` decimal(24,6) NULL COMMENT '生产数量',
    `quantity_produced` decimal(24,6) NULL COMMENT '已生产数量',
    `quantity_changed` decimal(24,6) NULL COMMENT '调整数量',
    `quantity_scheduled` decimal(24,6) NULL COMMENT '已排产数量',
    `client_id` bigint NULL COMMENT '客户编号',
    `vendor_id` bigint NULL COMMENT '供应商编号',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `request_date` datetime NULL COMMENT '需求日期',
    `parent_id` bigint NULL COMMENT '父工单编号',
    `finish_date` datetime NULL COMMENT '完成时间',
    `cancel_date` datetime NULL COMMENT '取消时间',
    `status` tinyint NULL COMMENT '工单状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 生产工单';

-- ----------------------------
-- mes_pro_work_order_bom (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_work_order_bom` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `work_order_id` bigint NULL COMMENT '生产工单编号',
    `item_id` bigint NULL COMMENT 'BOM 物料编号',
    `quantity` decimal(24,6) NULL COMMENT '预计使用量',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 生产工单 BOM';

-- ----------------------------
-- mes_pro_work_record (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_work_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `user_id` bigint NULL COMMENT '用户编号',
    `workstation_id` bigint NULL COMMENT '工作站编号',
    `type` tinyint NULL COMMENT '当前状态',
    `clock_in_time` datetime NULL COMMENT '上工时间',
    `clock_out_time` datetime NULL COMMENT '下工时间',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 用户工作站绑定关系（当前快照）';

-- ----------------------------
-- mes_pro_work_record_log (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_pro_work_record_log` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `user_id` bigint NULL COMMENT '用户编号',
    `workstation_id` bigint NULL COMMENT '工作站编号',
    `type` tinyint NULL COMMENT '操作类型',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 上下工记录流水';

-- ----------------------------
-- mes_qc_defect (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_defect` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '缺陷编码',
    `name` varchar(255) NULL COMMENT '缺陷描述',
    `type` tinyint NULL COMMENT '检测项类型',
    `level` int NULL COMMENT '缺陷等级',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 缺陷类型';

-- ----------------------------
-- mes_qc_defect_record (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_defect_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `qc_type` tinyint NULL COMMENT '检验类型',
    `qc_id` bigint NULL COMMENT '检验单 ID',
    `line_id` bigint NULL COMMENT '检验行 ID',
    `name` varchar(255) NULL COMMENT '缺陷描述',
    `level` int NULL COMMENT '缺陷等级',
    `quantity` int NULL COMMENT '缺陷数量',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 质检缺陷记录';

-- ----------------------------
-- mes_qc_indicator (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_indicator` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '检测项编码',
    `name` varchar(255) NULL COMMENT '检测项名称',
    `type` tinyint NULL COMMENT '检测项类型',
    `tool` varchar(255) NULL COMMENT '检测工具',
    `result_type` tinyint NULL COMMENT '结果值类型',
    `result_specification` varchar(255) NULL COMMENT '结果值属性',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 质检指标';

-- ----------------------------
-- mes_qc_indicator_result (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_indicator_result` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(64) DEFAULT NULL,
    `qc_id` bigint DEFAULT NULL,
    `qc_type` int DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `sn` varchar(128) DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_qc_indicator_result';

-- ----------------------------
-- mes_qc_indicator_result_detail (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_indicator_result_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `result_id` bigint NULL COMMENT '关联检验结果 ID',
    `indicator_id` bigint NULL COMMENT '检测指标 ID',
    `value` varchar(255) NULL COMMENT '检测值（统一存为字符串）',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 检验结果明细记录';

-- ----------------------------
-- mes_qc_ipqc (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_ipqc` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(64) DEFAULT NULL,
    `name` varchar(500) DEFAULT NULL,
    `type` tinyint DEFAULT NULL,
    `template_id` bigint DEFAULT NULL,
    `source_doc_type` int DEFAULT NULL,
    `source_doc_id` bigint DEFAULT NULL,
    `source_line_id` bigint DEFAULT NULL,
    `source_doc_code` varchar(64) DEFAULT NULL,
    `work_order_id` bigint DEFAULT NULL,
    `task_id` bigint DEFAULT NULL,
    `workstation_id` bigint DEFAULT NULL,
    `process_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `check_quantity` decimal(14,2) DEFAULT NULL,
    `qualified_quantity` decimal(14,2) DEFAULT NULL,
    `unqualified_quantity` decimal(14,2) DEFAULT NULL,
    `labor_scrap_quantity` decimal(14,2) DEFAULT NULL,
    `material_scrap_quantity` decimal(14,2) DEFAULT NULL,
    `other_scrap_quantity` decimal(14,2) DEFAULT NULL,
    `critical_rate` decimal(14,2) DEFAULT NULL,
    `major_rate` decimal(14,2) DEFAULT NULL,
    `minor_rate` decimal(14,2) DEFAULT NULL,
    `critical_quantity` int DEFAULT NULL,
    `major_quantity` int DEFAULT NULL,
    `minor_quantity` int DEFAULT NULL,
    `check_result` tinyint DEFAULT NULL,
    `inspect_date` datetime DEFAULT NULL,
    `inspector_user_id` bigint DEFAULT NULL,
    `status` tinyint DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_qc_ipqc';

-- ----------------------------
-- mes_qc_ipqc_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_ipqc_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `ipqc_id` bigint NULL COMMENT '过程检验单 ID',
    `indicator_id` bigint NULL COMMENT '检测指标 ID',
    `tool` varchar(255) NULL COMMENT '检测工具',
    `check_method` varchar(255) NULL COMMENT '检测方法',
    `standard_value` decimal(24,6) NULL COMMENT '标准值',
    `unit_measure_id` bigint NULL COMMENT '计量单位 ID',
    `max_threshold` decimal(24,6) NULL COMMENT '误差上限',
    `min_threshold` decimal(24,6) NULL COMMENT '误差下限',
    `critical_quantity` int NULL COMMENT '致命缺陷数量',
    `major_quantity` int NULL COMMENT '严重缺陷数量',
    `minor_quantity` int NULL COMMENT '轻微缺陷数量',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 过程检验单行';

-- ----------------------------
-- mes_qc_iqc (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_iqc` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(64) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `template_id` bigint DEFAULT NULL,
    `source_doc_type` int DEFAULT NULL,
    `source_doc_id` bigint DEFAULT NULL,
    `source_line_id` bigint DEFAULT NULL,
    `source_doc_code` varchar(64) DEFAULT NULL,
    `vendor_id` bigint DEFAULT NULL,
    `vendor_batch` varchar(64) DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `received_quantity` decimal(24,6) DEFAULT NULL,
    `check_quantity` decimal(24,6) DEFAULT NULL,
    `qualified_quantity` decimal(24,6) DEFAULT NULL,
    `unqualified_quantity` decimal(24,6) DEFAULT NULL,
    `critical_rate` decimal(10,2) DEFAULT NULL,
    `major_rate` decimal(10,2) DEFAULT NULL,
    `minor_rate` decimal(10,2) DEFAULT NULL,
    `critical_quantity` int DEFAULT NULL,
    `major_quantity` int DEFAULT NULL,
    `minor_quantity` int DEFAULT NULL,
    `check_result` tinyint DEFAULT NULL,
    `receive_date` datetime DEFAULT NULL,
    `inspect_date` datetime DEFAULT NULL,
    `inspector_user_id` bigint DEFAULT NULL,
    `status` tinyint DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_qc_iqc';

-- ----------------------------
-- mes_qc_iqc_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_iqc_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `iqc_id` bigint NULL COMMENT '来料检验单 ID',
    `indicator_id` bigint NULL COMMENT '检测指标 ID',
    `tool` varchar(255) NULL COMMENT '检测工具',
    `check_method` varchar(255) NULL COMMENT '检测方法',
    `standard_value` decimal(24,6) NULL COMMENT '标准值',
    `unit_measure_id` bigint NULL COMMENT '计量单位 ID',
    `max_threshold` decimal(24,6) NULL COMMENT '误差上限',
    `min_threshold` decimal(24,6) NULL COMMENT '误差下限',
    `critical_quantity` int NULL COMMENT '致命缺陷数量',
    `major_quantity` int NULL COMMENT '严重缺陷数量',
    `minor_quantity` int NULL COMMENT '轻微缺陷数量',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 来料检验单行';

-- ----------------------------
-- mes_qc_oqc (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_oqc` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(64) NOT NULL,
    `name` varchar(500) NOT NULL,
    `template_id` bigint NOT NULL,
    `source_doc_type` int DEFAULT NULL,
    `source_doc_id` bigint DEFAULT NULL,
    `source_line_id` bigint DEFAULT NULL,
    `source_doc_code` varchar(64) DEFAULT NULL,
    `client_id` bigint NOT NULL,
    `batch_code` varchar(64) DEFAULT NULL,
    `item_id` bigint NOT NULL,
    `min_check_quantity` int DEFAULT 1,
    `max_unqualified_quantity` int DEFAULT 0,
    `out_quantity` decimal(14,2) NOT NULL,
    `check_quantity` decimal(14,2) DEFAULT NULL,
    `qualified_quantity` decimal(14,2) DEFAULT 0.00,
    `unqualified_quantity` decimal(14,2) DEFAULT 0.00,
    `critical_rate` decimal(14,2) DEFAULT 0.00,
    `major_rate` decimal(14,2) DEFAULT 0.00,
    `minor_rate` decimal(14,2) DEFAULT 0.00,
    `critical_quantity` int DEFAULT 0,
    `major_quantity` int DEFAULT 0,
    `minor_quantity` int DEFAULT 0,
    `check_result` tinyint DEFAULT NULL,
    `out_date` datetime DEFAULT NULL,
    `inspect_date` datetime DEFAULT NULL,
    `inspector_user_id` bigint DEFAULT NULL,
    `status` tinyint NOT NULL DEFAULT 0,
    `remark` varchar(500) DEFAULT '',
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_qc_oqc';

-- ----------------------------
-- mes_qc_oqc_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_oqc_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `oqc_id` bigint NULL COMMENT '出货检验单 ID',
    `indicator_id` bigint NULL COMMENT '检测指标 ID',
    `tool` varchar(255) NULL COMMENT '检测工具',
    `check_method` varchar(255) NULL COMMENT '检测方法',
    `standard_value` decimal(24,6) NULL COMMENT '标准值',
    `unit_measure_id` bigint NULL COMMENT '计量单位 ID',
    `max_threshold` decimal(24,6) NULL COMMENT '误差上限',
    `min_threshold` decimal(24,6) NULL COMMENT '误差下限',
    `critical_quantity` int NULL COMMENT '致命缺陷数量',
    `major_quantity` int NULL COMMENT '严重缺陷数量',
    `minor_quantity` int NULL COMMENT '轻微缺陷数量',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 出货检验单行';

-- ----------------------------
-- mes_qc_rqc (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_rqc` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(64) NOT NULL,
    `name` varchar(500) NOT NULL,
    `template_id` bigint NOT NULL,
    `source_doc_type` int DEFAULT NULL,
    `source_doc_id` bigint DEFAULT NULL,
    `source_line_id` bigint DEFAULT NULL,
    `source_doc_code` varchar(64) DEFAULT NULL,
    `type` int DEFAULT NULL,
    `item_id` bigint NOT NULL,
    `batch_code` varchar(128) DEFAULT NULL,
    `check_quantity` decimal(14,2) DEFAULT NULL,
    `qualified_quantity` decimal(14,2) DEFAULT 0.00,
    `unqualified_quantity` decimal(14,2) DEFAULT 0.00,
    `critical_rate` decimal(14,2) DEFAULT 0.00,
    `major_rate` decimal(14,2) DEFAULT 0.00,
    `minor_rate` decimal(14,2) DEFAULT 0.00,
    `critical_quantity` int DEFAULT 0,
    `major_quantity` int DEFAULT 0,
    `minor_quantity` int DEFAULT 0,
    `check_result` tinyint DEFAULT NULL,
    `inspect_date` datetime DEFAULT NULL,
    `inspector_user_id` bigint DEFAULT NULL,
    `status` tinyint NOT NULL DEFAULT 0,
    `remark` varchar(500) DEFAULT '',
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_qc_rqc';

-- ----------------------------
-- mes_qc_rqc_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_rqc_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `rqc_id` bigint NULL COMMENT '退货检验单 ID',
    `indicator_id` bigint NULL COMMENT '检测指标 ID',
    `tool` varchar(255) NULL COMMENT '检测工具',
    `check_method` varchar(255) NULL COMMENT '检测方法',
    `standard_value` decimal(24,6) NULL COMMENT '标准值',
    `unit_measure_id` bigint NULL COMMENT '计量单位 ID',
    `max_threshold` decimal(24,6) NULL COMMENT '误差上限',
    `min_threshold` decimal(24,6) NULL COMMENT '误差下限',
    `critical_quantity` int NULL COMMENT '致命缺陷数量',
    `major_quantity` int NULL COMMENT '严重缺陷数量',
    `minor_quantity` int NULL COMMENT '轻微缺陷数量',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 退货检验行';

-- ----------------------------
-- mes_qc_template (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_template` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '方案编号',
    `name` varchar(255) NULL COMMENT '方案名称',
    `types` varchar(2000) NULL COMMENT '检测种类',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 质检方案';

-- ----------------------------
-- mes_qc_template_indicator (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_template_indicator` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `template_id` bigint NULL COMMENT '质检方案编号',
    `indicator_id` bigint NULL COMMENT '质检指标编号',
    `check_method` varchar(255) NULL COMMENT '检测方法',
    `standard_value` decimal(24,6) NULL COMMENT '标准值',
    `unit_measure_id` bigint NULL COMMENT '计量单位编号',
    `threshold_max` decimal(24,6) NULL COMMENT '误差上限',
    `threshold_min` decimal(24,6) NULL COMMENT '误差下限',
    `doc_url` varchar(1024) NULL COMMENT '说明图 URL',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 质检方案-检测指标项';

-- ----------------------------
-- mes_qc_template_item (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_qc_template_item` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `template_id` bigint NULL COMMENT '质检方案编号',
    `item_id` bigint NULL COMMENT '产品物料编号',
    `quantity_check` int NULL COMMENT '最低检测数',
    `quantity_unqualified` int NULL COMMENT '最大不合格数（0=不启用）',
    `critical_rate` decimal(24,6) NULL COMMENT '最大致命缺陷率（%，0=不允许）',
    `major_rate` decimal(24,6) NULL COMMENT '最大严重缺陷率（%，0=不允许）',
    `minor_rate` decimal(24,6) NULL COMMENT '最大轻微缺陷率（%）',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 质检方案-产品关联';

-- ----------------------------
-- mes_tm_tool (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_tm_tool` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '工具编码',
    `name` varchar(255) NULL COMMENT '工具名称',
    `brand` varchar(255) NULL COMMENT '品牌',
    `specification` varchar(255) NULL COMMENT '型号规格',
    `tool_type_id` bigint NULL COMMENT '工具类型编号',
    `quantity` int NULL COMMENT '数量',
    `available_quantity` int NULL COMMENT '可用数量',
    `mainten_type` tinyint NULL COMMENT '保养维护类型',
    `next_mainten_period` int NULL COMMENT '下次保养周期（次数）',
    `next_mainten_date` datetime NULL COMMENT '下次保养日期',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 工具台账';

-- ----------------------------
-- mes_tm_tool_type (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_tm_tool_type` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '类型编码',
    `name` varchar(255) NULL COMMENT '类型名称',
    `code_flag` bit(1) NULL COMMENT '是否编码管理',
    `mainten_type` tinyint NULL COMMENT '保养维护类型',
    `mainten_period` int NULL COMMENT '保养周期',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 工具类型';

-- ----------------------------
-- mes_wm_arrival_notice (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_arrival_notice` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(64) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `purchase_order_code` varchar(64) DEFAULT NULL,
    `vendor_id` bigint DEFAULT NULL,
    `arrival_date` datetime DEFAULT NULL,
    `contact_name` varchar(64) DEFAULT NULL,
    `contact_telephone` varchar(64) DEFAULT NULL,
    `status` tinyint DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_arrival_notice';

-- ----------------------------
-- mes_wm_arrival_notice_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_arrival_notice_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `notice_id` bigint NULL COMMENT '到货通知单编号',
    `item_id` bigint NULL COMMENT '物料编号',
    `arrival_quantity` decimal(24,6) NULL COMMENT '到货数量',
    `qualified_quantity` decimal(24,6) NULL COMMENT '合格数量',
    `iqc_check_flag` bit(1) NULL COMMENT '是否需要来料检验',
    `iqc_id` bigint NULL COMMENT '来料检验单编号',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 到货通知单行';

-- ----------------------------
-- mes_wm_barcode (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_barcode` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `config_id` bigint NULL COMMENT '条码配置编号',
    `format` int NULL COMMENT '条码格式',
    `biz_type` tinyint NULL COMMENT '业务类型',
    `content` varchar(2000) NULL COMMENT '条码内容（核心字段，前端根据此内容生成条码图片）',
    `biz_id` bigint NULL COMMENT '业务编号',
    `biz_code` varchar(255) NULL COMMENT '业务编码',
    `biz_name` varchar(255) NULL COMMENT '业务名称',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 条码清单';

-- ----------------------------
-- mes_wm_barcode_config (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_barcode_config` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `format` int NULL COMMENT '条码格式',
    `biz_type` tinyint NULL COMMENT '业务类型',
    `content_format` varchar(255) NULL COMMENT '内容格式模板（支持 {BUSINESSCODE} 占位符）',
    `content_example` varchar(255) NULL COMMENT '内容样例',
    `auto_generate_flag` bit(1) NULL COMMENT '是否自动生成',
    `default_template` varchar(255) NULL COMMENT '默认打印模板',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 条码配置';

-- ----------------------------
-- mes_wm_batch (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_batch` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(128) DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `produce_date` datetime DEFAULT NULL,
    `expire_date` datetime DEFAULT NULL,
    `receipt_date` datetime DEFAULT NULL,
    `vendor_id` bigint DEFAULT NULL,
    `client_id` bigint DEFAULT NULL,
    `sales_order_code` varchar(64) DEFAULT NULL,
    `purchase_order_code` varchar(64) DEFAULT NULL,
    `work_order_id` bigint DEFAULT NULL,
    `task_id` bigint DEFAULT NULL,
    `workstation_id` bigint DEFAULT NULL,
    `tool_id` bigint DEFAULT NULL,
    `mold_id` bigint DEFAULT NULL,
    `lot_number` varchar(128) DEFAULT NULL,
    `quality_status` int DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_batch';

-- ----------------------------
-- mes_wm_item_consume (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_item_consume` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `work_order_id` bigint NOT NULL,
    `task_id` bigint NOT NULL,
    `workstation_id` bigint NOT NULL,
    `process_id` bigint NOT NULL,
    `feedback_id` bigint NOT NULL,
    `consume_date` datetime NOT NULL,
    `status` tinyint NOT NULL DEFAULT 0,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_item_consume';

-- ----------------------------
-- mes_wm_item_consume_detail (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_item_consume_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `consume_id` bigint NOT NULL,
    `line_id` bigint NOT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `item_id` bigint NOT NULL,
    `quantity` decimal(14,2) NOT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(128) DEFAULT NULL,
    `warehouse_id` bigint NOT NULL,
    `location_id` bigint NOT NULL,
    `area_id` bigint NOT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_item_consume_detail';

-- ----------------------------
-- mes_wm_item_consume_line (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_item_consume_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `consume_id` bigint NOT NULL,
    `item_id` bigint NOT NULL,
    `quantity` decimal(14,2) NOT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(128) DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_item_consume_line';

-- ----------------------------
-- mes_wm_item_receipt (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_item_receipt` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(64) NOT NULL,
    `name` varchar(255) DEFAULT NULL,
    `iqc_id` bigint DEFAULT NULL,
    `notice_id` bigint DEFAULT NULL,
    `vendor_id` bigint DEFAULT NULL,
    `purchase_order_code` varchar(64) DEFAULT NULL,
    `receipt_date` datetime DEFAULT NULL,
    `status` tinyint NOT NULL DEFAULT 0,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_item_receipt';

-- ----------------------------
-- mes_wm_item_receipt_detail (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_item_receipt_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `line_id` bigint NOT NULL,
    `receipt_id` bigint NOT NULL,
    `item_id` bigint NOT NULL,
    `quantity` decimal(14,2) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_item_receipt_detail';

-- ----------------------------
-- mes_wm_item_receipt_line (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_item_receipt_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `receipt_id` bigint NOT NULL,
    `arrival_notice_line_id` bigint DEFAULT NULL,
    `item_id` bigint NOT NULL,
    `received_quantity` decimal(14,2) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `production_date` datetime DEFAULT NULL,
    `expire_date` datetime DEFAULT NULL,
    `lot_number` varchar(128) DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_item_receipt_line';

-- ----------------------------
-- mes_wm_material_stock (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_material_stock` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `item_type_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `vendor_id` bigint DEFAULT NULL,
    `quantity` decimal(14,2) DEFAULT NULL,
    `receipt_time` datetime DEFAULT NULL,
    `frozen` bit(1) DEFAULT FALSE,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_material_stock';

-- ----------------------------
-- mes_wm_misc_issue (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_misc_issue` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '出库单编号',
    `name` varchar(255) NULL COMMENT '出库单名称',
    `type` tinyint NULL COMMENT '杂项类型',
    `source_doc_type` varchar(255) NULL COMMENT '来源单据类型',
    `source_doc_id` bigint NULL COMMENT '来源单据 ID',
    `source_doc_code` varchar(255) NULL COMMENT '来源单据编号',
    `issue_date` datetime NULL COMMENT '出库日期',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 杂项出库单';

-- ----------------------------
-- mes_wm_misc_issue_detail (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_misc_issue_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `issue_id` bigint NULL COMMENT '出库单ID',
    `line_id` bigint NULL COMMENT '行ID',
    `material_stock_id` bigint NULL COMMENT '库存记录ID',
    `item_id` bigint NULL COMMENT '物料ID',
    `quantity` decimal(24,6) NULL COMMENT '出库数量',
    `batch_id` bigint NULL COMMENT '批次ID',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `warehouse_id` bigint NULL COMMENT '仓库ID',
    `location_id` bigint NULL COMMENT '库区ID',
    `area_id` bigint NULL COMMENT '库位ID',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 杂项出库明细';

-- ----------------------------
-- mes_wm_misc_issue_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_misc_issue_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `issue_id` bigint NULL COMMENT '出库单编号',
    `source_doc_line_id` bigint NULL COMMENT '来源单据行ID',
    `material_stock_id` bigint NULL COMMENT '库存记录ID',
    `item_id` bigint NULL COMMENT '物料编号',
    `quantity` decimal(24,6) NULL COMMENT '出库数量',
    `batch_id` bigint NULL COMMENT '批次编号',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `warehouse_id` bigint NULL COMMENT '仓库编号',
    `location_id` bigint NULL COMMENT '库区编号',
    `area_id` bigint NULL COMMENT '库位编号',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 杂项出库单行';

-- ----------------------------
-- mes_wm_misc_receipt (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_misc_receipt` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '入库单编码',
    `name` varchar(255) NULL COMMENT '入库单名称',
    `type` tinyint NULL COMMENT '杂项类型',
    `source_doc_type` varchar(255) NULL COMMENT '来源单据类型',
    `source_doc_id` bigint NULL COMMENT '来源单据 ID',
    `source_doc_code` varchar(255) NULL COMMENT '来源单据编码',
    `receipt_date` datetime NULL COMMENT '入库日期',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 杂项入库单';

-- ----------------------------
-- mes_wm_misc_receipt_detail (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_misc_receipt_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `receipt_id` bigint NULL COMMENT '入库单ID',
    `line_id` bigint NULL COMMENT '行ID',
    `item_id` bigint NULL COMMENT '物料ID',
    `quantity` decimal(24,6) NULL COMMENT '入库数量',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `warehouse_id` bigint NULL COMMENT '仓库ID',
    `location_id` bigint NULL COMMENT '库区ID',
    `area_id` bigint NULL COMMENT '库位ID',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 杂项入库明细';

-- ----------------------------
-- mes_wm_misc_receipt_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_misc_receipt_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `receipt_id` bigint NULL COMMENT '入库单编号',
    `item_id` bigint NULL COMMENT '物料编号',
    `quantity` decimal(24,6) NULL COMMENT '入库数量',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `warehouse_id` bigint NULL COMMENT '仓库编号',
    `location_id` bigint NULL COMMENT '库区编号',
    `area_id` bigint NULL COMMENT '库位编号',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 杂项入库单行';

-- ----------------------------
-- mes_wm_outsource_issue (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_outsource_issue` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '发料单ID',
    `code` varchar(64) NULL COMMENT '发料单编号',
    `name` varchar(255) NULL COMMENT '发料单名称',
    `vendor_id` bigint NULL COMMENT '供应商ID',
    `work_order_id` bigint NULL COMMENT '生产工单ID',
    `issue_date` datetime NULL COMMENT '发料日期',
    `status` tinyint NULL COMMENT '单据状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 外协发料单';

-- ----------------------------
-- mes_wm_outsource_issue_detail (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_outsource_issue_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    `line_id` bigint NULL COMMENT '行ID',
    `issue_id` bigint NULL COMMENT '发料单ID',
    `material_stock_id` bigint NULL COMMENT '库存ID',
    `item_id` bigint NULL COMMENT '物料ID',
    `quantity` decimal(24,6) NULL COMMENT '数量',
    `batch_id` bigint NULL COMMENT '批次ID',
    `warehouse_id` bigint NULL COMMENT '仓库ID',
    `location_id` bigint NULL COMMENT '库位ID',
    `area_id` bigint NULL COMMENT '库区ID',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 外协发料单明细';

-- ----------------------------
-- mes_wm_outsource_issue_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_outsource_issue_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '行ID',
    `issue_id` bigint NULL COMMENT '发料单ID',
    `material_stock_id` bigint NULL COMMENT '库存ID',
    `item_id` bigint NULL COMMENT '物料ID',
    `quantity` decimal(24,6) NULL COMMENT '发料数量',
    `batch_id` bigint NULL COMMENT '批次ID',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 外协发料单行';

-- ----------------------------
-- mes_wm_outsource_receipt (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_outsource_receipt` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `code` varchar(64) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `work_order_id` bigint DEFAULT NULL,
    `vendor_id` bigint DEFAULT NULL,
    `receipt_date` datetime DEFAULT NULL,
    `status` tinyint DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_outsource_receipt';

-- ----------------------------
-- mes_wm_outsource_receipt_detail (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_outsource_receipt_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `line_id` bigint NULL COMMENT '入库单行编号',
    `receipt_id` bigint NULL COMMENT '入库单编号',
    `item_id` bigint NULL COMMENT '物料编号',
    `quantity` decimal(24,6) NULL COMMENT '上架数量',
    `batch_id` bigint NULL COMMENT '批次编号',
    `warehouse_id` bigint NULL COMMENT '仓库编号',
    `location_id` bigint NULL COMMENT '库区编号',
    `area_id` bigint NULL COMMENT '库位编号',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 外协入库明细';

-- ----------------------------
-- mes_wm_outsource_receipt_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_outsource_receipt_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `receipt_id` bigint NULL COMMENT '入库单编号',
    `item_id` bigint NULL COMMENT '物料编号',
    `quantity` decimal(24,6) NULL COMMENT '入库数量',
    `batch_id` bigint NULL COMMENT '批次编号',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `production_date` datetime NULL COMMENT '生产日期',
    `expire_date` datetime NULL COMMENT '有效期',
    `lot_number` varchar(255) NULL COMMENT '生产批号',
    `remark` varchar(500) NULL COMMENT '备注',
    `iqc_id` bigint NULL COMMENT '来料检验单编号',
    `iqc_check_flag` bit(1) NULL COMMENT '是否需要质检',
    `quality_status` tinyint NULL COMMENT '质量状态',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 外协入库单行';

-- ----------------------------
-- mes_wm_package (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_package` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
    `code` varchar(64) NULL COMMENT '装箱单编号',
    `parent_id` bigint NULL COMMENT '父箱 ID',
    `package_date` datetime NULL COMMENT '装箱日期',
    `sales_order_code` varchar(255) NULL COMMENT '销售订单编号',
    `invoice_code` varchar(255) NULL COMMENT '发票编号',
    `client_id` bigint NULL COMMENT '客户 ID',
    `length` decimal(24,6) NULL COMMENT '箱长度',
    `width` decimal(24,6) NULL COMMENT '箱宽度',
    `height` decimal(24,6) NULL COMMENT '箱高度',
    `size_unit_id` bigint NULL COMMENT '尺寸单位 ID',
    `net_weight` decimal(24,6) NULL COMMENT '净重',
    `gross_weight` decimal(24,6) NULL COMMENT '毛重',
    `weight_unit_id` bigint NULL COMMENT '重量单位 ID',
    `inspector_user_id` bigint NULL COMMENT '检查员用户 ID',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 装箱单';

-- ----------------------------
-- mes_wm_package_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_package_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
    `package_id` bigint NULL COMMENT '装箱单 ID',
    `material_stock_id` bigint NULL COMMENT '库存记录 ID',
    `item_id` bigint NULL COMMENT '产品物料 ID',
    `quantity` decimal(24,6) NULL COMMENT '装箱数量',
    `work_order_id` bigint NULL COMMENT '生产工单 ID',
    `expire_date` datetime NULL COMMENT '有效期',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 装箱明细';

-- ----------------------------
-- mes_wm_product_issue (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_product_issue` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '领料单编号',
    `name` varchar(255) NULL COMMENT '领料单名称',
    `workstation_id` bigint NULL COMMENT '工作站 ID',
    `work_order_id` bigint NULL COMMENT '生产工单 ID',
    `task_id` bigint NULL COMMENT '生产任务 ID',
    `issue_date` datetime NULL COMMENT '领料日期',
    `required_time` datetime NULL COMMENT '需求时间',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 领料出库单';

-- ----------------------------
-- mes_wm_product_issue_detail (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_product_issue_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `issue_id` bigint NULL COMMENT '领料单ID',
    `line_id` bigint NULL COMMENT '行ID',
    `material_stock_id` bigint NULL COMMENT '库存记录ID',
    `item_id` bigint NULL COMMENT '物料ID',
    `quantity` decimal(24,6) NULL COMMENT '领料数量',
    `batch_id` bigint NULL COMMENT '批次ID',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `warehouse_id` bigint NULL COMMENT '仓库ID',
    `location_id` bigint NULL COMMENT '库区ID',
    `area_id` bigint NULL COMMENT '库位ID',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 领料出库明细';

-- ----------------------------
-- mes_wm_product_issue_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_product_issue_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `issue_id` bigint NULL COMMENT '领料单 ID',
    `item_id` bigint NULL COMMENT '物料 ID',
    `quantity` decimal(24,6) NULL COMMENT '领料数量',
    `batch_id` bigint NULL COMMENT '批次 ID',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 领料出库单行';

-- ----------------------------
-- mes_wm_product_produce (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_product_produce` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `work_order_id` bigint DEFAULT NULL,
    `feedback_id` bigint DEFAULT NULL,
    `task_id` bigint DEFAULT NULL,
    `workstation_id` bigint DEFAULT NULL,
    `process_id` bigint DEFAULT NULL,
    `produce_date` datetime DEFAULT NULL,
    `status` int DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_product_produce';

-- ----------------------------
-- mes_wm_product_produce_detail (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_product_produce_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `produce_id` bigint DEFAULT NULL,
    `line_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(12,2) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_product_produce_detail';

-- ----------------------------
-- mes_wm_product_produce_line (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_product_produce_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `produce_id` bigint DEFAULT NULL,
    `feedback_id` bigint DEFAULT NULL,
    `item_id` bigint DEFAULT NULL,
    `quantity` decimal(12,2) DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `expire_date` datetime DEFAULT NULL,
    `lot_number` varchar(128) DEFAULT NULL,
    `quality_status` int DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_product_produce_line';

-- ----------------------------
-- mes_wm_product_receipt (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_product_receipt` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '收货单编码',
    `name` varchar(255) NULL COMMENT '收货单名称',
    `work_order_id` bigint NULL COMMENT '生产工单编号',
    `item_id` bigint NULL COMMENT '产品物料编号',
    `receipt_date` datetime NULL COMMENT '收货日期',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 产品收货（入库）单';

-- ----------------------------
-- mes_wm_product_receipt_detail (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_product_receipt_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `line_id` bigint NULL COMMENT '收货单行编号',
    `receipt_id` bigint NULL COMMENT '收货单编号',
    `item_id` bigint NULL COMMENT '物料编号',
    `quantity` decimal(24,6) NULL COMMENT '上架数量',
    `batch_id` bigint NULL COMMENT '批次编号',
    `warehouse_id` bigint NULL COMMENT '仓库编号',
    `location_id` bigint NULL COMMENT '库区编号',
    `area_id` bigint NULL COMMENT '库位编号',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 产品收货（入库）单明细';

-- ----------------------------
-- mes_wm_product_receipt_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_product_receipt_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `receipt_id` bigint NULL COMMENT '收货单编号',
    `item_id` bigint NULL COMMENT '物料编号',
    `material_stock_id` bigint NULL COMMENT '库存物资记录编号',
    `quantity` decimal(24,6) NULL COMMENT '收货数量',
    `batch_id` bigint NULL COMMENT '批次编号',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 产品收货（入库）单行';

-- ----------------------------
-- mes_wm_product_sales (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_product_sales` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '出库单号',
    `name` varchar(255) NULL COMMENT '出库单名称',
    `client_id` bigint NULL COMMENT '客户ID',
    `sales_order_code` varchar(255) NULL COMMENT '销售订单号',
    `notice_id` bigint NULL COMMENT '发货通知单 ID',
    `sales_date` datetime NULL COMMENT '出库日期',
    `contact_name` varchar(255) NULL COMMENT '联系人',
    `contact_telephone` varchar(255) NULL COMMENT '联系电话',
    `contact_address` varchar(255) NULL COMMENT '收货地址',
    `carrier` varchar(255) NULL COMMENT '承运商',
    `shipping_number` varchar(255) NULL COMMENT '运输单号',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 销售出库单';

-- ----------------------------
-- mes_wm_product_sales_detail (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_product_sales_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `line_id` bigint NOT NULL,
    `sales_id` bigint NOT NULL,
    `item_id` bigint NOT NULL,
    `quantity` decimal(14,2) DEFAULT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `warehouse_id` bigint DEFAULT NULL,
    `location_id` bigint DEFAULT NULL,
    `area_id` bigint DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_product_sales_detail';

-- ----------------------------
-- mes_wm_product_sales_line (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_product_sales_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `sales_id` bigint NOT NULL,
    `notice_line_id` bigint DEFAULT NULL,
    `item_id` bigint NOT NULL,
    `quantity` decimal(20,6) NOT NULL,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `oqc_check_flag` tinyint DEFAULT NULL,
    `oqc_id` bigint DEFAULT NULL,
    `quality_status` int DEFAULT NULL,
    `remark` varchar(500) DEFAULT NULL,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_product_sales_line';

-- ----------------------------
-- mes_wm_return_issue (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_return_issue` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '退料单编号',
    `name` varchar(255) NULL COMMENT '退料单名称',
    `work_order_id` bigint NULL COMMENT '生产工单 ID',
    `workstation_id` bigint NULL COMMENT '工作站 ID',
    `type` tinyint NULL COMMENT '退料类型',
    `return_date` datetime NULL COMMENT '退料日期',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 生产退料单';

-- ----------------------------
-- mes_wm_return_issue_detail (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_return_issue_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `issue_id` bigint NULL COMMENT '退料单 ID',
    `line_id` bigint NULL COMMENT '行 ID',
    `material_stock_id` bigint NULL COMMENT '库存记录 ID',
    `item_id` bigint NULL COMMENT '物料 ID',
    `quantity` decimal(24,6) NULL COMMENT '退料数量',
    `batch_id` bigint NULL COMMENT '批次 ID',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `warehouse_id` bigint NULL COMMENT '仓库 ID',
    `location_id` bigint NULL COMMENT '库区 ID',
    `area_id` bigint NULL COMMENT '库位 ID',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 生产退料明细';

-- ----------------------------
-- mes_wm_return_issue_line (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_return_issue_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `issue_id` bigint NOT NULL,
    `material_stock_id` bigint DEFAULT NULL,
    `item_id` bigint NOT NULL,
    `quantity` decimal(12,2) NOT NULL DEFAULT 0.00,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `rqc_id` bigint DEFAULT NULL,
    `rqc_check_flag` bit(1) NOT NULL DEFAULT b'0',
    `quality_status` int DEFAULT NULL,
    `remark` varchar(500) DEFAULT '',
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_return_issue_line';

-- ----------------------------
-- mes_wm_return_sales (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_return_sales` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '退货单编号',
    `name` varchar(255) NULL COMMENT '退货单名称',
    `sales_order_code` varchar(255) NULL COMMENT '销售订单编号',
    `client_id` bigint NULL COMMENT '客户 ID',
    `return_date` datetime NULL COMMENT '退货日期',
    `return_reason` varchar(255) NULL COMMENT '退货原因',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 销售退货单';

-- ----------------------------
-- mes_wm_return_sales_detail (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_return_sales_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `return_id` bigint NULL COMMENT '退货单 ID',
    `line_id` bigint NULL COMMENT '行 ID',
    `item_id` bigint NULL COMMENT '物料 ID',
    `quantity` decimal(24,6) NULL COMMENT '数量',
    `batch_id` bigint NULL COMMENT '批次 ID',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `warehouse_id` bigint NULL COMMENT '仓库 ID',
    `location_id` bigint NULL COMMENT '库区 ID',
    `area_id` bigint NULL COMMENT '库位 ID',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 销售退货明细';

-- ----------------------------
-- mes_wm_return_sales_line (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_return_sales_line` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `return_id` bigint NOT NULL,
    `item_id` bigint NOT NULL,
    `quantity` decimal(12,2) NOT NULL DEFAULT 0.00,
    `batch_id` bigint DEFAULT NULL,
    `batch_code` varchar(255) DEFAULT NULL,
    `rqc_id` bigint DEFAULT NULL,
    `rqc_check_flag` bit(1) NOT NULL DEFAULT b'0',
    `quality_status` int DEFAULT NULL,
    `remark` varchar(500) DEFAULT '',
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'mes_wm_return_sales_line';

-- ----------------------------
-- mes_wm_return_vendor (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_return_vendor` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '退货单编号',
    `name` varchar(255) NULL COMMENT '退货单名称',
    `purchase_order_code` varchar(255) NULL COMMENT '采购订单编号',
    `vendor_id` bigint NULL COMMENT '供应商 ID',
    `return_date` datetime NULL COMMENT '退货日期',
    `return_reason` varchar(255) NULL COMMENT '退货原因',
    `transport_code` varchar(255) NULL COMMENT '物流单号',
    `transport_telephone` varchar(255) NULL COMMENT '物流联系电话',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 供应商退货单';

-- ----------------------------
-- mes_wm_return_vendor_detail (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_return_vendor_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `return_id` bigint NULL COMMENT '退货单 ID',
    `line_id` bigint NULL COMMENT '行 ID',
    `material_stock_id` bigint NULL COMMENT '库存记录 ID',
    `item_id` bigint NULL COMMENT '物料 ID',
    `quantity` decimal(24,6) NULL COMMENT '退货数量',
    `batch_id` bigint NULL COMMENT '批次 ID',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `warehouse_id` bigint NULL COMMENT '仓库 ID',
    `location_id` bigint NULL COMMENT '库区 ID',
    `area_id` bigint NULL COMMENT '库位 ID',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 供应商退货明细';

-- ----------------------------
-- mes_wm_return_vendor_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_return_vendor_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `return_id` bigint NULL COMMENT '退货单 ID',
    `item_id` bigint NULL COMMENT '物料 ID',
    `quantity` decimal(24,6) NULL COMMENT '退货数量',
    `batch_id` bigint NULL COMMENT '批次 ID',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 供应商退货单行';

-- ----------------------------
-- mes_wm_sales_notice (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_sales_notice` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '通知单编码',
    `name` varchar(255) NULL COMMENT '通知单名称',
    `sales_order_code` varchar(255) NULL COMMENT '销售订单编号',
    `client_id` bigint NULL COMMENT '客户编号',
    `sales_date` datetime NULL COMMENT '发货日期',
    `recipient_name` varchar(255) NULL COMMENT '收货人',
    `recipient_telephone` varchar(255) NULL COMMENT '联系方式',
    `recipient_address` varchar(255) NULL COMMENT '收货地址',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 发货通知单';

-- ----------------------------
-- mes_wm_sales_notice_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_sales_notice_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `notice_id` bigint NULL COMMENT '发货通知单编号',
    `item_id` bigint NULL COMMENT '物料编号',
    `batch_id` bigint NULL COMMENT '批次编号',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `quantity` decimal(24,6) NULL COMMENT '发货数量',
    `oqc_check_flag` bit(1) NULL COMMENT '是否检验',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 发货通知单行';

-- ----------------------------
-- mes_wm_sn (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_sn` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `uuid` varchar(255) NULL COMMENT '批次 UUID（用于标记同一批次生成的 SN 码）',
    `code` varchar(64) NULL COMMENT 'SN 码（唯一）',
    `item_id` bigint NULL COMMENT '物料编号',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `work_order_id` bigint NULL COMMENT '生产工单编号',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES SN 码';

-- ----------------------------
-- mes_wm_stock_taking_plan (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_stock_taking_plan` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '方案编码',
    `name` varchar(255) NULL COMMENT '方案名称',
    `type` tinyint NULL COMMENT '盘点类型',
    `start_time` datetime NULL COMMENT '计划开始时间',
    `end_time` datetime NULL COMMENT '计划结束时间',
    `blind_flag` bit(1) NULL COMMENT '是否盲盘',
    `frozen` bit(1) NULL COMMENT '是否冻结库存',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 盘点方案';

-- ----------------------------
-- mes_wm_stock_taking_plan_param (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_stock_taking_plan_param` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `plan_id` bigint NULL COMMENT '盘点方案编号',
    `type` tinyint NULL COMMENT '参数值类型',
    `value_id` bigint NULL COMMENT '参数值编号，例如仓库、库区、库位、物料、批次的主键 ID',
    `value_code` varchar(255) NULL COMMENT '参数值编码，例如仓库编码、库区编码、库位编码、物料编码、批次编码',
    `value_name` varchar(255) NULL COMMENT '参数值名称，例如仓库名称、库区名称、库位名称、物料名称、批次名称',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 盘点方案参数';

-- ----------------------------
-- mes_wm_stock_taking_task (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_stock_taking_task` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '任务编码',
    `name` varchar(255) NULL COMMENT '任务名称',
    `taking_date` datetime NULL COMMENT '盘点日期',
    `type` tinyint NULL COMMENT '盘点类型',
    `user_id` bigint NULL COMMENT '盘点人编号',
    `plan_id` bigint NULL COMMENT '盘点计划编号',
    `blind_flag` bit(1) NULL COMMENT '是否盲盘',
    `frozen` bit(1) NULL COMMENT '是否冻结库存',
    `start_time` datetime NULL COMMENT '开始时间',
    `end_time` datetime NULL COMMENT '结束时间',
    `status` tinyint NULL COMMENT '任务状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 盘点任务';

-- ----------------------------
-- mes_wm_stock_taking_task_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_stock_taking_task_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `task_id` bigint NULL COMMENT '盘点任务编号',
    `material_stock_id` bigint NULL COMMENT '库存编号',
    `item_id` bigint NULL COMMENT '物料编号',
    `batch_id` bigint NULL COMMENT '批次编号',
    `batch_code` varchar(255) NULL COMMENT '批次编码',
    `quantity` decimal(24,6) NULL COMMENT '在库数量',
    `taking_quantity` decimal(24,6) NULL COMMENT '盘点数量',
    `warehouse_id` bigint NULL COMMENT '仓库编号',
    `location_id` bigint NULL COMMENT '库位编号',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 盘点任务行';

-- ----------------------------
-- mes_wm_stock_taking_task_result (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_stock_taking_task_result` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `task_id` bigint NULL COMMENT '盘点任务编号',
    `line_id` bigint NULL COMMENT '盘点任务行编号',
    `material_stock_id` bigint NULL COMMENT '库存编号',
    `item_id` bigint NULL COMMENT '物料编号',
    `batch_id` bigint NULL COMMENT '批次编号',
    `batch_code` varchar(255) NULL COMMENT '批次编码',
    `warehouse_id` bigint NULL COMMENT '仓库编号',
    `location_id` bigint NULL COMMENT '库位编号',
    `area_id` bigint NULL COMMENT '库区编号',
    `quantity` decimal(24,6) NULL COMMENT '在库数量',
    `taking_quantity` decimal(24,6) NULL COMMENT '盘点数量',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 盘点结果';

-- ----------------------------
-- mes_wm_transaction (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_transaction` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `type` tinyint NULL COMMENT '事务类型',
    `biz_type` tinyint NULL COMMENT '业务类型',
    `biz_id` bigint NULL COMMENT '来源业务主单 ID',
    `biz_code` varchar(255) NULL COMMENT '来源业务单号',
    `biz_line_id` bigint NULL COMMENT '来源业务行 ID',
    `material_stock_id` bigint NULL COMMENT '库存记录 ID',
    `related_transaction_id` bigint NULL COMMENT '关联的事务 ID',
    `item_id` bigint NULL COMMENT '物料 ID',
    `quantity` decimal(24,6) NULL COMMENT '本次变动数量',
    `batch_id` bigint NULL COMMENT '批次 ID',
    `batch_code` varchar(255) NULL COMMENT '批次号',
    `warehouse_id` bigint NULL COMMENT '仓库 ID',
    `location_id` bigint NULL COMMENT '库区 ID',
    `area_id` bigint NULL COMMENT '库位 ID',
    `transaction_time` datetime NULL COMMENT '事务发生时间',
    `erp_time` datetime NULL COMMENT 'ERP 账期',
    `receipt_time` datetime NULL COMMENT '入库时间',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 库存事务流水';

-- ----------------------------
-- mes_wm_transfer (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_transfer` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '转移单编号',
    `name` varchar(255) NULL COMMENT '转移单名称',
    `type` tinyint NULL COMMENT '转移单类型',
    `delivery_flag` bit(1) NULL COMMENT '是否配送',
    `recipient_name` varchar(255) NULL COMMENT '收货人',
    `recipient_telephone` varchar(255) NULL COMMENT '联系方式',
    `destination_address` varchar(255) NULL COMMENT '目的地',
    `carrier` varchar(255) NULL COMMENT '承运商',
    `shipping_number` varchar(255) NULL COMMENT '运输单号',
    `confirm_flag` bit(1) NULL COMMENT '是否已确认',
    `transfer_date` datetime NULL COMMENT '转移日期',
    `status` tinyint NULL COMMENT '状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 转移单';

-- ----------------------------
-- mes_wm_transfer_detail (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_transfer_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `line_id` bigint NULL COMMENT '转移单行编号',
    `transfer_id` bigint NULL COMMENT '转移单编号',
    `item_id` bigint NULL COMMENT '物料编号',
    `quantity` decimal(24,6) NULL COMMENT '上架数量',
    `batch_id` bigint NULL COMMENT '批次编号',
    `to_warehouse_id` bigint NULL COMMENT '移入仓库编号',
    `to_location_id` bigint NULL COMMENT '移入库区编号',
    `to_area_id` bigint NULL COMMENT '移入库位编号',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 调拨明细';

-- ----------------------------
-- mes_wm_transfer_line (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_transfer_line` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `transfer_id` bigint NULL COMMENT '转移单编号',
    `material_stock_id` bigint NULL COMMENT '库存记录编号',
    `item_id` bigint NULL COMMENT '物料编号',
    `quantity` decimal(24,6) NULL COMMENT '转移数量',
    `batch_id` bigint NULL COMMENT '批次编号',
    `from_warehouse_id` bigint NULL COMMENT '移出仓库编号',
    `from_location_id` bigint NULL COMMENT '移出库区编号',
    `from_area_id` bigint NULL COMMENT '移出库位编号',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 转移单行';

-- ----------------------------
-- mes_wm_warehouse (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_warehouse` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '仓库编码',
    `name` varchar(255) NULL COMMENT '仓库名称',
    `address` varchar(255) NULL COMMENT '仓库地址',
    `area` decimal(24,6) NULL COMMENT '面积',
    `charge_user_id` bigint NULL COMMENT '负责人用户编号',
    `frozen` bit(1) NULL COMMENT '是否冻结',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 仓库';

-- ----------------------------
-- mes_wm_warehouse_area (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_warehouse_area` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '库位编码',
    `name` varchar(255) NULL COMMENT '库位名称',
    `location_id` bigint NULL COMMENT '库区编号',
    `area` decimal(24,6) NULL COMMENT '面积',
    `max_load` decimal(24,6) NULL COMMENT '最大载重',
    `position_x` int NULL COMMENT '位置 X',
    `position_y` int NULL COMMENT '位置 Y',
    `position_z` int NULL COMMENT '位置 Z',
    `status` tinyint NULL COMMENT '状态',
    `frozen` bit(1) NULL COMMENT '是否冻结',
    `allow_item_mixing` bit(1) NULL COMMENT '是否允许物料混放',
    `allow_batch_mixing` bit(1) NULL COMMENT '是否允许批次混放',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 库位';

-- ----------------------------
-- mes_wm_warehouse_location (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `mes_wm_warehouse_location` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `code` varchar(64) NULL COMMENT '库区编码',
    `name` varchar(255) NULL COMMENT '库区名称',
    `warehouse_id` bigint NULL COMMENT '仓库编号',
    `area` decimal(24,6) NULL COMMENT '面积',
    `frozen` bit(1) NULL COMMENT '是否冻结',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'MES 库区';
