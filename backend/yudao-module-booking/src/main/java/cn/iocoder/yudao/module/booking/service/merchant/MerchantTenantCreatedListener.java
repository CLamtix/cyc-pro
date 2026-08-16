package cn.iocoder.yudao.module.booking.service.merchant;

import cn.iocoder.yudao.module.system.service.tenant.event.TenantCreatedEvent;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * 监听系统租户创建，初始化商家行
 */
@Service
@Slf4j
public class MerchantTenantCreatedListener {

    @Resource
    private MerchantService merchantService;

    @EventListener
    public void onTenantCreated(TenantCreatedEvent event) {
        if (event.getTenantId() == null) {
            return;
        }
        merchantService.initForTenant(event.getTenantId());
        log.info("[onTenantCreated][tenantId={}] 已初始化商家资料", event.getTenantId());
    }

}
