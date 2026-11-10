package cn.iocoder.yudao.module.booking.service.tenant;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.enums.BookingStatusEnum;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.service.shop.ShopService;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
import cn.iocoder.yudao.module.system.dal.mysql.tenant.TenantMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.*;

/**
 * 预约业务租户基础能力实现
 */
@Service
@Validated
public class BookingTenantServiceImpl implements BookingTenantService {

    @Resource
    private TenantMapper tenantMapper;
    @Resource
    private MerchantService merchantService;
    @Resource
    private ShopService shopService;

    @Override
    public MerchantDO getByTenantCode(String tenantCode) {
        ShopDO shop = resolveShopByEntryCode(tenantCode);
        if (shop != null) {
            return merchantService.getRequired(shop.getMerchantId());
        }
        return merchantService.getByTenantCode(tenantCode);
    }

    @Override
    public ShopDO resolveShopByEntryCode(String entryCode) {
        if (StrUtil.isBlank(entryCode)) {
            return null;
        }
        ShopDO shop = shopService.getByShopCode(entryCode);
        if (shop != null) {
            return shop;
        }
        MerchantDO merchant = merchantService.getByTenantCode(entryCode);
        if (merchant == null) {
            return null;
        }
        return shopService.getFirstByMerchantId(merchant.getId());
    }

    @Override
    public void validateOpen(MerchantDO merchant) {
        if (merchant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        if (BookingStatusEnum.CANCELLED.getStatus().equals(merchant.getStatus())) {
            throw exception(MERCHANT_CANCELLED);
        }
        TenantDO tenant = TenantUtils.executeIgnore(() -> tenantMapper.selectById(merchant.getTenantId()));
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        if (CommonStatusEnum.isDisable(tenant.getStatus())) {
            throw exception(TENANT_DISABLED);
        }
        ShopDO shop = shopService.getFirstByMerchantId(merchant.getId());
        if (shop != null) {
            shopService.validateShopAvailable(shop);
            return;
        }
        String status = merchant.getBookingStatus();
        if (BookingStatusEnum.CLOSED.getStatus().equals(status)) {
            throw exception(TENANT_CLOSED);
        }
        if (!BookingStatusEnum.OPEN.getStatus().equals(status)) {
            throw exception(TENANT_NOT_OPEN);
        }
    }

}
