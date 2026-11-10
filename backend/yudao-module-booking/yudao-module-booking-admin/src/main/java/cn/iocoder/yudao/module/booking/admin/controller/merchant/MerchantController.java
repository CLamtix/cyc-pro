package cn.iocoder.yudao.module.booking.admin.controller.merchant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.*;
import cn.iocoder.yudao.module.booking.admin.service.merchant.AdminMerchantService;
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
 * 管理端 - 商户 CRUD（租户内多商户）。
 * <p>
 * 权限：booking:merchant:query/create/update
 */
@Tag(name = "管理端 - 商户")
@RestController
@RequestMapping("/booking/merchant/merchants")
@Validated
public class MerchantController {

    @Resource
    private AdminMerchantService adminMerchantService;

    @GetMapping("/page")
    @Operation(summary = "商户分页")
    @PreAuthorize("@ss.hasPermission('booking:merchant:query')")
    public CommonResult<PageResult<MerchantRespVO>> page(@Valid MerchantPageReqVO reqVO) {
        return success(adminMerchantService.getMerchantPage(reqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "商户详情")
    @Parameter(name = "id", description = "商户编号", required = true)
    @PreAuthorize("@ss.hasPermission('booking:merchant:query')")
    public CommonResult<MerchantRespVO> get(@RequestParam("id") Long id) {
        return success(adminMerchantService.getMerchant(id));
    }

    @PostMapping("/create")
    @Operation(summary = "创建商户")
    @PreAuthorize("@ss.hasPermission('booking:merchant:create')")
    public CommonResult<Long> create(@Valid @RequestBody MerchantCreateReqVO reqVO) {
        return success(adminMerchantService.createMerchant(reqVO));
    }

    @PostMapping("/update")
    @Operation(summary = "更新商户")
    @PreAuthorize("@ss.hasPermission('booking:merchant:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody MerchantUpdateReqVO reqVO) {
        adminMerchantService.updateMerchant(reqVO);
        return success(true);
    }

}
