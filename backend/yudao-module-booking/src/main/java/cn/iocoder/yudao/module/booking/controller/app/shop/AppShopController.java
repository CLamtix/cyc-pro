package cn.iocoder.yudao.module.booking.controller.app.shop;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.controller.app.shop.vo.AppShopHomeRespVO;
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
 * C 端 - 店铺主页（shop_code 进店）
 */
@Tag(name = "用户 App - 店铺主页")
@RestController
@RequestMapping("/booking/shop")
@Validated
public class AppShopController {

    @Resource
    private BookingTenantService bookingTenantService;

    @GetMapping("/home")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "店铺主页聚合")
    @Parameter(name = "code", description = "店铺 shopCode（兼容旧企业码）", required = true)
    public CommonResult<AppShopHomeRespVO> getHome(@RequestParam("code") @NotEmpty String code) {
        return success(bookingTenantService.getShopHome(code));
    }

}
