package cn.iocoder.yudao.module.booking.listener;

import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.event.OrderPaidEvent;
import cn.iocoder.yudao.module.booking.service.sms.BookingSmsService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 支付成功后发送预约成功短信
 */
@Component
@Slf4j
public class OrderPaidSmsListener {

    @Resource
    private BookingSmsService bookingSmsService;

    /**
     * 订单支付成功后异步发短信
     *
     * @param event 支付成功事件
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPaid(OrderPaidEvent event) {
        log.info("[onPaid][预约成功短信 orderId={} tenantId={} userId={}]",
                event.getOrderId(), event.getTenantId(), event.getUserId());
        TenantUtils.execute(event.getTenantId(), () -> bookingSmsService.sendOrderPaid(event.getOrderId()));
    }

}
