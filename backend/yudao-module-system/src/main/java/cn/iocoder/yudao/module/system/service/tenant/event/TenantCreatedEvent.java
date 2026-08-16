package cn.iocoder.yudao.module.system.service.tenant.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 普通租户创建完成事件（booking 模块监听并初始化商家行）
 */
@Getter
public class TenantCreatedEvent extends ApplicationEvent {

    private final Long tenantId;

    public TenantCreatedEvent(Object source, Long tenantId) {
        super(source);
        this.tenantId = tenantId;
    }

}
