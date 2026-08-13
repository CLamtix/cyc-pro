package cn.iocoder.yudao.module.booking.service.sms;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantSmsLogPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantSmsLogRespVO;

/**
 * 预约业务短信：验证码转发 SmsCodeService，通知封装 SmsSendService
 */
public interface BookingSmsService {

    /**
     * 发送短信验证码（写入 system_sms_code）
     *
     * @param mobile 手机号
     * @param scene  场景，如 LOGIN
     */
    void sendSmsCode(String mobile, String scene);

    /**
     * 校验并核销验证码
     *
     * @param mobile 手机号
     * @param scene  场景
     * @param code   验证码
     */
    void verifySmsCode(String mobile, String scene, String code);

    /**
     * 支付成功预约通知
     *
     * @param orderId 订单编号
     */
    void sendOrderPaid(Long orderId);

    /**
     * 扫描 system_sms_log 失败/卡住记录并重试
     *
     * @return 本轮重试条数
     */
    int retryFailedLogs();

    /**
     * 本企业 booking 业务短信记录（只读，不含系统验证码）
     *
     * @param reqVO 筛选
     * @return 分页
     */
    PageResult<MerchantSmsLogRespVO> getMerchantLogPage(MerchantSmsLogPageReqVO reqVO);

}
