-- ----------------------------
-- 报表中心模块建表脚本（缺失表补全）
-- 共 1 张表
-- 说明：h2-test-sql=由模块测试 SQL 转换；do-generated=由 DO 类字段推断生成
-- ----------------------------

-- ----------------------------
-- report_go_view_project (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `report_go_view_project` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `name` varchar(255) NOT NULL,
    `pic_url` varchar(255),
    `content` varchar(255),
    `status` varchar(255) NOT NULL,
    `remark` varchar(255),
    `creator` varchar(255) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(255) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'GoView 项目表';
