package cn.iocoder.yudao.module.booking.service.shop;

import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.util.BookingCodeGenerator;

/**
 * 店铺基础能力：生成入口码、查询与对外可用性校验
 */
public interface ShopService {

    /**
     * 生成唯一 shop_code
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

    /**
     * 按主键查询，不存在抛错
     *
     * @param id 店铺编号
     * @return 店铺
     */
    ShopDO getRequired(Long id);

    /**
     * 商户下首家店（创建时间最早；兼容旧 1:1）
     *
     * @param merchantId 商户编号
     * @return 店铺，可空
     */
    ShopDO getFirstByMerchantId(Long merchantId);

    /**
     * 校验店铺可对外服务：租户启用 + 店 OPEN + 商户未注销
     *
     * @param shop 店铺
     */
    void validateShopAvailable(ShopDO shop);

}
