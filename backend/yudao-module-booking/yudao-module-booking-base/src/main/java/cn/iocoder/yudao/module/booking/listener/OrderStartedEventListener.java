package cn.iocoder.yudao.module.booking.listener;

import cn.iocoder.yudao.module.booking.event.OrderStartedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 开始使用监听：先打日志，08 批补短信
 */
@Component
@Slf4j
public class OrderStartedEventListener {

    /**
     * 订单开始使用后的占位处理
     *
     * @param event 开始事件
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onStarted(OrderStartedEvent event) {
        log.info("[onStarted][orderId={} tenantId={}] 短信占位，08 批补逻辑",
                event.getOrderId(), event.getTenantId());
    }

}
