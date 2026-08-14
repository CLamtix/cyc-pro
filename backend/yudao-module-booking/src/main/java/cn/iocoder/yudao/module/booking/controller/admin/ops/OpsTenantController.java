package cn.iocoder.yudao.module.booking.controller.admin.ops;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantForceCloseReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantRespVO;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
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
 * 运营端 - 租户 booking 状态巡检、强制歇业。
 * <p>
 * 租户 CRUD 仍走 system 模块；本接口只读 booking 扩展字段并提供强制歇业。
 * 权限：booking:ops-tenant:query / force-close
 */
@Tag(name = "管理端 - 运营租户巡检")
@RestController
@RequestMapping("/booking/ops/tenant")
@Validated
@TenantIgnore
public class OpsTenantController {

    @Resource
    private BookingTenantService bookingTenantService;

    /**
     * 带 booking_status、tenant_code 的租户分页
     *
     * @param reqVO 筛选
     * @return 分页
     */
    @GetMapping("/booking-page")
    @Operation(summary = "租户 booking 状态分页")
    @PreAuthorize("@ss.hasPermission('booking:ops-tenant:query')")
    public CommonResult<PageResult<OpsTenantRespVO>> bookingPage(@Valid OpsTenantPageReqVO reqVO) {
        return success(bookingTenantService.getOpsBookingPage(reqVO));
    }

    /**
     * 强制歇业：booking_status=CLOSED，C 端主页展示歇业态
     *
     * @param reqVO 租户编号
     * @return 是否成功
     */
    @PostMapping("/force-close")
    @Operation(summary = "强制歇业")
    @PreAuthorize("@ss.hasPermission('booking:ops-tenant:force-close')")
    public CommonResult<Boolean> forceClose(@Valid @RequestBody OpsTenantForceCloseReqVO reqVO) {
        bookingTenantService.forceClose(reqVO.getTenantId());
        return success(true);
    }

}
