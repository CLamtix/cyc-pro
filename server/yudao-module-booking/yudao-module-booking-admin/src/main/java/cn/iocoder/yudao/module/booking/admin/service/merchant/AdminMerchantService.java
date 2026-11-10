package cn.iocoder.yudao.module.booking.admin.service.merchant;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCreateReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantUpdateReqVO;

/**
 * 管理端商户：租户内创建、更新、查询与运营注销
 */
public interface AdminMerchantService {

    /**
     * 当前租户创建商户
     *
     * @param reqVO 创建参数
     * @return 商户编号
     */
    Long createMerchant(MerchantCreateReqVO reqVO);

    /**
     * 更新商户（不含地址/config/booking_status）
     *
     * @param reqVO 更新参数
     */
    void updateMerchant(MerchantUpdateReqVO reqVO);

    /**
     * 商户详情
     *
     * @param id 商户编号
     * @return 商户
     */
    MerchantRespVO getMerchant(Long id);

    /**
     * 当前租户商户分页
     *
     * @param reqVO 筛选
     * @return 分页
     */
    PageResult<MerchantRespVO> getMerchantPage(MerchantPageReqVO reqVO);

    /**
     * 运营端注销商户，级联店铺 CANCELLED
     *
     * @param merchantId 商户编号
     */
    void cancelMerchant(Long merchantId);

}
