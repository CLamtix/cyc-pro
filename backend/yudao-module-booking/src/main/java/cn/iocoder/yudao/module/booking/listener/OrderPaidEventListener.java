package cn.iocoder.yudao.module.booking.listener;

import cn.iocoder.yudao.module.booking.event.OrderPaidEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 支付成功监听：短信等后续批次补逻辑（积分见 OrderPaidPointListener）
 */
@Component
@Slf4j
public class OrderPaidEventListener {

    /**
     * 订单支付成功后的占位处理
     *
     * @param event 支付成功事件
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPaid(OrderPaidEvent event) {
        log.info("[onPaid][orderId={} tenantId={} userId={}] 短信占位，08 批补逻辑",
                event.getOrderId(), event.getTenantId(), event.getUserId());
    }

}
