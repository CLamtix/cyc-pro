package cn.iocoder.yudao.module.booking.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 订单结束事件（积分结算/短信 listener 占位，07/08 批补逻辑）
 */
@Getter
public class OrderEndedEvent extends ApplicationEvent {

    private final Long orderId;
    private final Long tenantId;
    private final Long userId;

    /**
     * @param source   事件源
     * @param orderId  订单编号
     * @param tenantId 租户编号
     * @param userId   用户编号
     */
    public OrderEndedEvent(Object source, Long orderId, Long tenantId, Long userId) {
        super(source);
        this.orderId = orderId;
        this.tenantId = tenantId;
        this.userId = userId;
    }

}
