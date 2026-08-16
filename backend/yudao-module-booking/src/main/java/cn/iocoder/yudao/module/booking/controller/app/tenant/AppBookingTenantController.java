package cn.iocoder.yudao.module.booking.controller.app.tenant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.controller.app.tenant.vo.AppTenantHomeRespVO;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * C 端 - 企业主页（兼容旧路径，委托店铺主页）。
 * <p>
 * 类名避开 system 模块的 {@code AppTenantController}，防止 Spring Bean 名冲突。
 *
 * @deprecated 请改用 {@link cn.iocoder.yudao.module.booking.controller.app.shop.AppShopController}
 */
@Deprecated
@Tag(name = "用户 App - 企业主页（兼容）")
@RestController
@RequestMapping("/booking/tenant")
@Validated
public class AppBookingTenantController {

    @Resource
    private BookingTenantService bookingTenantService;

    @GetMapping("/home")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "企业主页聚合（兼容，请改用 /booking/shop/home）")
    @Parameter(name = "code", description = "shopCode 或旧企业码", required = true)
    public CommonResult<AppTenantHomeRespVO> getHome(@RequestParam("code") @NotEmpty String code) {
        return success(bookingTenantService.getHome(code));
    }

}
