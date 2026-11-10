package cn.iocoder.yudao.module.booking.admin.service.cs;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsMessageCreateReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsMessagePageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsMessageRespVO;

/**
 * 管理端客服消息：客服回复与分页拉取
 */
public interface AdminCsMessageService {

    /**
     * 管理端回复
     *
     * @param reqVO 消息
     * @return 消息
     */
    MerchantCsMessageRespVO createStaffMessage(MerchantCsMessageCreateReqVO reqVO);

    /**
     * 管理端拉消息
     *
     * @param reqVO 分页
     * @return 分页
     */
    PageResult<MerchantCsMessageRespVO> getMerchantPage(MerchantCsMessagePageReqVO reqVO);

}
