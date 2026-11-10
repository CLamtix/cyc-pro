package cn.iocoder.yudao.module.booking.admin.controller.ops;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsOrderPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsOrderRespVO;
import cn.iocoder.yudao.module.booking.admin.service.order.AdminOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 运营端 - 跨租户订单只读巡检。
 * <p>
 * 权限：booking:ops-order:query
 */
@Tag(name = "管理端 - 运营订单巡检")
@RestController
@RequestMapping("/booking/ops/order")
@Validated
@TenantIgnore
public class OpsOrderController {

    @Resource
    private AdminOrderService adminOrderService;

    /**
     * 跨租户订单分页（手机脱敏）
     *
     * @param reqVO 筛选
     * @return 分页
     */
    @GetMapping("/page")
    @Operation(summary = "跨租户订单巡检分页")
    @PreAuthorize("@ss.hasPermission('booking:ops-order:query')")
    public CommonResult<PageResult<OpsOrderRespVO>> page(@Valid OpsOrderPageReqVO reqVO) {
        return success(adminOrderService.getOpsOrderPage(reqVO));
    }

    /**
     * 跨租户订单详情（只读、手机脱敏）
     *
     * @param id 订单编号
     * @return 详情
     */
    @GetMapping("/get")
    @Operation(summary = "跨租户订单巡检详情")
    @Parameter(name = "id", description = "订单编号", required = true)
    @PreAuthorize("@ss.hasPermission('booking:ops-order:query')")
    public CommonResult<OpsOrderRespVO> get(@RequestParam("id") Long id) {
        return success(adminOrderService.getOpsOrder(id));
    }

}
