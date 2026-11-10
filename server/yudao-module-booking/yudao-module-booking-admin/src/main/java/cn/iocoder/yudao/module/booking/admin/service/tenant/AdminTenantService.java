package cn.iocoder.yudao.module.booking.admin.service.tenant;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantTenantOpenRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantTenantRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantTenantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsMerchantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsTenantPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsTenantRespVO;

/**
 * 管理端企业资料、开业歇业与运营巡检
 */
public interface AdminTenantService {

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
