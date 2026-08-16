package cn.iocoder.yudao.module.booking.controller.app.member;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.controller.app.member.vo.AppMemberRespVO;
import cn.iocoder.yudao.module.booking.service.member.BookingMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * C 端 - 当前企业会员
 */
@Tag(name = "用户 App - 会员")
@RestController
@RequestMapping("/booking/members")
@Validated
@TenantIgnore
public class AppMemberController {

    @Resource
    private BookingMemberService bookingMemberService;

    @GetMapping("/me")
    @Operation(summary = "当前企业会员")
    public CommonResult<AppMemberRespVO> me(
            @RequestParam(value = "shopCode", required = false) String shopCode,
            @RequestParam(value = "tenantCode", required = false) String tenantCode,
            @RequestHeader(value = "X-Tenant-Code", required = false) String tenantCodeHeader) {
        String entry = StrUtil.blankToDefault(shopCode, StrUtil.blankToDefault(tenantCode, tenantCodeHeader));
        return success(bookingMemberService.getMe(entry));
    }

}
