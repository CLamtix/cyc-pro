package cn.iocoder.yudao.module.booking.app.service.payment;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.booking.app.controller.payment.vo.WxPayNotifyAckVO;
import cn.iocoder.yudao.module.booking.app.service.payment.wx.WxPayClient;
import cn.iocoder.yudao.module.booking.app.service.payment.wx.WxPayNotifyResult;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 微信支付 / 退款回调处理
 */
@Component
@Slf4j
public class WxPayNotifyHandler {

    @Resource
    private WxPayClient wxPayClient;
    @Resource
    private PaymentService paymentService;

    /**
     * 处理支付回调
     *
     * @param request HTTP 请求
     * @return 微信应答
     */
    public WxPayNotifyAckVO handlePayNotify(HttpServletRequest request) {
        String body = readBody(request);
        try {
            WxPayNotifyResult result = wxPayClient.parsePayNotify(
                    request.getHeader("Wechatpay-Timestamp"),
                    request.getHeader("Wechatpay-Nonce"),
                    request.getHeader("Wechatpay-Serial"),
                    request.getHeader("Wechatpay-Signature"),
                    body);
            paymentService.handlePaySuccess(result);
            return WxPayNotifyAckVO.success();
        } catch (Exception ex) {
            log.error("[handlePayNotify][支付回调失败]", ex);
            return WxPayNotifyAckVO.fail(StrUtil.blankToDefault(ex.getMessage(), "处理失败"));
        }
    }

    /**
     * 处理退款回调（本批仅占位）
     *
     * @param request HTTP 请求
     * @return 微信应答
     */
    public WxPayNotifyAckVO handleRefundNotify(HttpServletRequest request) {
        String body = readBody(request);
        try {
            String plain = wxPayClient.parseRefundNotify(
                    request.getHeader("Wechatpay-Timestamp"),
                    request.getHeader("Wechatpay-Nonce"),
                    request.getHeader("Wechatpay-Serial"),
                    request.getHeader("Wechatpay-Signature"),
                    body);
            log.info("[handleRefundNotify][退款回调占位] body={}", StrUtil.sub(plain, 0, 500));
            return WxPayNotifyAckVO.success();
        } catch (Exception ex) {
            log.error("[handleRefundNotify][退款回调失败]", ex);
            return WxPayNotifyAckVO.fail(StrUtil.blankToDefault(ex.getMessage(), "处理失败"));
        }
    }

    /**
     * 读取回调原文
     *
     * @param request 请求
     * @return body
     */
    private String readBody(HttpServletRequest request) {
        String body = ServletUtils.getBody(request);
        if (StrUtil.isNotBlank(body)) {
            return body;
        }
        return cn.hutool.extra.servlet.JakartaServletUtil.getBody(request);
    }

}
