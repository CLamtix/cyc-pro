package cn.iocoder.yudao.module.booking.app.controller.auth;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.app.controller.auth.vo.AppAuthLoginRespVO;
import cn.iocoder.yudao.module.booking.app.controller.auth.vo.AppAuthRefreshReqVO;
import cn.iocoder.yudao.module.booking.app.controller.auth.vo.AppAuthWxLoginReqVO;
import cn.iocoder.yudao.module.booking.app.service.auth.BookingAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * C 端 - 认证
 */
@Tag(name = "用户 App - 认证")
@RestController
@RequestMapping("/booking/auth")
@Validated
public class AppAuthController {

    @Resource
    private BookingAuthService bookingAuthService;

    @PostMapping("/wx-login")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "微信小程序登录")
    public CommonResult<AppAuthLoginRespVO> wxLogin(@Valid @RequestBody AppAuthWxLoginReqVO reqVO) {
        return success(bookingAuthService.wxLogin(reqVO));
    }

    @PostMapping("/refresh")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "刷新 Token")
    public CommonResult<AppAuthLoginRespVO> refresh(@Valid @RequestBody AppAuthRefreshReqVO reqVO) {
        return success(bookingAuthService.refresh(reqVO.getRefreshToken()));
    }

    @GetMapping("/me")
    @Operation(summary = "当前用户信息")
    public CommonResult<AppAuthLoginRespVO.UserInfo> me() {
        return success(bookingAuthService.getMe());
    }

}
