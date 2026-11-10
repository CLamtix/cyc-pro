package cn.iocoder.yudao.module.booking.admin.controller.ops;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsMerchantIdReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsShopPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsShopRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.shop.vo.ShopIdReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.shop.vo.ShopOpenRespVO;
import cn.iocoder.yudao.module.booking.admin.service.merchant.AdminMerchantService;
import cn.iocoder.yudao.module.booking.admin.service.shop.AdminShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 运营端（系统租户）- 店铺巡检、强制开业/歇业/注销。
 * <p>
 * 权限：booking:ops-shop:query/force-open/force-close/cancel；booking:ops-merchant:cancel
 */
@Tag(name = "管理端 - 运营商户店铺")
@RestController
@RequestMapping("/booking/ops")
@Validated
@TenantIgnore
public class OpsMerchantShopController {

    @Resource
    private AdminShopService adminShopService;
    @Resource
    private AdminMerchantService adminMerchantService;

    @GetMapping("/shop/page")
    @Operation(summary = "跨租户店铺分页")
    @PreAuthorize("@ss.hasPermission('booking:ops-shop:query')")
    public CommonResult<PageResult<OpsShopRespVO>> shopPage(@Valid OpsShopPageReqVO reqVO) {
        return success(adminShopService.getOpsShopPage(reqVO));
    }

    @PostMapping("/shop/force-open")
    @Operation(summary = "强制开业")
    @PreAuthorize("@ss.hasPermission('booking:ops-shop:force-open')")
    public CommonResult<ShopOpenRespVO> forceOpenShop(@Valid @RequestBody ShopIdReqVO reqVO) {
        return success(adminShopService.forceOpenShop(reqVO.getId()));
    }

    @PostMapping("/shop/force-close")
    @Operation(summary = "强制歇业")
    @PreAuthorize("@ss.hasPermission('booking:ops-shop:force-close')")
    public CommonResult<Boolean> forceCloseShop(@Valid @RequestBody ShopIdReqVO reqVO) {
        adminShopService.forceCloseShop(reqVO.getId());
        return success(true);
    }

    @PostMapping("/shop/cancel")
    @Operation(summary = "注销店铺")
    @PreAuthorize("@ss.hasPermission('booking:ops-shop:cancel')")
    public CommonResult<Boolean> cancelShop(@Valid @RequestBody ShopIdReqVO reqVO) {
        adminShopService.cancelShop(reqVO.getId());
        return success(true);
    }

    @PostMapping("/merchant/cancel")
    @Operation(summary = "注销商户（级联店铺 CANCELLED）")
    @PreAuthorize("@ss.hasPermission('booking:ops-merchant:cancel')")
    public CommonResult<Boolean> cancelMerchant(@Valid @RequestBody OpsMerchantIdReqVO reqVO) {
        adminMerchantService.cancelMerchant(reqVO.getMerchantId());
        return success(true);
    }

}
