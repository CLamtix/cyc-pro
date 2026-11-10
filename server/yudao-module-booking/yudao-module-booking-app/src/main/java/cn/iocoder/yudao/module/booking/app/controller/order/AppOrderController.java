package cn.iocoder.yudao.module.booking.app.controller.order;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderCancelReqVO;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderCreateReqVO;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderCreateRespVO;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderFinishReqVO;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderPageReqVO;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderRespVO;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderStartReqVO;
import cn.iocoder.yudao.module.booking.app.service.order.AppOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * C 端 - 预约订单：创建、列表、详情、取消、开闸、结束
 */
@Tag(name = "用户 App - 订单")
@RestController
@RequestMapping("/booking/orders")
@Validated
@TenantIgnore
public class AppOrderController {

    @Resource
    private AppOrderService appOrderService;

    @PostMapping("/create")
    @Operation(summary = "创建订单")
    public CommonResult<AppOrderCreateRespVO> create(
            @Valid @RequestBody AppOrderCreateReqVO reqVO,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return success(appOrderService.create(reqVO, idempotencyKey));
    }

    @GetMapping("/page")
    @Operation(summary = "我的订单分页")
    public CommonResult<PageResult<AppOrderRespVO>> page(@Valid AppOrderPageReqVO reqVO) {
        return success(appOrderService.getOrderPage(reqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "订单详情")
    @Parameter(name = "id", description = "订单编号", required = true)
    public CommonResult<AppOrderRespVO> get(@RequestParam("id") Long id) {
        return success(appOrderService.getOrder(id));
    }

    @PostMapping("/cancel")
    @Operation(summary = "取消待支付订单")
    public CommonResult<Boolean> cancel(@Valid @RequestBody AppOrderCancelReqVO reqVO) {
        appOrderService.cancel(reqVO);
        return success(true);
    }

    @PostMapping("/start")
    @Operation(summary = "开始使用/开闸")
    public CommonResult<Boolean> start(@Valid @RequestBody AppOrderStartReqVO reqVO) {
        appOrderService.start(reqVO.getOrderId());
        return success(true);
    }

    @PostMapping("/finish")
    @Operation(summary = "提前结束")
    public CommonResult<Boolean> finish(@Valid @RequestBody AppOrderFinishReqVO reqVO) {
        appOrderService.finish(reqVO.getOrderId());
        return success(true);
    }

}
