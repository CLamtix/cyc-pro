package cn.iocoder.yudao.module.booking.app.controller.iot;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.app.service.iot.AppIotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 设备回调：回执与心跳，Header 验签，不走用户 JWT
 */
@Tag(name = "用户 App - 物联网回调")
@RestController
@RequestMapping("/booking/iot")
@Validated
@TenantIgnore
public class IotCallbackController {

    public static final String SIGNATURE_HEADER = "X-IoT-Signature";

    @Resource
    private AppIotService appIotService;

    @PostMapping("/callback")
    @PermitAll
    @Operation(summary = "设备指令回执")
    public CommonResult<Boolean> callback(
            @RequestHeader(value = SIGNATURE_HEADER, required = false) String signature,
            HttpServletRequest request) {
        appIotService.handleCallback(signature, ServletUtils.getBody(request));
        return success(true);
    }

    @PostMapping("/heartbeat")
    @PermitAll
    @Operation(summary = "设备心跳")
    public CommonResult<Boolean> heartbeat(
            @RequestHeader(value = SIGNATURE_HEADER, required = false) String signature,
            HttpServletRequest request) {
        appIotService.handleHeartbeat(signature, ServletUtils.getBody(request));
        return success(true);
    }

}
