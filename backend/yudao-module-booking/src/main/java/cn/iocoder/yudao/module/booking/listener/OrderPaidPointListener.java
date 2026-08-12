package cn.iocoder.yudao.module.booking.listener;

import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.event.OrderPaidEvent;
import cn.iocoder.yudao.module.booking.service.point.PointService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 支付成功后赠送积分（biz_id 幂等）
 */
@Component
@Slf4j
public class OrderPaidPointListener {

    @Resource
    private PointService pointService;

    /**
     * 订单支付成功后按实付赠送积分
     *
     * @param event 支付成功事件
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(rollbackFor = Exception.class)
    public void onPaid(OrderPaidEvent event) {
        log.info("[onPaid][赠送积分 orderId={} tenantId={} userId={}]",
                event.getOrderId(), event.getTenantId(), event.getUserId());
        TenantUtils.execute(event.getTenantId(), () -> pointService.rewardByOrder(event.getOrderId()));
    }

}
