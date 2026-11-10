package cn.iocoder.yudao.module.booking.app.job;

import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.IotCommandDO;
import cn.iocoder.yudao.module.booking.dal.mysql.iot.IotCommandMapper;
import cn.iocoder.yudao.module.booking.enums.IotCommandStatusEnum;
import cn.iocoder.yudao.module.booking.framework.config.BookingIotProperties;
import cn.iocoder.yudao.module.booking.framework.iot.IotCommandExecutor;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物联网指令失败重试：SENT 超时标 TIMEOUT，ACK_FAIL/TIMEOUT 重试 ≤3 次
 */
@Component
@Slf4j
public class IotCommandRetryJob {

    private static final int BATCH_SIZE = 50;

    @Resource
    private IotCommandMapper iotCommandMapper;
    @Resource
    private IotCommandExecutor iotCommandExecutor;
    @Resource
    private BookingIotProperties iotProperties;

    /**
     * 扫描并重试失败指令
     */
    @Scheduled(fixedRate = 30_000)
    @TenantIgnore
    public void retryFailedCommands() {
        // 1. SENT 超时 → TIMEOUT
        LocalDateTime expireAt = LocalDateTime.now().minusSeconds(iotProperties.getSentTimeoutSeconds());
        List<IotCommandDO> sentTimeout = iotCommandMapper.selectSentTimeout(expireAt, BATCH_SIZE);
        if (sentTimeout != null) {
            for (IotCommandDO command : sentTimeout) {
                try {
                    TenantUtils.execute(command.getTenantId(), () -> markTimeout(command.getId()));
                } catch (Exception ex) {
                    log.error("[retryFailedCommands][标记超时失败 commandId={}]", command.getId(), ex);
                }
            }
        }
        // 2. ACK_FAIL / TIMEOUT 且 retry_count &lt; maxRetry → 重新下发
        List<IotCommandDO> retryable = iotCommandMapper.selectRetryable(iotProperties.getMaxRetry(), BATCH_SIZE);
        if (retryable == null || retryable.isEmpty()) {
            return;
        }
        int retried = 0;
        for (IotCommandDO command : retryable) {
            try {
                iotCommandExecutor.execute(command.getId());
                retried++;
            } catch (Exception ex) {
                log.error("[retryFailedCommands][重试失败 commandId={}]", command.getId(), ex);
            }
        }
        log.info("[retryFailedCommands][扫描 {} 条，重试 {} 条]", retryable.size(), retried);
    }

    /**
     * 将 SENT 标为 TIMEOUT
     *
     * @param commandId 指令编号
     */
    private void markTimeout(Long commandId) {
        IotCommandDO latest = iotCommandMapper.selectById(commandId);
        if (latest == null || !IotCommandStatusEnum.SENT.getStatus().equals(latest.getStatus())) {
            return;
        }
        IotCommandDO update = new IotCommandDO();
        update.setId(commandId);
        update.setStatus(IotCommandStatusEnum.TIMEOUT.getStatus());
        update.setFinishedAt(LocalDateTime.now());
        iotCommandMapper.updateById(update);
    }

}
