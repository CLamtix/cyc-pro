package cn.iocoder.yudao.module.booking.controller.admin.merchant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantSmsLogPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantSmsLogRespVO;
import cn.iocoder.yudao.module.booking.service.sms.BookingSmsService;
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
 * 管理端 - 本企业短信发送记录（只读）。
 * <p>
 * 权限：booking:merchant-sms:query
 */
@Tag(name = "管理端 - 企业短信记录")
@RestController
@RequestMapping("/booking/merchant/sms")
@Validated
public class MerchantSmsController {

    @Resource
    private BookingSmsService bookingSmsService;

    /**
     * 本企业 booking 业务短信分页（不含系统验证码）
     *
     * @param reqVO 筛选
     * @return 分页
     */
    @GetMapping("/logs/page")
    @Operation(summary = "短信记录分页")
    @PreAuthorize("@ss.hasPermission('booking:merchant-sms:query')")
    public CommonResult<PageResult<MerchantSmsLogRespVO>> logPage(@Valid MerchantSmsLogPageReqVO reqVO) {
        return success(bookingSmsService.getMerchantLogPage(reqVO));
    }

}
