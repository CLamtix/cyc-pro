package cn.iocoder.yudao.module.booking.controller.admin.merchant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantMemberPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantMemberRespVO;
import cn.iocoder.yudao.module.booking.service.member.BookingMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理端 - 企业会员列表。
 * <p>
 * 权限：booking:merchant-point:query
 */
@Tag(name = "管理端 - 企业会员")
@RestController
@RequestMapping("/booking/merchant/members")
@Validated
public class MerchantMemberController {

    @Resource
    private BookingMemberService bookingMemberService;

    /**
     * 本企业会员分页（含积分余额）
     *
     * @param reqVO 筛选
     * @return 分页
     */
    @GetMapping("/page")
    @Operation(summary = "企业会员分页")
    @PreAuthorize("@ss.hasPermission('booking:merchant-point:query')")
    public CommonResult<PageResult<MerchantMemberRespVO>> page(@Valid MerchantMemberPageReqVO reqVO) {
        return success(bookingMemberService.getMerchantPage(reqVO));
    }

}
