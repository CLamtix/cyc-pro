package cn.iocoder.yudao.module.booking.app.job;

import cn.iocoder.yudao.module.booking.job.BookingJobExecutor;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 预约定时任务执行门面：委托给 app 内已有 Job
 */
@Service
public class BookingJobExecutorImpl implements BookingJobExecutor {

    @Resource
    private OrderTimeoutCloseJob orderTimeoutCloseJob;
    @Resource
    private OrderAutoPowerJob orderAutoPowerJob;
    @Resource
    private IotCommandRetryJob iotCommandRetryJob;
    @Resource
    private BookingSmsRetryJob bookingSmsRetryJob;

    /**
     * 关闭超时未支付订单
     */
    @Override
    public void closeExpiredOrders() {
        orderTimeoutCloseJob.closeExpiredOrders();
    }

    /**
     * 自动开闸与到期完成
     */
    @Override
    public void autoPower() {
        orderAutoPowerJob.autoPower();
    }

    /**
     * 重试失败的物联网指令
     */
    @Override
    public void retryIotCommands() {
        iotCommandRetryJob.retryFailedCommands();
    }

    /**
     * 重试失败的预约短信
     */
    @Override
    public void retrySms() {
        bookingSmsRetryJob.retryFailed();
    }

}
