-- ----------------------------
-- 商城（商品/营销/交易）模块建表脚本（缺失表补全）
-- 共 49 张表
-- 说明：h2-test-sql=由模块测试 SQL 转换；do-generated=由 DO 类字段推断生成
-- ----------------------------

-- ----------------------------
-- product_brand (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `product_brand` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '品牌编号',
    `name` varchar(255) NULL COMMENT '品牌名称',
    `pic_url` varchar(1024) NULL COMMENT '品牌图片',
    `sort` int NULL COMMENT '品牌排序',
    `description` varchar(255) NULL COMMENT '品牌描述',
    `status` tinyint NULL COMMENT '状态',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品品牌';

-- ----------------------------
-- product_browse_history (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `product_browse_history` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录编号',
    `spu_id` bigint NULL COMMENT '商品 SPU 编号',
    `user_id` bigint NULL COMMENT '用户编号',
    `user_deleted` bit(1) NULL COMMENT '用户是否删除',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品浏览记录';

-- ----------------------------
-- product_category (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `product_category` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类编号',
    `parent_id` bigint NULL COMMENT '父分类编号',
    `name` varchar(255) NULL COMMENT '分类名称',
    `pic_url` varchar(1024) NULL COMMENT '移动端分类图',
    `sort` int NULL COMMENT '分类排序',
    `status` tinyint NULL COMMENT '开启状态',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品分类';

-- ----------------------------
-- product_comment (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `product_comment` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论编号，主键自增',
    `user_id` bigint NULL COMMENT '评价人的用户编号',
    `user_nickname` varchar(255) NULL COMMENT '评价人名称',
    `user_avatar` varchar(255) NULL COMMENT '评价人头像',
    `anonymous` bit(1) NULL COMMENT '是否匿名',
    `order_id` bigint NULL COMMENT '交易订单编号',
    `order_item_id` bigint NULL COMMENT '交易订单项编号',
    `spu_id` bigint NULL COMMENT '商品 SPU 编号',
    `spu_name` varchar(255) NULL COMMENT '商品 SPU 名称',
    `sku_id` bigint NULL COMMENT '商品 SKU 编号',
    `sku_pic_url` varchar(1024) NULL COMMENT '商品 SKU 图片地址',
    `sku_properties` varchar(2000) NULL COMMENT '属性数组，JSON 格式',
    `visible` bit(1) NULL COMMENT '是否可见',
    `scores` int NULL COMMENT '评分星级',
    `description_scores` int NULL COMMENT '描述星级',
    `benefit_scores` int NULL COMMENT '服务星级',
    `content` varchar(2000) NULL COMMENT '评论内容',
    `pic_urls` varchar(2000) NULL COMMENT '评论图片地址数组',
    `reply_status` bit(1) NULL COMMENT '商家是否回复',
    `reply_user_id` bigint NULL COMMENT '回复管理员编号',
    `reply_content` varchar(2000) NULL COMMENT '商家回复内容',
    `reply_time` datetime NULL COMMENT '商家回复时间',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品评论';

-- ----------------------------
-- product_favorite (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `product_favorite` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，主键自增',
    `user_id` bigint NULL COMMENT '用户编号',
    `spu_id` bigint NULL COMMENT '商品 SPU 编号',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品收藏';

-- ----------------------------
-- product_property (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `product_property` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name` varchar(255) NULL COMMENT '名称',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品属性项';

-- ----------------------------
-- product_property_value (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `product_property_value` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    `property_id` bigint NULL COMMENT '属性项的编号',
    `name` varchar(255) NULL COMMENT '名称',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品属性值';

-- ----------------------------
-- product_sku (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `product_sku` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品 SKU 编号，自增',
    `spu_id` bigint NULL COMMENT 'SPU 编号',
    `properties` varchar(2000) NULL COMMENT '属性数组，JSON 格式',
    `price` int NULL COMMENT '商品价格，单位：分',
    `market_price` int NULL COMMENT '市场价，单位：分',
    `cost_price` int NULL COMMENT '成本价，单位：分',
    `bar_code` varchar(255) NULL COMMENT '商品条码',
    `pic_url` varchar(1024) NULL COMMENT '图片地址',
    `stock` int NULL COMMENT '库存',
    `weight` double NULL COMMENT '商品重量，单位：kg 千克',
    `volume` double NULL COMMENT '商品体积，单位：m^3 平米',
    `first_brokerage_price` int NULL COMMENT '一级分销的佣金，单位：分',
    `second_brokerage_price` int NULL COMMENT '二级分销的佣金，单位：分',
    `sales_count` int NULL COMMENT '商品销量',
    `property_id` bigint NULL COMMENT '属性编号',
    `property_name` varchar(255) NULL COMMENT '属性名字',
    `value_id` bigint NULL COMMENT '属性值编号',
    `value_name` varchar(255) NULL COMMENT '属性值名字',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品 SKU';

-- ----------------------------
-- product_spu (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `product_spu` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品 SPU 编号，自增',
    `name` varchar(255) NULL COMMENT '商品名称',
    `keyword` varchar(255) NULL COMMENT '关键字',
    `introduction` varchar(255) NULL COMMENT '商品简介',
    `description` varchar(255) NULL COMMENT '商品详情',
    `category_id` bigint NULL COMMENT '商品分类编号',
    `brand_id` bigint NULL COMMENT '商品品牌编号',
    `pic_url` varchar(1024) NULL COMMENT '商品封面图',
    `slider_pic_urls` varchar(2000) NULL COMMENT '商品轮播图',
    `sort` int NULL COMMENT '排序字段',
    `status` tinyint NULL COMMENT '商品状态',
    `spec_type` bit(1) NULL COMMENT '规格类型',
    `price` int NULL COMMENT '商品价格，单位使用：分',
    `market_price` int NULL COMMENT '市场价，单位使用：分',
    `cost_price` int NULL COMMENT '成本价，单位使用：分',
    `stock` int NULL COMMENT '库存',
    `delivery_types` varchar(2000) NULL COMMENT '配送方式数组',
    `delivery_template_id` bigint NULL COMMENT '物流配置模板编号',
    `give_integral` int NULL COMMENT '赠送积分',
    `sub_commission_type` bit(1) NULL COMMENT '分销类型',
    `sales_count` int NULL COMMENT '商品销量',
    `virtual_sales_count` int NULL COMMENT '虚拟销量',
    `browse_count` int NULL COMMENT '浏览量',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品 SPU';

-- ----------------------------
-- product_statistics (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `product_statistics` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，主键自增',
    `time` date NULL COMMENT '统计日期',
    `spu_id` bigint NULL COMMENT '商品 SPU 编号',
    `browse_count` int NULL COMMENT '浏览量',
    `browse_user_count` int NULL COMMENT '访客量',
    `favorite_count` int NULL COMMENT '收藏数量',
    `cart_count` int NULL COMMENT '加购数量',
    `order_count` int NULL COMMENT '下单件数',
    `order_pay_count` int NULL COMMENT '支付件数',
    `order_pay_price` int NULL COMMENT '支付金额，单位：分',
    `after_sale_count` int NULL COMMENT '退款件数',
    `after_sale_refund_price` int NULL COMMENT '退款金额，单位：分',
    `browse_convert_percent` int NULL COMMENT '访客支付转化率（百分比）',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商品统计';

-- ----------------------------
-- promotion_article (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_article` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文章管理编号',
    `category_id` bigint NULL COMMENT '分类编号 ArticleCategoryDO#id',
    `spu_id` bigint NULL COMMENT '关联商品编号 ProductSpuDO#id',
    `title` varchar(255) NULL COMMENT '文章标题',
    `author` varchar(255) NULL COMMENT '文章作者',
    `pic_url` varchar(1024) NULL COMMENT '文章封面图片地址',
    `introduction` varchar(255) NULL COMMENT '文章简介',
    `browse_count` int NULL COMMENT '浏览次数',
    `sort` int NULL COMMENT '排序',
    `status` tinyint NULL COMMENT '状态',
    `recommend_hot` bit(1) NULL COMMENT '是否热门(小程序)',
    `recommend_banner` bit(1) NULL COMMENT '是否轮播图(小程序)',
    `content` varchar(2000) NULL COMMENT '文章内容',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '文章管理';

-- ----------------------------
-- promotion_article_category (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_article_category` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文章分类编号',
    `name` varchar(255) NULL COMMENT '文章分类名称',
    `pic_url` varchar(1024) NULL COMMENT '图标地址',
    `status` tinyint NULL COMMENT '状态',
    `sort` int NULL COMMENT '排序',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '文章分类';

-- ----------------------------
-- promotion_banner (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_banner` (
    `id` bigint NULL COMMENT '编号',
    `title` varchar(255) NULL COMMENT '标题',
    `url` varchar(255) NULL COMMENT '跳转链接',
    `pic_url` varchar(1024) NULL COMMENT '图片链接',
    `sort` int NULL COMMENT '排序',
    `status` tinyint NULL COMMENT '状态',
    `position` int NULL COMMENT '定位',
    `memo` varchar(255) NULL COMMENT '备注',
    `browse_count` int NULL COMMENT '点击次数',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'banner';

-- ----------------------------
-- promotion_bargain_activity (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_bargain_activity` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '砍价活动编号',
    `name` varchar(255) NULL COMMENT '砍价活动名称',
    `start_time` datetime NULL COMMENT '活动开始时间',
    `end_time` datetime NULL COMMENT '活动结束时间',
    `status` tinyint NULL COMMENT '活动状态',
    `spu_id` bigint NULL COMMENT '商品 SPU 编号',
    `sku_id` bigint NULL COMMENT '商品 SKU 编号',
    `bargain_first_price` int NULL COMMENT '砍价起始价格，单位：分',
    `bargain_min_price` int NULL COMMENT '砍价底价，单位：分',
    `stock` int NULL COMMENT '砍价库存(剩余库存砍价时扣减)',
    `total_stock` int NULL COMMENT '砍价总库存',
    `help_max_count` int NULL COMMENT '砍价人数',
    `bargain_count` int NULL COMMENT '帮砍次数',
    `total_limit_count` int NULL COMMENT '总限购数量',
    `random_min_price` int NULL COMMENT '用户每次砍价的最小金额，单位：分',
    `random_max_price` int NULL COMMENT '用户每次砍价的最大金额，单位：分',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '砍价活动';

-- ----------------------------
-- promotion_bargain_help (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_bargain_help` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `activity_id` bigint NULL COMMENT '砍价活动编号',
    `record_id` bigint NULL COMMENT '砍价记录编号',
    `user_id` bigint NULL COMMENT '用户编号',
    `reduce_price` int NULL COMMENT '减少价格，单位：分',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '砍价助力';

-- ----------------------------
-- promotion_bargain_record (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_bargain_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `user_id` bigint NULL COMMENT '用户编号',
    `activity_id` bigint NULL COMMENT '砍价活动编号',
    `spu_id` bigint NULL COMMENT '商品 SPU 编号',
    `sku_id` bigint NULL COMMENT '商品 SKU 编号',
    `bargain_first_price` int NULL COMMENT '砍价起始价格，单位：分',
    `bargain_price` int NULL COMMENT '当前砍价，单位：分',
    `status` tinyint NULL COMMENT '砍价状态',
    `end_time` datetime NULL COMMENT '结束时间',
    `order_id` bigint NULL COMMENT '订单编号',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '砍价记录 TODO';

-- ----------------------------
-- promotion_combination_activity (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_combination_activity` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '活动编号',
    `name` varchar(255) NULL COMMENT '拼团名称',
    `spu_id` bigint NULL COMMENT '商品 SPU 编号',
    `total_limit_count` int NULL COMMENT '总限购数量',
    `single_limit_count` int NULL COMMENT '单次限购数量',
    `start_time` datetime NULL COMMENT '开始时间',
    `end_time` datetime NULL COMMENT '结束时间',
    `user_size` int NULL COMMENT '几人团',
    `virtual_group` bit(1) NULL COMMENT '虚拟成团',
    `status` tinyint NULL COMMENT '活动状态',
    `limit_duration` int NULL COMMENT '限制时长（小时）',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '拼团活动';

-- ----------------------------
-- promotion_combination_product (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_combination_product` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `activity_id` bigint NULL COMMENT '拼团活动编号',
    `spu_id` bigint NULL COMMENT '商品 SPU 编号',
    `sku_id` bigint NULL COMMENT '商品 SKU 编号',
    `combination_price` int NULL COMMENT '拼团价格，单位分',
    `activity_status` tinyint NULL COMMENT '拼团商品状态',
    `activity_start_time` datetime NULL COMMENT '活动开始时间点',
    `activity_end_time` datetime NULL COMMENT '活动结束时间点',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '拼团商品';

-- ----------------------------
-- promotion_combination_record (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_combination_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，主键自增',
    `activity_id` bigint NULL COMMENT '拼团活动编号',
    `combination_price` int NULL COMMENT '拼团商品单价',
    `spu_id` bigint NULL COMMENT 'SPU 编号',
    `spu_name` varchar(255) NULL COMMENT '商品名字',
    `pic_url` varchar(1024) NULL COMMENT '商品图片',
    `sku_id` bigint NULL COMMENT 'SKU 编号',
    `count` int NULL COMMENT '购买的商品数量',
    `user_id` bigint NULL COMMENT '用户编号',
    `nickname` varchar(255) NULL COMMENT '用户昵称',
    `avatar` varchar(255) NULL COMMENT '用户头像',
    `head_id` bigint NULL COMMENT '团长编号',
    `status` tinyint NULL COMMENT '开团状态',
    `order_id` bigint NULL COMMENT '订单编号',
    `user_size` int NULL COMMENT '开团需要人数',
    `user_count` int NULL COMMENT '已加入拼团人数',
    `virtual_group` bit(1) NULL COMMENT '是否虚拟成团',
    `expire_time` datetime NULL COMMENT '过期时间',
    `start_time` datetime NULL COMMENT '开始时间 (订单付款后开始的时间)',
    `end_time` datetime NULL COMMENT '结束时间（成团时间/失败时间）',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '拼团记录';

-- ----------------------------
-- promotion_coupon (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_coupon` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '优惠劵编号',
    `template_id` bigint NULL COMMENT '优惠劵模板编号',
    `name` varchar(255) NULL COMMENT '优惠劵名',
    `status` tinyint NULL COMMENT '优惠码状态',
    `user_id` bigint NULL COMMENT '用户编号',
    `take_type` tinyint NULL COMMENT '领取类型',
    `use_price` int NULL COMMENT '是否设置满多少金额可用，单位：分',
    `valid_start_time` datetime NULL COMMENT '生效开始时间',
    `valid_end_time` datetime NULL COMMENT '生效结束时间',
    `product_scope` int NULL COMMENT '商品范围',
    `product_scope_values` varchar(2000) NULL COMMENT '商品范围编号的数组',
    `discount_type` tinyint NULL COMMENT '折扣类型',
    `discount_percent` int NULL COMMENT '折扣百分比',
    `discount_price` int NULL COMMENT '优惠金额，单位：分',
    `discount_limit_price` int NULL COMMENT '折扣上限，仅在',
    `use_order_id` bigint NULL COMMENT '使用订单号',
    `use_time` datetime NULL COMMENT '使用时间',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '优惠劵';

-- ----------------------------
-- promotion_coupon_template (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_coupon_template` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '模板编号，自增唯一',
    `name` varchar(255) NULL COMMENT '优惠劵名',
    `description` varchar(255) NULL COMMENT '优惠券说明',
    `status` tinyint NULL COMMENT '状态',
    `total_count` int NULL COMMENT '发放数量',
    `take_limit_count` int NULL COMMENT '每人限领个数',
    `take_type` tinyint NULL COMMENT '领取方式',
    `use_price` int NULL COMMENT '是否设置满多少金额可用，单位：分',
    `product_scope` int NULL COMMENT '商品范围',
    `product_scope_values` varchar(2000) NULL COMMENT '商品范围编号的数组',
    `validity_type` tinyint NULL COMMENT '生效日期类型',
    `valid_start_time` datetime NULL COMMENT '固定日期 - 生效开始时间',
    `valid_end_time` datetime NULL COMMENT '固定日期 - 生效结束时间',
    `fixed_start_term` int NULL COMMENT '领取日期 - 开始天数',
    `fixed_end_term` int NULL COMMENT '领取日期 - 结束天数',
    `discount_type` tinyint NULL COMMENT '折扣类型',
    `discount_percent` int NULL COMMENT '折扣百分比',
    `discount_price` int NULL COMMENT '优惠金额，单位：分',
    `discount_limit_price` int NULL COMMENT '折扣上限，仅在',
    `take_count` int NULL COMMENT '领取优惠券的数量',
    `use_count` int NULL COMMENT '使用优惠券的次数',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '优惠劵模板';

-- ----------------------------
-- promotion_discount_activity (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_discount_activity` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '活动编号，主键自增',
    `name` varchar(255) NULL COMMENT '活动标题',
    `status` tinyint NULL COMMENT '状态',
    `start_time` datetime NULL COMMENT '开始时间',
    `end_time` datetime NULL COMMENT '结束时间',
    `remark` varchar(500) NULL COMMENT '备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '限时折扣活动';

-- ----------------------------
-- promotion_discount_product (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_discount_product` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，主键自增',
    `activity_id` bigint NULL COMMENT '限时折扣活动的编号',
    `spu_id` bigint NULL COMMENT '商品 SPU 编号',
    `sku_id` bigint NULL COMMENT '商品 SKU 编号',
    `discount_type` tinyint NULL COMMENT '折扣类型',
    `discount_percent` int NULL COMMENT '折扣百分比',
    `discount_price` int NULL COMMENT '优惠金额，单位：分',
    `activity_name` varchar(255) NULL COMMENT '活动标题',
    `activity_status` tinyint NULL COMMENT '活动状态',
    `activity_start_time` datetime NULL COMMENT '活动开始时间点',
    `activity_end_time` datetime NULL COMMENT '活动结束时间点',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '限时折扣商品';

-- ----------------------------
-- promotion_diy_page (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_diy_page` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '装修页面编号',
    `template_id` bigint NULL COMMENT '装修模板编号',
    `name` varchar(255) NULL COMMENT '页面名称',
    `remark` varchar(500) NULL COMMENT '备注',
    `preview_pic_urls` varchar(2000) NULL COMMENT '预览图，多个逗号分隔',
    `property` varchar(255) NULL COMMENT '页面属性，JSON 格式',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '装修页面';

-- ----------------------------
-- promotion_diy_template (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_diy_template` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '装修模板编号',
    `name` varchar(255) NULL COMMENT '模板名称',
    `used` bit(1) NULL COMMENT '是否使用',
    `used_time` datetime NULL COMMENT '使用时间',
    `remark` varchar(500) NULL COMMENT '备注',
    `preview_pic_urls` varchar(2000) NULL COMMENT '预览图',
    `property` varchar(255) NULL COMMENT 'uni-app 底部导航属性，JSON 格式',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '装修模板';

-- ----------------------------
-- promotion_kefu_conversation (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_kefu_conversation` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `user_id` bigint NULL COMMENT '会话所属用户',
    `last_message_time` datetime NULL COMMENT '最后聊天时间',
    `last_message_content` varchar(2000) NULL COMMENT '最后聊天内容',
    `last_message_content_type` tinyint NULL COMMENT '最后发送的消息类型',
    `admin_pinned` bit(1) NULL COMMENT '管理端置顶',
    `user_deleted` bit(1) NULL COMMENT '用户是否可见',
    `admin_deleted` bit(1) NULL COMMENT '管理员是否可见',
    `admin_unread_message_count` int NULL COMMENT '管理员未读消息数',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '客服会话';

-- ----------------------------
-- promotion_kefu_message (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_kefu_message` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `conversation_id` bigint NULL COMMENT '会话编号',
    `sender_id` bigint NULL COMMENT '发送人编号',
    `sender_type` tinyint NULL COMMENT '发送人类型',
    `receiver_id` bigint NULL COMMENT '接收人编号',
    `receiver_type` tinyint NULL COMMENT '接收人类型',
    `content_type` tinyint NULL COMMENT '消息类型',
    `content` varchar(2000) NULL COMMENT '消息',
    `read_status` bit(1) NULL COMMENT '是/否已读',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '客服消息';

-- ----------------------------
-- promotion_point_activity (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_point_activity` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '积分商城活动编号',
    `spu_id` bigint NULL COMMENT '积分商城活动商品',
    `status` tinyint NULL COMMENT '活动状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `sort` int NULL COMMENT '排序',
    `stock` int NULL COMMENT '积分商城活动库存(剩余库存积分兑换时扣减)',
    `total_stock` int NULL COMMENT '积分商城活动总库存',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '积分商城活动';

-- ----------------------------
-- promotion_point_product (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_point_product` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '积分商城商品编号',
    `activity_id` bigint NULL COMMENT '积分商城活动 id',
    `spu_id` bigint NULL COMMENT '商品 SPU 编号',
    `sku_id` bigint NULL COMMENT '商品 SKU 编号',
    `count` int NULL COMMENT '可兑换次数',
    `point` int NULL COMMENT '所需兑换积分',
    `price` int NULL COMMENT '所需兑换金额，单位：分',
    `stock` int NULL COMMENT '积分商城商品库存',
    `activity_status` tinyint NULL COMMENT '积分商城商品状态',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '积分商城商品';

-- ----------------------------
-- promotion_reward_activity (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_reward_activity` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '活动编号，主键自增',
    `name` varchar(255) NULL COMMENT '活动标题',
    `status` tinyint NULL COMMENT '状态',
    `start_time` datetime NULL COMMENT '开始时间',
    `end_time` datetime NULL COMMENT '结束时间',
    `remark` varchar(500) NULL COMMENT '备注',
    `condition_type` tinyint NULL COMMENT '条件类型',
    `product_scope` int NULL COMMENT '商品范围',
    `product_scope_values` varchar(2000) NULL COMMENT '商品 SPU 编号的数组',
    `rules` varchar(2000) NULL COMMENT '优惠规则的数组',
    `limit` int NULL COMMENT '优惠门槛',
    `discount_price` int NULL COMMENT '优惠价格，单位：分',
    `free_delivery` bit(1) NULL COMMENT '是否包邮',
    `point` int NULL COMMENT '赠送的积分',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '满减送活动';

-- ----------------------------
-- promotion_seckill_activity (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_seckill_activity` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '秒杀活动编号',
    `spu_id` bigint NULL COMMENT '秒杀活动商品',
    `name` varchar(255) NULL COMMENT '秒杀活动名称',
    `status` tinyint NULL COMMENT '活动状态',
    `remark` varchar(500) NULL COMMENT '备注',
    `start_time` datetime NULL COMMENT '活动开始时间',
    `end_time` datetime NULL COMMENT '活动结束时间',
    `sort` int NULL COMMENT '排序',
    `config_ids` varchar(2000) NULL COMMENT '秒杀时段 id',
    `total_limit_count` int NULL COMMENT '总限购数量',
    `single_limit_count` int NULL COMMENT '单次限够数量',
    `stock` int NULL COMMENT '秒杀库存(剩余库存秒杀时扣减)',
    `total_stock` int NULL COMMENT '秒杀总库存',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '秒杀活动';

-- ----------------------------
-- promotion_seckill_config (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_seckill_config` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `name` varchar(255) NULL COMMENT '秒杀时段名称',
    `start_time` varchar(255) NULL COMMENT '开始时间点',
    `end_time` varchar(255) NULL COMMENT '结束时间点',
    `slider_pic_urls` varchar(2000) NULL COMMENT '秒杀轮播图',
    `status` tinyint NULL COMMENT '状态',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '秒杀时段';

-- ----------------------------
-- promotion_seckill_product (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `promotion_seckill_product` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '秒杀参与商品编号',
    `activity_id` bigint NULL COMMENT '秒杀活动 id',
    `config_ids` varchar(2000) NULL COMMENT '秒杀时段 id',
    `spu_id` bigint NULL COMMENT '商品 SPU 编号',
    `sku_id` bigint NULL COMMENT '商品 SKU 编号',
    `seckill_price` int NULL COMMENT '秒杀金额，单位：分',
    `stock` int NULL COMMENT '秒杀库存',
    `activity_status` tinyint NULL COMMENT '秒杀商品状态',
    `activity_start_time` datetime NULL COMMENT '活动开始时间点',
    `activity_end_time` datetime NULL COMMENT '活动结束时间点',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '秒杀参与商品';

-- ----------------------------
-- trade_after_sale (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_after_sale` (
    `id` bigint NULL COMMENT '售后编号，主键自增',
    `no` varchar(64) NULL COMMENT '售后单号',
    `status` tinyint NULL COMMENT '退款状态',
    `way` int NULL COMMENT '售后方式',
    `type` tinyint NULL COMMENT '售后类型',
    `user_id` bigint NULL COMMENT '用户编号',
    `apply_reason` varchar(255) NULL COMMENT '申请原因',
    `apply_description` varchar(255) NULL COMMENT '补充描述',
    `apply_pic_urls` varchar(2000) NULL COMMENT '补充凭证图片',
    `order_id` bigint NULL COMMENT '交易订单编号',
    `order_no` varchar(255) NULL COMMENT '订单流水号',
    `order_item_id` bigint NULL COMMENT '交易订单项编号',
    `spu_id` bigint NULL COMMENT '商品 SPU 编号',
    `spu_name` varchar(255) NULL COMMENT '商品 SPU 名称',
    `sku_id` bigint NULL COMMENT '商品 SKU 编号',
    `properties` varchar(2000) NULL COMMENT '属性数组，JSON 格式',
    `pic_url` varchar(1024) NULL COMMENT '商品图片',
    `count` int NULL COMMENT '退货商品数量',
    `audit_time` datetime NULL COMMENT '审批时间',
    `audit_user_id` bigint NULL COMMENT '审批人',
    `audit_reason` varchar(255) NULL COMMENT '审批备注',
    `refund_price` int NULL COMMENT '退款金额，单位：分。',
    `pay_refund_id` bigint NULL COMMENT '支付退款编号',
    `refund_time` datetime NULL COMMENT '退款时间',
    `logistics_id` bigint NULL COMMENT '退货物流公司编号',
    `logistics_no` varchar(255) NULL COMMENT '退货物流单号',
    `delivery_time` datetime NULL COMMENT '退货时间',
    `receive_time` datetime NULL COMMENT '收货时间',
    `receive_reason` varchar(255) NULL COMMENT '收货备注',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '售后订单，用于处理 {@link TradeOrderDO} 交易订单的退款退货流程';

-- ----------------------------
-- trade_after_sale_log (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_after_sale_log` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `user_id` bigint NULL COMMENT '用户编号',
    `user_type` tinyint NULL COMMENT '用户类型',
    `after_sale_id` bigint NULL COMMENT '售后编号',
    `before_status` tinyint NULL COMMENT '操作前状态',
    `after_status` tinyint NULL COMMENT '操作后状态',
    `operate_type` tinyint NULL COMMENT '操作类型',
    `content` varchar(2000) NULL COMMENT '操作明细',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '交易售后日志';

-- ----------------------------
-- trade_brokerage_record (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_brokerage_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `user_id` bigint NULL COMMENT '用户编号',
    `biz_id` varchar(255) NULL COMMENT '业务编号',
    `biz_type` tinyint NULL COMMENT '业务类型',
    `title` varchar(255) NULL COMMENT '标题',
    `description` varchar(255) NULL COMMENT '说明',
    `price` int NULL COMMENT '金额',
    `total_price` int NULL COMMENT '当前总佣金',
    `status` tinyint NULL COMMENT '状态',
    `frozen_days` int NULL COMMENT '冻结时间（天）',
    `unfreeze_time` datetime NULL COMMENT '解冻时间',
    `source_user_level` int NULL COMMENT '来源用户等级',
    `source_user_id` bigint NULL COMMENT '来源用户编号',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '佣金记录';

-- ----------------------------
-- trade_brokerage_user (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_brokerage_user` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户编号',
    `bind_user_id` bigint NULL COMMENT '推广员编号',
    `bind_user_time` datetime NULL COMMENT '推广员绑定时间',
    `brokerage_enabled` bit(1) NULL COMMENT '是否有分销资格',
    `brokerage_time` datetime NULL COMMENT '成为分销员时间',
    `brokerage_price` int NULL COMMENT '可用佣金',
    `frozen_price` int NULL COMMENT '冻结佣金',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '分销用户';

-- ----------------------------
-- trade_brokerage_withdraw (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_brokerage_withdraw` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `user_id` bigint NULL COMMENT '用户编号',
    `price` int NULL COMMENT '提现金额，单位：分',
    `fee_price` int NULL COMMENT '提现手续费，单位：分',
    `total_price` int NULL COMMENT '当前总佣金，单位：分',
    `type` tinyint NULL COMMENT '提现类型',
    `user_name` varchar(255) NULL COMMENT '提现姓名',
    `user_account` varchar(255) NULL COMMENT '提现账号',
    `qr_code_url` varchar(1024) NULL COMMENT '收款码',
    `bank_name` varchar(255) NULL COMMENT '银行名称',
    `bank_address` varchar(255) NULL COMMENT '开户地址',
    `status` tinyint NULL COMMENT '状态',
    `audit_reason` varchar(255) NULL COMMENT '审核驳回原因',
    `audit_time` datetime NULL COMMENT '审核时间',
    `remark` varchar(500) NULL COMMENT '备注',
    `pay_transfer_id` bigint NULL COMMENT '转账单编号',
    `transfer_channel_code` varchar(255) NULL COMMENT '转账渠道',
    `transfer_time` datetime NULL COMMENT '转账成功时间',
    `transfer_error_msg` varchar(255) NULL COMMENT '转账错误提示',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '佣金提现';

-- ----------------------------
-- trade_cart (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_cart` (
    `id` bigint NULL COMMENT '编号，唯一自增',
    `user_id` bigint NULL COMMENT '用户编号',
    `spu_id` bigint NULL COMMENT '商品 SPU 编号',
    `sku_id` bigint NULL COMMENT '商品 SKU 编号',
    `count` int NULL COMMENT '商品购买数量',
    `selected` bit(1) NULL COMMENT '是否选中',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '购物车的商品信息';

-- ----------------------------
-- trade_config (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_config` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `after_sale_refund_reasons` varchar(2000) NULL COMMENT '售后的退款理由',
    `after_sale_return_reasons` varchar(2000) NULL COMMENT '售后的退货理由',
    `delivery_express_free_enabled` bit(1) NULL COMMENT '是否启用全场包邮',
    `delivery_express_free_price` int NULL COMMENT '全场包邮的最小金额，单位：分',
    `delivery_pick_up_enabled` bit(1) NULL COMMENT '是否开启自提',
    `brokerage_enabled` bit(1) NULL COMMENT '是否启用分佣',
    `brokerage_enabled_condition` int NULL COMMENT '分佣模式',
    `brokerage_bind_mode` int NULL COMMENT '分销关系绑定模式',
    `brokerage_poster_urls` varchar(2000) NULL COMMENT '分销海报图地址数组',
    `brokerage_first_percent` int NULL COMMENT '一级返佣比例',
    `brokerage_second_percent` int NULL COMMENT '二级返佣比例',
    `brokerage_withdraw_min_price` int NULL COMMENT '用户提现最低金额',
    `brokerage_withdraw_fee_percent` int NULL COMMENT '用户提现手续费百分比',
    `brokerage_frozen_days` int NULL COMMENT '佣金冻结时间(天)',
    `brokerage_withdraw_types` varchar(2000) NULL COMMENT '提现方式',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '交易中心配置';

-- ----------------------------
-- trade_delivery_express (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_delivery_express` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，自增',
    `code` varchar(64) NULL COMMENT '快递公司 code',
    `name` varchar(255) NULL COMMENT '快递公司名称',
    `logo` varchar(255) NULL COMMENT '快递公司 logo',
    `sort` int NULL COMMENT '排序',
    `status` tinyint NULL COMMENT '状态',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '快递公司';

-- ----------------------------
-- trade_delivery_express_template (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_delivery_express_template` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，自增',
    `name` varchar(255) NULL COMMENT '模板名称',
    `charge_mode` int NULL COMMENT '配送计费方式',
    `sort` int NULL COMMENT '排序',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '快递运费模板';

-- ----------------------------
-- trade_delivery_express_template_charge (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_delivery_express_template_charge` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，自增',
    `template_id` bigint NULL COMMENT '配送模板编号',
    `area_ids` varchar(2000) NULL COMMENT '配送区域编号列表',
    `charge_mode` int NULL COMMENT '配送计费方式',
    `start_count` double NULL COMMENT '首件数量(件数,重量，或体积)',
    `start_price` int NULL COMMENT '起步价，单位：分',
    `extra_count` double NULL COMMENT '续件数量(件, 重量，或体积)',
    `extra_price` int NULL COMMENT '额外价，单位：分',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '快递运费模板计费配置';

-- ----------------------------
-- trade_delivery_express_template_free (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_delivery_express_template_free` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `template_id` bigint NULL COMMENT '配送模板编号',
    `area_ids` varchar(2000) NULL COMMENT '配送区域编号列表',
    `free_price` int NULL COMMENT '包邮金额，单位：分',
    `free_count` int NULL COMMENT '包邮件数',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '快递运费模板包邮配置';

-- ----------------------------
-- trade_delivery_pick_up_store (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_delivery_pick_up_store` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `name` varchar(255) NULL COMMENT '门店名称',
    `introduction` varchar(255) NULL COMMENT '门店简介',
    `phone` varchar(255) NULL COMMENT '门店手机',
    `area_id` int NULL COMMENT '区域编号',
    `detail_address` varchar(255) NULL COMMENT '门店详细地址',
    `logo` varchar(255) NULL COMMENT '门店 logo',
    `opening_time` time NULL COMMENT '营业开始时间',
    `closing_time` time NULL COMMENT '营业结束时间',
    `latitude` double NULL COMMENT '纬度',
    `longitude` double NULL COMMENT '经度',
    `verify_user_ids` varchar(2000) NULL COMMENT '核销员工用户编号数组',
    `status` tinyint NULL COMMENT '门店状态',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '自提门店';

-- ----------------------------
-- trade_order (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_order` (
    `id` bigint NULL COMMENT '订单编号，主键自增',
    `no` varchar(64) NULL COMMENT '订单流水号',
    `type` tinyint NULL COMMENT '订单类型',
    `terminal` int NULL COMMENT '订单来源',
    `user_id` bigint NULL COMMENT '用户编号',
    `user_ip` varchar(255) NULL COMMENT '用户 IP',
    `user_remark` varchar(255) NULL COMMENT '用户备注',
    `status` tinyint NULL COMMENT '订单状态',
    `product_count` int NULL COMMENT '购买的商品数量',
    `finish_time` datetime NULL COMMENT '订单完成时间',
    `cancel_time` datetime NULL COMMENT '订单取消时间',
    `cancel_type` tinyint NULL COMMENT '取消类型',
    `remark` varchar(500) NULL COMMENT '商家备注',
    `comment_status` bit(1) NULL COMMENT '是否评价',
    `brokerage_user_id` bigint NULL COMMENT '推广人编号',
    `pay_order_id` bigint NULL COMMENT '支付订单编号',
    `pay_status` bit(1) NULL COMMENT '是否已支付',
    `pay_time` datetime NULL COMMENT '付款时间',
    `pay_channel_code` varchar(255) NULL COMMENT '支付渠道',
    `total_price` int NULL COMMENT '商品原价，单位：分',
    `discount_price` int NULL COMMENT '优惠金额，单位：分',
    `delivery_price` int NULL COMMENT '运费金额，单位：分',
    `adjust_price` int NULL COMMENT '订单调价，单位：分',
    `pay_price` int NULL COMMENT '应付金额（总），单位：分',
    `delivery_type` tinyint NULL COMMENT '配送方式',
    `logistics_id` bigint NULL COMMENT '发货物流公司编号',
    `logistics_no` varchar(255) NULL COMMENT '发货物流单号',
    `delivery_time` datetime NULL COMMENT '发货时间',
    `receive_time` datetime NULL COMMENT '收货时间',
    `receiver_name` varchar(255) NULL COMMENT '收件人名称',
    `receiver_mobile` varchar(255) NULL COMMENT '收件人手机',
    `receiver_area_id` int NULL COMMENT '收件人地区编号',
    `receiver_detail_address` varchar(255) NULL COMMENT '收件人详细地址',
    `pick_up_store_id` bigint NULL COMMENT '自提门店编号',
    `pick_up_verify_code` varchar(255) NULL COMMENT '自提核销码',
    `refund_status` tinyint NULL COMMENT '售后状态',
    `refund_price` int NULL COMMENT '退款金额，单位：分',
    `coupon_id` bigint NULL COMMENT '优惠劵编号',
    `coupon_price` int NULL COMMENT '优惠劵减免金额，单位：分',
    `use_point` int NULL COMMENT '使用的积分',
    `point_price` int NULL COMMENT '积分抵扣的金额，单位：分',
    `give_point` int NULL COMMENT '赠送的积分',
    `refund_point` int NULL COMMENT '退还的使用的积分',
    `vip_price` int NULL COMMENT 'VIP 减免金额，单位：分',
    `give_coupon_ids` varchar(2000) NULL COMMENT '赠送的优惠劵编号',
    `seckill_activity_id` bigint NULL COMMENT '秒杀活动编号',
    `bargain_activity_id` bigint NULL COMMENT '砍价活动编号',
    `bargain_record_id` bigint NULL COMMENT '砍价记录编号',
    `combination_activity_id` bigint NULL COMMENT '拼团活动编号',
    `combination_head_id` bigint NULL COMMENT '拼团团长编号',
    `combination_record_id` bigint NULL COMMENT '拼团记录编号',
    `point_activity_id` bigint NULL COMMENT '积分商城活动的编号',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '交易订单';

-- ----------------------------
-- trade_order_item (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_order_item` (
    `id` bigint NULL COMMENT '编号',
    `user_id` bigint NULL COMMENT '用户编号',
    `order_id` bigint NULL COMMENT '订单编号',
    `cart_id` bigint NULL COMMENT '购物车项编号',
    `spu_id` bigint NULL COMMENT '商品 SPU 编号',
    `spu_name` varchar(255) NULL COMMENT '商品 SPU 名称',
    `sku_id` bigint NULL COMMENT '商品 SKU 编号',
    `properties` varchar(2000) NULL COMMENT '属性数组，JSON 格式',
    `pic_url` varchar(1024) NULL COMMENT '商品图片',
    `count` int NULL COMMENT '购买数量',
    `comment_status` bit(1) NULL COMMENT '是否评价',
    `price` int NULL COMMENT '商品原价（单），单位：分',
    `discount_price` int NULL COMMENT '优惠金额（总），单位：分',
    `delivery_price` int NULL COMMENT '运费金额（总），单位：分',
    `adjust_price` int NULL COMMENT '订单调价（总），单位：分',
    `pay_price` int NULL COMMENT '应付金额（总），单位：分',
    `coupon_price` int NULL COMMENT '优惠劵减免金额，单位：分',
    `point_price` int NULL COMMENT '积分抵扣的金额，单位：分',
    `use_point` int NULL COMMENT '使用的积分',
    `give_point` int NULL COMMENT '赠送的积分',
    `vip_price` int NULL COMMENT 'VIP 减免金额，单位：分',
    `after_sale_id` bigint NULL COMMENT '售后单编号',
    `after_sale_status` tinyint NULL COMMENT '售后状态',
    `property_id` bigint NULL COMMENT '属性编号',
    `property_name` varchar(255) NULL COMMENT '属性名字',
    `value_id` bigint NULL COMMENT '属性值编号',
    `value_name` varchar(255) NULL COMMENT '属性值名字',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '交易订单项';

-- ----------------------------
-- trade_order_log (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_order_log` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `user_id` bigint NULL COMMENT '用户编号',
    `user_type` tinyint NULL COMMENT '用户类型',
    `order_id` bigint NULL COMMENT '订单号',
    `before_status` tinyint NULL COMMENT '操作前状态',
    `after_status` tinyint NULL COMMENT '操作后状态',
    `operate_type` tinyint NULL COMMENT '操作类型',
    `content` varchar(2000) NULL COMMENT '订单日志信息',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '订单日志';

-- ----------------------------
-- trade_statistics (do-generated)
-- ----------------------------
CREATE TABLE IF NOT EXISTS `trade_statistics` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，主键自增',
    `time` datetime NULL COMMENT '统计日期',
    `order_create_count` int NULL COMMENT '创建订单数',
    `order_pay_count` int NULL COMMENT '支付订单商品数',
    `order_pay_price` int NULL COMMENT '总支付金额，单位：分',
    `after_sale_count` int NULL COMMENT '退款订单数',
    `after_sale_refund_price` int NULL COMMENT '总退款金额，单位：分',
    `brokerage_settlement_price` int NULL COMMENT '佣金金额（已结算），单位：分',
    `wallet_pay_price` int NULL COMMENT '总支付金额（余额），单位：分',
    `recharge_pay_count` int NULL COMMENT '充值订单数',
    `recharge_pay_price` int NULL COMMENT '充值金额，单位：分',
    `recharge_refund_count` int NULL COMMENT '充值退款订单数',
    `recharge_refund_price` int NULL COMMENT '充值退款金额，单位：分',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '交易统计';
