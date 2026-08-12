package cn.iocoder.yudao.module.booking.listener;

import cn.iocoder.yudao.module.booking.event.OrderPaidEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 支付成功监听：先打日志，07/08 批补积分赠送与短信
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
        log.info("[onPaid][orderId={} tenantId={} userId={}] 积分赠送/短信占位，07/08 批补逻辑",
                event.getOrderId(), event.getTenantId(), event.getUserId());
    }

}
