package cn.iocoder.yudao.module.booking.service.tenant;

import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;

/**
 * 预约业务租户基础能力：按入口码查商家、解析店铺、校验开业。
 * <p>P7：主入口为 shop / merchant；旧 tenant 路径仅兼容。
 */
public interface BookingTenantService {

    /**
     * 按 code 查询商家（忽略租户隔离）
     *
     * @param tenantCode 企业 code（兼容旧入口；亦可为 shop_code）
     * @return 商家，不存在返回 null
     */
    MerchantDO getByTenantCode(String tenantCode);

    /**
     * 入口码解析为店铺：优先 shop_code，其次旧 merchant.tenant_code → 默认店
     *
     * @param entryCode shopCode 或兼容旧 tenantCode
     * @return 店铺，不存在返回 null
     */
    ShopDO resolveShopByEntryCode(String entryCode);

    /**
     * 校验商家已开业，否则抛 20002/20003
     *
     * @param merchant 商家
     */
    void validateOpen(MerchantDO merchant);

}
