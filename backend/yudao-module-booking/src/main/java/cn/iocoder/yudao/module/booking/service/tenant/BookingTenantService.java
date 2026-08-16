package cn.iocoder.yudao.module.booking.service.tenant;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantOpenRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsMerchantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantRespVO;
import cn.iocoder.yudao.module.booking.controller.app.entry.vo.AppEntryResolveRespVO;
import cn.iocoder.yudao.module.booking.controller.app.merchant.vo.AppMerchantShopsRespVO;
import cn.iocoder.yudao.module.booking.controller.app.shop.vo.AppShopHomeRespVO;
import cn.iocoder.yudao.module.booking.controller.app.tenant.vo.AppTenantHomeRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;

/**
 * 预约业务租户/商家服务：资料维护、开业/歇业、C 端入口
 * <p>P7：主入口为 shop / merchant；旧 tenant 路径仅兼容。
 */
public interface BookingTenantService {

    /**
     * 获取当前登录租户的企业资料
     *
     * @return 企业资料
     */
    MerchantTenantRespVO getProfile();

    /**
     * 更新当前租户商家资料与主页配置
     *
     * @param reqVO 更新请求
     */
    void updateProfile(MerchantTenantUpdateProfileReqVO reqVO);

    /**
     * 开业：生成 tenant_code，booking_status=OPEN
     *
     * @return 开业结果
     */
    MerchantTenantOpenRespVO open();

    /**
     * 歇业：booking_status=CLOSED
     */
    void close();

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

    /**
     * 运营端：商家 booking 状态分页（忽略租户隔离）
     *
     * @param reqVO 筛选
     * @return 分页
     */
    PageResult<OpsTenantRespVO> getOpsBookingPage(OpsTenantPageReqVO reqVO);

    /**
     * 运营端：商家资料详情
     *
     * @param tenantId 租户编号
     * @return 商家资料
     */
    MerchantTenantRespVO getOpsProfile(Long tenantId);

    /**
     * 运营端代维商家资料
     *
     * @param reqVO 更新请求
     */
    void updateOpsProfile(OpsMerchantUpdateProfileReqVO reqVO);

    /**
     * 运营端强制歇业：booking_status=CLOSED
     *
     * @param tenantId 目标租户
     */
    void forceClose(Long tenantId);

}
