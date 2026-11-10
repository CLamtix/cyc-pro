package cn.iocoder.yudao.module.booking.app.service.payment;

import cn.iocoder.yudao.module.booking.app.controller.payment.vo.AppPaymentPrepayRespVO;
import cn.iocoder.yudao.module.booking.app.service.payment.wx.WxPayNotifyResult;

/**
 * 支付服务：预下单、回调确认
 */
public interface PaymentService {

    /**
     * 获取小程序支付参数
     *
     * @param orderId 订单编号
     * @return 调起参数
     */
    AppPaymentPrepayRespVO prepay(Long orderId);

    /**
     * 支付回调成功处理（幂等）
     *
     * @param notify 回调解析结果
     */
    void handlePaySuccess(WxPayNotifyResult notify);

    /**
     * mock 环境确认支付成功（本地联调，不请求微信）
     *
     * @param orderId 订单编号
     */
    void mockConfirm(Long orderId);

}
