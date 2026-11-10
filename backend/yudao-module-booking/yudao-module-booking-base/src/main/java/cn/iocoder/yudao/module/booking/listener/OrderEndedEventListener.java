package cn.iocoder.yudao.module.booking.listener;

import cn.iocoder.yudao.module.booking.event.OrderEndedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 订单结束监听：先打日志，07/08 批补积分结算与短信
 */
@Component
@Slf4j
public class OrderEndedEventListener {

    /**
     * 订单结束后的占位处理
     *
     * @param event 结束事件
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEnded(OrderEndedEvent event) {
        log.info("[onEnded][orderId={} tenantId={}] 积分结算/短信占位，07/08 批补逻辑",
                event.getOrderId(), event.getTenantId());
    }

}
