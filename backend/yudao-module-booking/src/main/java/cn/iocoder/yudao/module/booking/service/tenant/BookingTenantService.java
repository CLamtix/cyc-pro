package cn.iocoder.yudao.module.booking.service.tenant;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantOpenRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantRespVO;
import cn.iocoder.yudao.module.booking.controller.app.tenant.vo.AppTenantHomeRespVO;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;

/**
 * 预约业务租户服务：资料维护、开业/歇业、企业主页
 */
public interface BookingTenantService {

    /**
     * 获取当前登录租户的企业资料
     *
     * @return 企业资料
     */
    MerchantTenantRespVO getProfile();

    /**
     * 更新当前租户资料与主页配置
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
     * 按 code 查询租户（忽略租户隔离）
     *
     * @param tenantCode 企业 code
     * @return 租户，不存在返回 null
     */
    TenantDO getByTenantCode(String tenantCode);

    /**
     * 校验租户已开业，否则抛 20002/20003
     *
     * @param tenant 租户
     */
    void validateOpen(TenantDO tenant);

    /**
     * 运营端：带 booking_status / tenant_code 的租户分页（忽略租户隔离）
     *
     * @param reqVO 筛选
     * @return 分页
     */
    PageResult<OpsTenantRespVO> getOpsBookingPage(OpsTenantPageReqVO reqVO);

    /**
     * 运营端强制歇业：booking_status=CLOSED
     *
     * @param tenantId 目标租户
     */
    void forceClose(Long tenantId);

}
