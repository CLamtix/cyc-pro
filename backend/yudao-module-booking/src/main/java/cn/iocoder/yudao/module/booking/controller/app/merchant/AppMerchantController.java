package cn.iocoder.yudao.module.booking.controller.app.merchant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.controller.app.merchant.vo.AppMerchantShopsRespVO;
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
 * C 端 - 商户选店（merchant_code）
 */
@Tag(name = "用户 App - 商户选店")
@RestController
@RequestMapping("/booking/merchant")
@Validated
public class AppMerchantController {

    @Resource
    private BookingTenantService bookingTenantService;

    @GetMapping("/shops")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "商户下可预约店铺列表")
    @Parameter(name = "code", description = "商户 merchantCode", required = true)
    public CommonResult<AppMerchantShopsRespVO> listShops(@RequestParam("code") @NotEmpty String code) {
        return success(bookingTenantService.getMerchantShops(code));
    }

}
