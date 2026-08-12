package cn.iocoder.yudao.module.booking.controller.admin.merchant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantPointAdjustReqVO;
import cn.iocoder.yudao.module.booking.service.point.PointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理端 - 企业积分人工调账。
 * <p>
 * 权限标识预留：booking:merchant-point:adjust
 */
@Tag(name = "管理端 - 企业积分")
@RestController
@RequestMapping("/booking/merchant/points")
@Validated
public class MerchantPointController {

    @Resource
    private PointService pointService;

    @PostMapping("/adjust")
    @Operation(summary = "人工调账")
    public CommonResult<Boolean> adjust(@Valid @RequestBody MerchantPointAdjustReqVO reqVO) {
        pointService.adjust(reqVO);
        return success(true);
    }

}
