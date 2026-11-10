package cn.iocoder.yudao.module.booking.service.shop;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.shop.ShopMapper;
import cn.iocoder.yudao.module.booking.enums.BookingStatusEnum;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.util.BookingCodeGenerator;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
import cn.iocoder.yudao.module.system.dal.mysql.tenant.TenantMapper;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.*;

/**
 * 店铺基础能力实现
 */
@Service
@Validated
public class ShopServiceImpl implements ShopService {

    @Resource
    private ShopMapper shopMapper;
    @Resource
    private TenantMapper tenantMapper;
    @Resource
    private BookingCodeGenerator bookingCodeGenerator;
    @Resource
    @Lazy
    private MerchantService merchantService;

    @Override
    public String generateShopCode() {
        return bookingCodeGenerator.nextShopCode();
    }

    @Override
    public ShopDO getByShopCode(String shopCode) {
        if (StrUtil.isBlank(shopCode)) {
            return null;
        }
        return TenantUtils.executeIgnore(() -> shopMapper.selectByShopCode(shopCode));
    }

    @Override
    public ShopDO getRequired(Long id) {
        ShopDO shop = TenantUtils.executeIgnore(() -> shopMapper.selectById(id));
        if (shop == null) {
            throw exception(SHOP_NOT_EXISTS);
        }
        return shop;
    }

    @Override
    public ShopDO getFirstByMerchantId(Long merchantId) {
        if (merchantId == null) {
            return null;
        }
        return TenantUtils.executeIgnore(() -> shopMapper.selectFirstByMerchantId(merchantId));
    }

    @Override
    public void validateShopAvailable(ShopDO shop) {
        if (shop == null) {
            throw exception(SHOP_NOT_EXISTS);
        }
        if (BookingStatusEnum.CANCELLED.getStatus().equals(shop.getBookingStatus())) {
            throw exception(SHOP_CANCELLED);
        }
        if (BookingStatusEnum.CLOSED.getStatus().equals(shop.getBookingStatus())) {
            throw exception(SHOP_CLOSED);
        }
        if (!BookingStatusEnum.OPEN.getStatus().equals(shop.getBookingStatus())) {
            throw exception(SHOP_NOT_OPEN);
        }
        MerchantDO merchant = merchantService.getRequired(shop.getMerchantId());
        if (BookingStatusEnum.CANCELLED.getStatus().equals(merchant.getStatus())) {
            throw exception(MERCHANT_CANCELLED);
        }
        TenantDO tenant = TenantUtils.executeIgnore(() -> tenantMapper.selectById(shop.getTenantId()));
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        if (CommonStatusEnum.isDisable(tenant.getStatus())) {
            throw exception(TENANT_DISABLED);
        }
    }

}
