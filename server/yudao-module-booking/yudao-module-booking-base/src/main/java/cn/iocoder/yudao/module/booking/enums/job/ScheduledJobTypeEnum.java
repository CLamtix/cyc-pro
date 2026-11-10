package cn.iocoder.yudao.module.booking.enums.job;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 可手动触发的定时任务类型
 */
@Getter
@AllArgsConstructor
public enum ScheduledJobTypeEnum {

    ORDER_TIMEOUT_CLOSE("超时未支付关单"),
    ORDER_AUTO_POWER("订单自动开闸/关闸"),
    IOT_COMMAND_RETRY("物联网指令重试"),
    BOOKING_SMS_RETRY("预约短信重试"),
    ACCESS_LOG_CLEAN("访问日志清理"),
    ERROR_LOG_CLEAN("错误日志清理"),
    TOKEN_CLEAN("过期令牌清理");

    /**
     * 中文名称
     */
    private final String name;

}
