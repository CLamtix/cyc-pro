package cn.iocoder.yudao.module.booking.admin.controller.merchant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantOrderPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantOrderPowerReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantOrderRespVO;
import cn.iocoder.yudao.module.booking.admin.service.order.AdminOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理端 - 企业订单列表、详情、代客开闸/关闸。
 * <p>
 * 权限：booking:merchant-order:query/power
 */
@Tag(name = "管理端 - 企业订单")
@RestController
@RequestMapping("/booking/merchant/orders")
@Validated
public class MerchantOrderController {

    @Resource
    private AdminOrderService adminOrderService;

    /**
     * 企业订单分页
     *
     * @param reqVO 筛选
     * @return 分页
     */
    @GetMapping("/page")
    @Operation(summary = "企业订单分页")
    @PreAuthorize("@ss.hasPermission('booking:merchant-order:query')")
    public CommonResult<PageResult<MerchantOrderRespVO>> page(@Valid MerchantOrderPageReqVO reqVO) {
        return success(adminOrderService.getMerchantOrderPage(reqVO));
    }

    /**
     * 企业订单详情
     *
     * @param id 订单编号
     * @return 详情
     */
    @GetMapping("/get")
    @Operation(summary = "企业订单详情")
    @Parameter(name = "id", description = "订单编号", required = true)
    @PreAuthorize("@ss.hasPermission('booking:merchant-order:query')")
    public CommonResult<MerchantOrderRespVO> get(@RequestParam("id") Long id) {
        return success(adminOrderService.getMerchantOrder(id));
    }

    /**
     * 代客开闸，须填写原因写入审计
     *
     * @param reqVO 订单与原因
     * @return 是否成功
     */
    @PostMapping("/power-on")
    @Operation(summary = "代客开闸")
    @PreAuthorize("@ss.hasPermission('booking:merchant-order:power')")
    public CommonResult<Boolean> powerOn(@Valid @RequestBody MerchantOrderPowerReqVO reqVO) {
        adminOrderService.merchantPowerOn(reqVO.getOrderId(), reqVO.getReason());
        return success(true);
    }

    /**
     * 强制关闸，须填写原因写入审计
     *
     * @param reqVO 订单与原因
     * @return 是否成功
     */
    @PostMapping("/power-off")
    @Operation(summary = "强制关闸")
    @PreAuthorize("@ss.hasPermission('booking:merchant-order:power')")
    public CommonResult<Boolean> powerOff(@Valid @RequestBody MerchantOrderPowerReqVO reqVO) {
        adminOrderService.merchantPowerOff(reqVO.getOrderId(), reqVO.getReason());
        return success(true);
    }

}
