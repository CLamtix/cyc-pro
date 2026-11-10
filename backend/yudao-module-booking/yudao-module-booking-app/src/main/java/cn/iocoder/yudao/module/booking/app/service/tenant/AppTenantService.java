package cn.iocoder.yudao.module.booking.app.service.tenant;

import cn.iocoder.yudao.module.booking.app.controller.entry.vo.AppEntryResolveRespVO;
import cn.iocoder.yudao.module.booking.app.controller.merchant.vo.AppMerchantShopsRespVO;
import cn.iocoder.yudao.module.booking.app.controller.shop.vo.AppShopHomeRespVO;
import cn.iocoder.yudao.module.booking.app.controller.tenant.vo.AppTenantHomeRespVO;

/**
 * C 端店铺主页、商户选店与入口码解析
 */
public interface AppTenantService {

    /**
     * C 端店铺主页聚合（主路径）
     *
     * @param entryCode shopCode 或兼容旧企业码
     * @return 主页数据
     */
    AppShopHomeRespVO getShopHome(String entryCode);

    /**
     * C 端企业主页聚合（兼容旧路径，委托 {@link #getShopHome}）
     *
     * @param tenantCode 企业 code / shopCode
     * @return 主页数据（字段仍为 tenant）
     * @deprecated 请改用 {@link #getShopHome(String)}
     */
    @Deprecated
    AppTenantHomeRespVO getHome(String tenantCode);

    /**
     * 商户码选店列表
     *
     * @param merchantCode 商户入口码
     * @return 商户信息与店铺列表
     */
    AppMerchantShopsRespVO getMerchantShops(String merchantCode);

    /**
     * 解析入口码：SHOP / MERCHANT
     *
     * @param code shopCode、merchantCode 或旧企业码
     * @return 解析结果
     */
    AppEntryResolveRespVO resolveEntry(String code);

}
