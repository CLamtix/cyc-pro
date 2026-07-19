-- ----------------------------
-- IM 即时通讯模块建表脚本（缺失表补全）
-- 共 17 张表
-- 说明：h2-test-sql=由模块测试 SQL 转换；do-generated=由 DO 类字段推断生成
-- ----------------------------

-- ----------------------------
-- im_channel (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_channel` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `code` varchar(64) NOT NULL ,
    `name` varchar(64) NOT NULL ,
    `avatar` varchar(512) DEFAULT NULL ,
    `sort` int NOT NULL DEFAULT 0 ,
    `status` tinyint NOT NULL DEFAULT 0 ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_channel_material (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_channel_material` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `channel_id` bigint NOT NULL ,
    `type` tinyint NOT NULL ,
    `title` varchar(128) NOT NULL ,
    `cover_url` varchar(512) DEFAULT NULL ,
    `summary` varchar(255) DEFAULT NULL ,
    `content` clob DEFAULT NULL ,
    `url` varchar(512) DEFAULT NULL ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_channel_message (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_channel_message` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `channel_id` bigint NOT NULL ,
    `material_id` bigint NOT NULL ,
    `type` smallint NOT NULL ,
    `content` varchar(8192) DEFAULT NULL ,
    `receiver_user_ids` text DEFAULT NULL ,
    `send_time` datetime NOT NULL ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_conversation_read (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_conversation_read` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `user_id` bigint NOT NULL ,
    `conversation_type` tinyint NOT NULL ,
    `target_id` bigint NOT NULL ,
    `message_id` bigint NOT NULL ,
    `read_time` datetime NOT NULL ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    CONSTRAINT `uk_im_conversation_read_user_target` UNIQUE (`user_id`, `conversation_type`, `target_id`, `tenant_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_face_pack (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_face_pack` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `name` varchar(64) NOT NULL ,
    `icon` varchar(512) DEFAULT NULL ,
    `sort` int NOT NULL DEFAULT 0 ,
    `status` tinyint NOT NULL ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_face_pack_item (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_face_pack_item` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `pack_id` bigint NOT NULL ,
    `url` varchar(512) NOT NULL ,
    `name` varchar(64) DEFAULT NULL ,
    `width` int NOT NULL DEFAULT 0 ,
    `height` int NOT NULL DEFAULT 0 ,
    `sort` int NOT NULL DEFAULT 0 ,
    `status` tinyint NOT NULL ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_face_user_item (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_face_user_item` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `user_id` bigint NOT NULL ,
    `url` varchar(512) NOT NULL ,
    `name` varchar(64) DEFAULT NULL ,
    `width` int NOT NULL DEFAULT 0 ,
    `height` int NOT NULL DEFAULT 0 ,
    `sort` int NOT NULL DEFAULT 0 ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    CONSTRAINT `uk_im_face_user_item_user_url_deleted` UNIQUE (`user_id`, `url`, `deleted`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_friend (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_friend` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `user_id` bigint NOT NULL ,
    `friend_user_id` bigint NOT NULL ,
    `silent` bit(1) DEFAULT FALSE ,
    `display_name` varchar(64) NOT NULL DEFAULT '' ,
    `add_source` tinyint DEFAULT NULL ,
    `pinned` bit(1) DEFAULT FALSE ,
    `blocked` bit(1) DEFAULT FALSE ,
    `status` tinyint NOT NULL ,
    `add_time` datetime DEFAULT NULL ,
    `delete_time` datetime DEFAULT NULL ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    CONSTRAINT `uk_user_friend` UNIQUE (`user_id`, `friend_user_id`, `tenant_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_friend_request (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_friend_request` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `from_user_id` bigint NOT NULL ,
    `to_user_id` bigint NOT NULL ,
    `handle_result` tinyint NOT NULL DEFAULT 0 ,
    `apply_content` varchar(255) DEFAULT NULL ,
    `handle_content` varchar(255) DEFAULT NULL ,
    `display_name` varchar(64) DEFAULT NULL ,
    `add_source` tinyint DEFAULT NULL ,
    `handle_time` datetime DEFAULT NULL ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    CONSTRAINT `uk_im_friend_request` UNIQUE (`from_user_id`, `to_user_id`, `tenant_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_group (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_group` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `name` varchar(64) NOT NULL ,
    `owner_user_id` bigint NOT NULL ,
    `avatar` varchar(512) DEFAULT NULL ,
    `notice` varchar(2048) DEFAULT NULL ,
    `banned` bit(1) DEFAULT FALSE ,
    `banned_reason` varchar(512) DEFAULT NULL ,
    `banned_time` datetime DEFAULT NULL ,
    `status` tinyint NOT NULL ,
    `dissolved_time` datetime DEFAULT NULL ,
    `muted_all` bit(1) DEFAULT FALSE ,
    `join_approval` bit(1) NOT NULL DEFAULT b'0' ,
    `pinned_message_ids` varchar(128) DEFAULT NULL ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_group_member (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_group_member` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `group_id` bigint NOT NULL ,
    `user_id` bigint NOT NULL ,
    `display_user_name` varchar(64) DEFAULT NULL ,
    `group_remark` varchar(64) DEFAULT NULL ,
    `silent` bit(1) DEFAULT FALSE ,
    `status` tinyint NOT NULL ,
    `role` tinyint NOT NULL DEFAULT 3 ,
    `join_time` datetime DEFAULT NULL ,
    `add_source` tinyint DEFAULT NULL ,
    `inviter_user_id` bigint DEFAULT NULL ,
    `quit_time` datetime DEFAULT NULL ,
    `mute_end_time` datetime DEFAULT NULL ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    CONSTRAINT `uk_im_group_member` UNIQUE (`group_id`, `user_id`, `tenant_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_group_message (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_group_message` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `client_message_id` varchar(64) DEFAULT NULL ,
    `sender_id` bigint NOT NULL ,
    `group_id` bigint NOT NULL ,
    `type` smallint NOT NULL ,
    `content` varchar(8192) DEFAULT NULL ,
    `status` tinyint NOT NULL ,
    `send_time` datetime NOT NULL ,
    `receiver_user_ids` text DEFAULT NULL ,
    `at_user_ids` varchar(1024) DEFAULT NULL ,
    `receipt_status` tinyint NOT NULL DEFAULT 0 ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    CONSTRAINT `uk_im_group_message_sender_client` UNIQUE (`sender_id`, `client_message_id`, `tenant_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_group_request (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_group_request` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `group_id` bigint NOT NULL ,
    `user_id` bigint NOT NULL ,
    `inviter_user_id` bigint DEFAULT NULL ,
    `apply_content` varchar(255) DEFAULT NULL ,
    `add_source` tinyint DEFAULT NULL ,
    `handle_result` tinyint NOT NULL DEFAULT 0 ,
    `handle_user_id` bigint DEFAULT NULL ,
    `handle_content` varchar(255) DEFAULT NULL ,
    `handle_time` datetime DEFAULT NULL ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    CONSTRAINT `uk_im_group_request` UNIQUE (`group_id`, `user_id`, `tenant_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_private_message (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_private_message` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `client_message_id` varchar(64) DEFAULT NULL ,
    `sender_id` bigint NOT NULL ,
    `receiver_id` bigint NOT NULL ,
    `type` smallint NOT NULL ,
    `content` varchar(8192) DEFAULT NULL ,
    `status` tinyint NOT NULL ,
    `receipt_status` tinyint NOT NULL DEFAULT 0 ,
    `send_time` datetime NOT NULL ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    CONSTRAINT `uk_im_private_message_sender_client` UNIQUE (`sender_id`, `client_message_id`, `tenant_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_rtc_call (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_rtc_call` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `room` varchar(64) NOT NULL ,
    `conversation_type` tinyint NOT NULL ,
    `media_type` tinyint NOT NULL ,
    `inviter_user_id` bigint NOT NULL ,
    `group_id` bigint DEFAULT NULL ,
    `status` tinyint NOT NULL ,
    `end_reason` tinyint DEFAULT NULL ,
    `start_time` datetime NOT NULL ,
    `accept_time` datetime DEFAULT NULL ,
    `end_time` datetime DEFAULT NULL ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_rtc_participant (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_rtc_participant` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `call_id` bigint NOT NULL ,
    `room` varchar(64) NOT NULL ,
    `user_id` bigint NOT NULL ,
    `role` tinyint NOT NULL ,
    `status` tinyint NOT NULL ,
    `invite_time` datetime NOT NULL ,
    `accept_time` datetime DEFAULT NULL ,
    `leave_time` datetime DEFAULT NULL ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    CONSTRAINT `uk_im_rtc_participant_room_user` UNIQUE (`room`, `user_id`, `tenant_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';

-- ----------------------------
-- im_sensitive_word (h2-test-sql)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_sensitive_word` (
    `id` bigint NOT NULL AUTO_INCREMENT ,
    `word` varchar(128) NOT NULL ,
    `status` tinyint NOT NULL DEFAULT 0 ,
    `creator` varchar(64) DEFAULT '',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater` varchar(64) DEFAULT '',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` bit(1) NOT NULL DEFAULT b'0',
    `tenant_id` bigint NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    CONSTRAINT `uk_im_sensitive_word` UNIQUE (`word`, `tenant_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编号';
