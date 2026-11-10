package cn.iocoder.yudao.module.booking.job;

/**
 * 预约定时任务执行门面：供管理端手动触发，由 app 模块实现
 */
public interface BookingJobExecutor {

    /**
     * 关闭超时未支付订单
     */
    void closeExpiredOrders();

    /**
     * 自动开闸与到期完成
     */
    void autoPower();

    /**
     * 重试失败的物联网指令
     */
    void retryIotCommands();

    /**
     * 重试失败的预约短信
     */
    void retrySms();

}
