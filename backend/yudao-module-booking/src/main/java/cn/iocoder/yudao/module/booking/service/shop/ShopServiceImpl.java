package cn.iocoder.yudao.module.booking.service.shop;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.shop.ShopMapper;
import cn.iocoder.yudao.module.booking.util.BookingCodeGenerator;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 店铺 Service 实现（P2：码生成）
 */
@Service
@Validated
public class ShopServiceImpl implements ShopService {

    @Resource
    private BookingCodeGenerator bookingCodeGenerator;
    @Resource
    private ShopMapper shopMapper;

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

}
