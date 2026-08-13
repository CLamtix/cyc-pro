package cn.iocoder.yudao.module.booking.service.cs;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantCsMessageCreateReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantCsMessagePageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantCsMessageRespVO;
import cn.iocoder.yudao.module.booking.controller.app.cs.vo.AppCsMessageCreateReqVO;
import cn.iocoder.yudao.module.booking.controller.app.cs.vo.AppCsMessagePageReqVO;
import cn.iocoder.yudao.module.booking.controller.app.cs.vo.AppCsMessageRespVO;

/**
 * 客服消息：用户发送、客服回复、分页拉取
 */
public interface CsMessageService {

    /**
     * C 端发消息
     *
     * @param tenantCode 企业 code
     * @param reqVO      消息
     * @return 消息
     */
    AppCsMessageRespVO createUserMessage(String tenantCode, AppCsMessageCreateReqVO reqVO);

    /**
     * C 端拉消息
     *
     * @param tenantCode 企业 code
     * @param reqVO      分页
     * @return 分页
     */
    PageResult<AppCsMessageRespVO> getAppPage(String tenantCode, AppCsMessagePageReqVO reqVO);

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
