package cn.iocoder.yudao.module.booking.service.tenant;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantOpenRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsMerchantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantRespVO;
import cn.iocoder.yudao.module.booking.controller.app.tenant.vo.AppTenantHomeRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;

/**
 * 预约业务租户/商家服务：资料维护、开业/歇业、企业主页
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
     * C 端企业主页聚合
     *
     * @param tenantCode 企业 code
     * @return 主页数据
     */
    AppTenantHomeRespVO getHome(String tenantCode);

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
