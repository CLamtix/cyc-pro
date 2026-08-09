package cn.iocoder.yudao.module.booking.controller.admin.merchant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantOpenRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理端 - 企业资料 / 开业歇业。
 * <p>
 * 权限标识预留：booking:merchant-tenant:query/update/open/close（菜单 SQL 见 booking.sql，09 批接入套餐）
 */
@Tag(name = "管理端 - 企业租户")
@RestController
@RequestMapping("/booking/merchant/tenant")
@Validated
public class MerchantTenantController {

    @Resource
    private BookingTenantService bookingTenantService;

    @GetMapping("/get")
    @Operation(summary = "获取本企业资料")
    public CommonResult<MerchantTenantRespVO> get() {
        return success(bookingTenantService.getProfile());
    }

    @PostMapping("/update-profile")
    @Operation(summary = "更新企业资料与主页配置")
    public CommonResult<Boolean> updateProfile(@Valid @RequestBody MerchantTenantUpdateProfileReqVO reqVO) {
        bookingTenantService.updateProfile(reqVO);
        return success(true);
    }

    @PostMapping("/open")
    @Operation(summary = "开业")
    public CommonResult<MerchantTenantOpenRespVO> open() {
        return success(bookingTenantService.open());
    }

    @PostMapping("/close")
    @Operation(summary = "歇业")
    public CommonResult<Boolean> close() {
        bookingTenantService.close();
        return success(true);
    }

}
