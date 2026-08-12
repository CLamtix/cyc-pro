package cn.iocoder.yudao.module.booking.controller.app.payment;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.controller.app.payment.vo.AppPaymentPrepayReqVO;
import cn.iocoder.yudao.module.booking.controller.app.payment.vo.AppPaymentPrepayRespVO;
import cn.iocoder.yudao.module.booking.controller.app.payment.vo.WxPayNotifyAckVO;
import cn.iocoder.yudao.module.booking.service.payment.PaymentService;
import cn.iocoder.yudao.module.booking.service.payment.WxPayNotifyHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * C 端 - 支付预下单与微信回调
 */
@Tag(name = "用户 App - 支付")
@RestController
@RequestMapping("/booking/payments")
@Validated
@TenantIgnore
public class AppPaymentController {

    @Resource
    private PaymentService paymentService;
    @Resource
    private WxPayNotifyHandler wxPayNotifyHandler;

    @PostMapping("/prepay")
    @Operation(summary = "获取小程序支付参数")
    public CommonResult<AppPaymentPrepayRespVO> prepay(@Valid @RequestBody AppPaymentPrepayReqVO reqVO) {
        return success(paymentService.prepay(reqVO.getOrderId()));
    }

    @PostMapping("/wx/notify")
    @PermitAll
    @Operation(summary = "微信支付回调")
    public WxPayNotifyAckVO wxNotify(HttpServletRequest request) {
        return wxPayNotifyHandler.handlePayNotify(request);
    }

    @PostMapping("/wx/refund-notify")
    @PermitAll
    @Operation(summary = "微信退款回调")
    public WxPayNotifyAckVO wxRefundNotify(HttpServletRequest request) {
        return wxPayNotifyHandler.handleRefundNotify(request);
    }

}
