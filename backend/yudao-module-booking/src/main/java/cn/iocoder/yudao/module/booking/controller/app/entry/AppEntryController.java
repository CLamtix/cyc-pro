package cn.iocoder.yudao.module.booking.controller.app.entry;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.controller.app.entry.vo.AppEntryResolveRespVO;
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
 * C 端 - 入口码解析（双码入口）
 */
@Tag(name = "用户 App - 入口解析")
@RestController
@RequestMapping("/booking/entry")
@Validated
public class AppEntryController {

    @Resource
    private BookingTenantService bookingTenantService;

    @GetMapping("/resolve")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "解析入口码为店铺或商户")
    @Parameter(name = "code", description = "shopCode / merchantCode / 旧企业码", required = true)
    public CommonResult<AppEntryResolveRespVO> resolve(@RequestParam("code") @NotEmpty String code) {
        return success(bookingTenantService.resolveEntry(code));
    }

}
