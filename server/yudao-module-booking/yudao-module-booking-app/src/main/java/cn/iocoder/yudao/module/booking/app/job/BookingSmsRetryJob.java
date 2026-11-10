package cn.iocoder.yudao.module.booking.app.job;

import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.service.sms.BookingSmsService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 短信失败重试：扫描 system_sms_log 的 FAILURE / 卡住的 INIT
 */
@Component
@Slf4j
public class BookingSmsRetryJob {

    @Resource
    private BookingSmsService bookingSmsService;

    /**
     * 每 30 秒扫描一次失败记录
     */
    @Scheduled(fixedRate = 30_000)
    @TenantIgnore
    public void retryFailed() {
        try {
            int retried = bookingSmsService.retryFailedLogs();
            if (retried > 0) {
                log.info("[retryFailed][重试 {} 条]", retried);
            }
        } catch (Exception ex) {
            log.error("[retryFailed][扫描失败]", ex);
        }
    }

}
