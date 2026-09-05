-- 需求：merchant_code 改为 8 位大写字母+数字；「四个朋友」商户历史码迁移
-- 影响表：rb_merchant
-- 可重复执行：是（幂等更新）

UPDATE `rb_merchant`
SET `merchant_code` = 'P9XK7M2A',
    `short_name`    = '四个朋友'
WHERE `merchant_code` = 'm0000001'
   OR `short_name` = '四个朋友';
