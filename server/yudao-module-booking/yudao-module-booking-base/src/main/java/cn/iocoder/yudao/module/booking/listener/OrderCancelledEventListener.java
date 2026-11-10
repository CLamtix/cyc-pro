package cn.iocoder.yudao.module.booking.listener;

import cn.iocoder.yudao.module.booking.event.OrderCancelledEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 订单取消监听：先打日志，退款/短信后续批次补
 */
@Component
@Slf4j
public class OrderCancelledEventListener {

    /**
     * 订单取消或超时关单后的占位处理
     *
     * @param event 取消事件
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCancelled(OrderCancelledEvent event) {
        log.info("[onCancelled][orderId={} tenantId={} status={}] 库存已在下单链路释放",
                event.getOrderId(), event.getTenantId(), event.getStatus());
    }

}
