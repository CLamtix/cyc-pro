package cn.iocoder.yudao.module.booking.service.shop;

import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.util.BookingCodeGenerator;

/**
 * 店铺 Service（P2：仅码生成；CRUD 见 P3）
 */
public interface ShopService {

    /**
     * 生成唯一 shop_code（供创建店铺使用）
     *
     * @return 8 位店铺入口码
     * @see BookingCodeGenerator#nextShopCode()
     */
    String generateShopCode();

    /**
     * 按 shop_code 查询
     *
     * @param shopCode 店铺入口码
     * @return 店铺，可空
     */
    ShopDO getByShopCode(String shopCode);

}
