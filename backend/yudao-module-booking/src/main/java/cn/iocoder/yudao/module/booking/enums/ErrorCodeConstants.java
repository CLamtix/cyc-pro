package cn.iocoder.yudao.module.booking.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * Booking 错误码枚举类
 *
 * booking 业务，使用 20000–27999 段，详见 docs/05-api-convention.md §2.1
 */
public interface ErrorCodeConstants {

    // ========== 通用 10000–10999 ==========
    ErrorCode SIGNATURE_INVALID = new ErrorCode(10_004, "签名错误");

    // ========== 租户 / 开业 20000–20999 ==========
    ErrorCode TENANT_NOT_EXISTS = new ErrorCode(20_001, "企业不存在");
    ErrorCode TENANT_NOT_OPEN = new ErrorCode(20_002, "企业未开业");
    ErrorCode TENANT_CLOSED = new ErrorCode(20_003, "企业已歇业");
    ErrorCode TENANT_OPEN_CONDITION_NOT_MET = new ErrorCode(20_004, "开业条件不满足：{}");
    ErrorCode TENANT_ALREADY_OPEN = new ErrorCode(20_005, "企业已开业");
    ErrorCode TENANT_FORCE_CLOSE_NOT_ALLOWED = new ErrorCode(20_006, "系统租户不可强制歇业");
    ErrorCode MERCHANT_SYSTEM_TENANT_NOT_ALLOWED = new ErrorCode(20_007, "系统租户无商家资料");
    ErrorCode BOOKING_CODE_GENERATE_FAILED = new ErrorCode(20_008, "生成业务编码失败：{}");
    ErrorCode TENANT_DISABLED = new ErrorCode(20_009, "租户已停用，店铺不可用");
    ErrorCode MERCHANT_NOT_EXISTS = new ErrorCode(20_010, "商户不存在");
    ErrorCode MERCHANT_CANCELLED = new ErrorCode(20_011, "商户已注销");
    ErrorCode MERCHANT_STATUS_NOT_ALLOWED = new ErrorCode(20_012, "商户状态不允许：{}");
    ErrorCode SHOP_NOT_EXISTS = new ErrorCode(20_013, "店铺不存在");
    ErrorCode SHOP_NOT_OPEN = new ErrorCode(20_014, "店铺未开业");
    ErrorCode SHOP_CLOSED = new ErrorCode(20_015, "店铺已歇业");
    ErrorCode SHOP_ALREADY_OPEN = new ErrorCode(20_016, "店铺已开业");
    ErrorCode SHOP_CANCELLED = new ErrorCode(20_017, "店铺已注销");
    ErrorCode SHOP_OPEN_CONDITION_NOT_MET = new ErrorCode(20_018, "开业条件不满足：{}");
    ErrorCode SHOP_STATUS_NOT_ALLOWED = new ErrorCode(20_019, "店铺状态不允许：{}");
    ErrorCode STAFF_SCOPE_NOT_BOUND = new ErrorCode(20_020, "子账号未绑定商户或店铺");
    ErrorCode STAFF_SCOPE_DENIED = new ErrorCode(20_021, "无权访问该商户或店铺数据");
    ErrorCode WX_LOGIN_FAILED = new ErrorCode(40_102, "微信登录失败");

    // ========== 房间 / 库存 21000–21999 ==========
    ErrorCode ROOM_NOT_EXISTS = new ErrorCode(21_001, "房间不存在");
    ErrorCode ROOM_NOT_ON_SALE = new ErrorCode(21_002, "房间未上架");
    ErrorCode SLOT_NOT_AVAILABLE = new ErrorCode(21_003, "时段不可预约");
    ErrorCode INVENTORY_LOCK_FAILED = new ErrorCode(21_004, "库存锁定失败");
    ErrorCode ROOM_STATUS_NOT_ALLOWED = new ErrorCode(21_005, "房间状态不允许：{}");
    ErrorCode ROOM_HAS_ACTIVE_BUSY = new ErrorCode(21_006, "房间存在占用记录，无法删除");
    ErrorCode ROOM_PRICE_RULE_REQUIRED = new ErrorCode(21_007, "上架前请配置价格规则");

    // ========== 订单 22000–22999 ==========
    ErrorCode ORDER_NOT_EXISTS = new ErrorCode(22_001, "订单不存在");
    ErrorCode ORDER_STATUS_NOT_ALLOWED = new ErrorCode(22_002, "订单状态不允许");
    ErrorCode ORDER_NOT_OWNER = new ErrorCode(22_003, "非本人订单");
    ErrorCode ORDER_TIMEOUT_CLOSED = new ErrorCode(22_004, "订单已超时关闭");
    ErrorCode ORDER_POWER_ON_TOO_EARLY = new ErrorCode(22_005, "未到可开闸时间");
    ErrorCode ORDER_USAGE_ENDED = new ErrorCode(22_006, "已过使用结束时间");

    // ========== 支付 / 退款 23000–23999 ==========
    ErrorCode PAYMENT_CREATE_FAILED = new ErrorCode(23_001, "支付发起失败");
    ErrorCode PAYMENT_STATUS_ABNORMAL = new ErrorCode(23_002, "支付状态异常");
    ErrorCode REFUND_FAILED = new ErrorCode(23_003, "退款失败");
    ErrorCode PAYMENT_AMOUNT_MISMATCH = new ErrorCode(23_004, "金额不匹配");

    // ========== 会员 / 积分 24000–24999 ==========
    ErrorCode MEMBER_NOT_AVAILABLE = new ErrorCode(24_001, "会员不可用");
    ErrorCode POINT_NOT_ENOUGH = new ErrorCode(24_002, "积分不足");
    ErrorCode POINT_DEDUCT_EXCEED_LIMIT = new ErrorCode(24_003, "积分抵扣超限");
    ErrorCode POINT_ADJUST_INVALID = new ErrorCode(24_004, "调账数量不能为 0");

    // ========== 短信 25000–25999 ==========
    ErrorCode SMS_CODE_ERROR = new ErrorCode(25_001, "验证码错误");
    ErrorCode SMS_CODE_EXPIRED = new ErrorCode(25_002, "验证码过期");
    ErrorCode SMS_SEND_FAILED = new ErrorCode(25_003, "短信发送失败");
    ErrorCode SMS_SEND_TOO_FREQUENT = new ErrorCode(25_004, "短信发送过于频繁");

    // ========== 物联网 26000–26999 ==========
    ErrorCode IOT_DEVICE_NOT_EXISTS = new ErrorCode(26_001, "设备不存在");
    ErrorCode IOT_DEVICE_OFFLINE = new ErrorCode(26_002, "设备离线");
    ErrorCode IOT_COMMAND_SEND_FAILED = new ErrorCode(26_003, "指令发送失败");
    ErrorCode IOT_COMMAND_TIMEOUT = new ErrorCode(26_004, "指令执行超时");
    ErrorCode IOT_ROOM_NO_DEVICE = new ErrorCode(26_005, "房间未绑定电闸");

    // ========== 客服 27000–27999 ==========
    ErrorCode CS_SESSION_NOT_EXISTS = new ErrorCode(27_001, "会话不存在");
    ErrorCode CS_SESSION_CLOSED = new ErrorCode(27_002, "会话已关闭");

    // ========== 定时任务 28000–28999 ==========
    ErrorCode SCHEDULED_JOB_TRIGGER_NOT_ALLOWED = new ErrorCode(28_001, "仅系统租户超级管理员可手动触发定时任务");

}
