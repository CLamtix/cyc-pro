package cn.iocoder.yudao.module.booking.controller.admin.merchant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantOpenRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.MerchantController;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理端 - 企业资料 / 开业歇业（兼容旧路径，P3 起委托默认店；新接口见 /booking/merchant/merchants、/shops）。
 * <p>
 * 权限：booking:merchant-tenant:query/update/open/close
 *
 * @deprecated 请改用 {@link MerchantController} /
 * {@link cn.iocoder.yudao.module.booking.controller.admin.shop.ShopController}
 */
@Deprecated
@Tag(name = "管理端 - 企业租户（兼容）")
@RestController
@RequestMapping("/booking/merchant/tenant")
@Validated
public class MerchantTenantController {

    @Resource
    private BookingTenantService bookingTenantService;

    /**
     * 获取本企业资料
     *
     * @return 企业资料
     */
    @GetMapping("/get")
    @Operation(summary = "获取本企业资料")
    @PreAuthorize("@ss.hasPermission('booking:merchant-tenant:query')")
    public CommonResult<MerchantTenantRespVO> get() {
        return success(bookingTenantService.getProfile());
    }

    /**
     * 更新企业资料与主页配置
     *
     * @param reqVO 资料
     * @return 是否成功
     */
    @PostMapping("/update-profile")
    @Operation(summary = "更新企业资料与主页配置")
    @PreAuthorize("@ss.hasPermission('booking:merchant-tenant:update')")
    public CommonResult<Boolean> updateProfile(@Valid @RequestBody MerchantTenantUpdateProfileReqVO reqVO) {
        bookingTenantService.updateProfile(reqVO);
        return success(true);
    }

    /**
     * 开业
     *
     * @return tenantCode 与小程序路径
     */
    @PostMapping("/open")
    @Operation(summary = "开业")
    @PreAuthorize("@ss.hasPermission('booking:merchant-tenant:open')")
    public CommonResult<MerchantTenantOpenRespVO> open() {
        return success(bookingTenantService.open());
    }

    /**
     * 歇业
     *
     * @return 是否成功
     */
    @PostMapping("/close")
    @Operation(summary = "歇业")
    @PreAuthorize("@ss.hasPermission('booking:merchant-tenant:close')")
    public CommonResult<Boolean> close() {
        bookingTenantService.close();
        return success(true);
    }

}
