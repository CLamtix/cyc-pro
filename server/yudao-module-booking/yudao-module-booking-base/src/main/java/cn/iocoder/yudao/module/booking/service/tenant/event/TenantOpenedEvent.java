package cn.iocoder.yudao.module.booking.service.tenant.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 企业开业事件
 */
@Getter
public class TenantOpenedEvent extends ApplicationEvent {

    private final Long tenantId;
    private final String tenantCode;

    /**
     * @param source     事件源
     * @param tenantId   租户编号
     * @param tenantCode 小程序入口 code
     */
    public TenantOpenedEvent(Object source, Long tenantId, String tenantCode) {
        super(source);
        this.tenantId = tenantId;
        this.tenantCode = tenantCode;
    }

}
