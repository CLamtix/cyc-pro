package cn.iocoder.yudao.module.booking.app.job;

import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.booking.dal.mysql.order.OrderMapper;
import cn.iocoder.yudao.module.booking.service.order.OrderService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 超时未支付关单：每 30s 扫描 CREATED 且 pay_expire_at 已过期的订单
 */
@Component
@Slf4j
public class OrderTimeoutCloseJob {

    private static final int BATCH_SIZE = 100;

    @Resource
    private OrderMapper orderMapper;
    @Resource
    private OrderService orderService;

    /**
     * 关闭超时未支付订单
     */
    @Scheduled(fixedRate = 30_000)
    @TenantIgnore
    public void closeExpiredOrders() {
        // 1. 查询 status=CREATED AND pay_expire_at < now LIMIT 100
        List<OrderDO> orders = orderMapper.selectTimeoutCreated(LocalDateTime.now(), BATCH_SIZE);
        if (orders == null || orders.isEmpty()) {
            return;
        }
        // 2. 逐条 orderService.closeTimeout(id)
        int closed = 0;
        for (OrderDO order : orders) {
            try {
                orderService.closeTimeout(order.getId());
                closed++;
            } catch (Exception ex) {
                log.error("[closeExpiredOrders][关单失败 orderId={}]", order.getId(), ex);
            }
        }
        log.info("[closeExpiredOrders][扫描 {} 条，处理 {} 条]", orders.size(), closed);
    }

}
