package cn.iocoder.yudao.module.booking.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 订单取消 / 超时关单事件
 */
@Getter
public class OrderCancelledEvent extends ApplicationEvent {

    private final Long orderId;
    private final Long tenantId;
    private final String status;

    /**
     * @param source   事件源
     * @param orderId  订单编号
     * @param tenantId 租户编号
     * @param status   CANCELLED 或 CLOSED
     */
    public OrderCancelledEvent(Object source, Long orderId, Long tenantId, String status) {
        super(source);
        this.orderId = orderId;
        this.tenantId = tenantId;
        this.status = status;
    }

}
