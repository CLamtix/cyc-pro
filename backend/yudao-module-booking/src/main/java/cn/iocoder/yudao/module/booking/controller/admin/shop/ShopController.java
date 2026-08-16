package cn.iocoder.yudao.module.booking.controller.admin.shop;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.shop.vo.*;
import cn.iocoder.yudao.module.booking.service.shop.ShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理端 - 店铺 CRUD、开业/歇业。
 * <p>
 * 权限：booking:shop:query/create/update/open/close
 */
@Tag(name = "管理端 - 店铺")
@RestController
@RequestMapping("/booking/merchant/shops")
@Validated
public class ShopController {

    @Resource
    private ShopService shopService;

    @GetMapping("/page")
    @Operation(summary = "店铺分页")
    @PreAuthorize("@ss.hasPermission('booking:shop:query')")
    public CommonResult<PageResult<ShopRespVO>> page(@Valid ShopPageReqVO reqVO) {
        return success(shopService.getShopPage(reqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "店铺详情")
    @Parameter(name = "id", description = "店铺编号", required = true)
    @PreAuthorize("@ss.hasPermission('booking:shop:query')")
    public CommonResult<ShopRespVO> get(@RequestParam("id") Long id) {
        return success(shopService.getShop(id));
    }

    @PostMapping("/create")
    @Operation(summary = "创建店铺")
    @PreAuthorize("@ss.hasPermission('booking:shop:create')")
    public CommonResult<Long> create(@Valid @RequestBody ShopCreateReqVO reqVO) {
        return success(shopService.createShop(reqVO));
    }

    @PostMapping("/update")
    @Operation(summary = "更新店铺资料")
    @PreAuthorize("@ss.hasPermission('booking:shop:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody ShopUpdateReqVO reqVO) {
        shopService.updateShop(reqVO);
        return success(true);
    }

    @PostMapping("/open")
    @Operation(summary = "开业")
    @PreAuthorize("@ss.hasPermission('booking:shop:open')")
    public CommonResult<ShopOpenRespVO> open(@Valid @RequestBody ShopIdReqVO reqVO) {
        return success(shopService.openShop(reqVO.getId()));
    }

    @PostMapping("/close")
    @Operation(summary = "歇业")
    @PreAuthorize("@ss.hasPermission('booking:shop:close')")
    public CommonResult<Boolean> close(@Valid @RequestBody ShopIdReqVO reqVO) {
        shopService.closeShop(reqVO.getId());
        return success(true);
    }

}
