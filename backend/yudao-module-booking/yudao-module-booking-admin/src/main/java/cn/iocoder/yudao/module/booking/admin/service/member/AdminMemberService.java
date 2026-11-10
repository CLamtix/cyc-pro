package cn.iocoder.yudao.module.booking.admin.service.member;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantMemberPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantMemberRespVO;

/**
 * 管理端会员：本企业会员分页
 */
public interface AdminMemberService {

    /**
     * 管理端本企业会员分页
     *
     * @param reqVO 筛选
     * @return 分页
     */
    PageResult<MerchantMemberRespVO> getMerchantPage(MerchantMemberPageReqVO reqVO);

}
