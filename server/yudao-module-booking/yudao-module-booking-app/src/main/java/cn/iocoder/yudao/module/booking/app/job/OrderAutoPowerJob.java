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
 * 定时自动开闸 / 关闸：每分钟扫描即将开始的 PAID 与已到期的 PAID/IN_USE
 */
@Component
@Slf4j
public class OrderAutoPowerJob {

    private static final int BATCH_SIZE = 50;

    @Resource
    private OrderMapper orderMapper;
    @Resource
    private OrderService orderService;

    /**
     * 自动开闸与到期完成
     */
    @Scheduled(cron = "0 * * * * ?")
    @TenantIgnore
    public void autoPower() {
        LocalDateTime now = LocalDateTime.now();
        // 1. 先完成已过 endAt 的订单（关闸）
        List<OrderDO> dueComplete = orderMapper.selectDueAutoComplete(now, BATCH_SIZE);
        int completed = 0;
        if (dueComplete != null) {
            for (OrderDO order : dueComplete) {
                try {
                    orderService.autoComplete(order.getId());
                    completed++;
                } catch (Exception ex) {
                    log.error("[autoPower][自动完成失败 orderId={}]", order.getId(), ex);
                }
            }
        }
        // 2. 再给已到 startAt 的 PAID 开闸
        List<OrderDO> dueOn = orderMapper.selectDueAutoPowerOn(now, BATCH_SIZE);
        int powered = 0;
        if (dueOn != null) {
            for (OrderDO order : dueOn) {
                try {
                    orderService.autoPowerOn(order.getId());
                    powered++;
                } catch (Exception ex) {
                    log.error("[autoPower][自动开闸失败 orderId={}]", order.getId(), ex);
                }
            }
        }
        if (completed > 0 || powered > 0) {
            log.info("[autoPower][完成 {} 条，开闸 {} 条]", completed, powered);
        }
    }

}
