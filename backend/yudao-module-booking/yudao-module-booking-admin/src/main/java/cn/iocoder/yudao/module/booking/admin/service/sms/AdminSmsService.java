package cn.iocoder.yudao.module.booking.admin.service.sms;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantSmsLogPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantSmsLogRespVO;

/**
 * 管理端短信：本企业业务短信记录
 */
public interface AdminSmsService {

    /**
     * 本企业 booking 业务短信记录（只读，不含系统验证码）
     *
     * @param reqVO 筛选
     * @return 分页
     */
    PageResult<MerchantSmsLogRespVO> getMerchantLogPage(MerchantSmsLogPageReqVO reqVO);

}
