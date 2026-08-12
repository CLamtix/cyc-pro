package cn.iocoder.yudao.module.booking.controller.admin.merchant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantOrderPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantOrderPowerReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantOrderRespVO;
import cn.iocoder.yudao.module.booking.service.order.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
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
 * 权限标识预留：booking:merchant-order:query/power
 */
@Tag(name = "管理端 - 企业订单")
@RestController
@RequestMapping("/booking/merchant/orders")
@Validated
public class MerchantOrderController {

    @Resource
    private OrderService orderService;

    @GetMapping("/page")
    @Operation(summary = "企业订单分页")
    public CommonResult<PageResult<MerchantOrderRespVO>> page(@Valid MerchantOrderPageReqVO reqVO) {
        return success(orderService.getMerchantOrderPage(reqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "企业订单详情")
    @Parameter(name = "id", description = "订单编号", required = true)
    public CommonResult<MerchantOrderRespVO> get(@RequestParam("id") Long id) {
        return success(orderService.getMerchantOrder(id));
    }

    @PostMapping("/power-on")
    @Operation(summary = "代客开闸")
    public CommonResult<Boolean> powerOn(@Valid @RequestBody MerchantOrderPowerReqVO reqVO) {
        orderService.merchantPowerOn(reqVO.getOrderId(), reqVO.getReason());
        return success(true);
    }

    @PostMapping("/power-off")
    @Operation(summary = "强制关闸")
    public CommonResult<Boolean> powerOff(@Valid @RequestBody MerchantOrderPowerReqVO reqVO) {
        orderService.merchantPowerOff(reqVO.getOrderId(), reqVO.getReason());
        return success(true);
    }

}
