package cn.iocoder.yudao.module.booking.controller.app.sms;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.controller.app.sms.vo.AppSmsCodeSendReqVO;
import cn.iocoder.yudao.module.booking.controller.app.sms.vo.AppSmsCodeVerifyReqVO;
import cn.iocoder.yudao.module.booking.service.sms.BookingSmsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * C 端 - 短信验证码，转发 SmsCodeService
 */
@Tag(name = "用户 App - 短信验证码")
@RestController
@RequestMapping("/booking/sms")
@Validated
@TenantIgnore
public class AppSmsController {

    @Resource
    private BookingSmsService bookingSmsService;

    @PostMapping("/code")
    @PermitAll
    @Operation(summary = "发送验证码")
    public CommonResult<Boolean> sendCode(@Valid @RequestBody AppSmsCodeSendReqVO reqVO) {
        bookingSmsService.sendSmsCode(reqVO.getMobile(), reqVO.getScene());
        return success(true);
    }

    @PostMapping("/code/verify")
    @PermitAll
    @Operation(summary = "校验验证码")
    public CommonResult<Boolean> verifyCode(@Valid @RequestBody AppSmsCodeVerifyReqVO reqVO) {
        bookingSmsService.verifySmsCode(reqVO.getMobile(), reqVO.getScene(), reqVO.getCode());
        return success(true);
    }

}
