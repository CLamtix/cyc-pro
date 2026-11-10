package cn.iocoder.yudao.module.booking.admin.service.cs;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsSessionPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsSessionRespVO;

/**
 * 管理端客服会话分页
 */
public interface AdminCsSessionService {

    /**
     * 管理端会话分页
     *
     * @param reqVO 查询
     * @return 分页
     */
    PageResult<MerchantCsSessionRespVO> getMerchantPage(MerchantCsSessionPageReqVO reqVO);

}
