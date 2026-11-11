package com.cyc.era.module.booking.admin.controller.merchant;

import com.cyc.era.framework.common.pojo.CommonResult;
import com.cyc.era.module.booking.admin.controller.merchant.vo.MerchantPointAdjustReqVO;
import com.cyc.era.module.booking.admin.service.point.AdminPointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.cyc.era.framework.common.pojo.CommonResult.success;

/**
 * 管理端 - 企业积分人工调账。
 * <p>
 * 权限：booking:merchant-point:adjust
 */
@Tag(name = "管理端 - 企业积分")
@RestController
@RequestMapping("/booking/merchant/points")
@Validated
public class MerchantPointController {

    @Resource
    private AdminPointService adminPointService;

    /**
     * 人工调账（正加负减）
     *
     * @param reqVO 用户、变动积分、备注
     * @return 是否成功
     */
    @PostMapping("/adjust")
    @Operation(summary = "人工调账")
    @PreAuthorize("@ss.hasPermission('booking:merchant-point:adjust')")
    public CommonResult<Boolean> adjust(@Valid @RequestBody MerchantPointAdjustReqVO reqVO) {
        adminPointService.adjust(reqVO);
        return success(true);
    }

}
