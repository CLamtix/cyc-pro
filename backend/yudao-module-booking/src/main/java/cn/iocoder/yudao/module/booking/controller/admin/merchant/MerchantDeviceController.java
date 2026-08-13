package cn.iocoder.yudao.module.booking.controller.admin.merchant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantDeviceCommandReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantDeviceCommandRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantDeviceCreateReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantDevicePageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantDeviceRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantIotCommandPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantIotCommandRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantRoomBindDeviceReqVO;
import cn.iocoder.yudao.module.booking.service.iot.IotService;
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
 * 管理端 - 设备登记、绑定房间、运维指令、指令记录。
 * <p>
 * 权限：booking:merchant-device:query/create
 */
@Tag(name = "管理端 - 企业设备")
@RestController
@RequestMapping("/booking/merchant")
@Validated
public class MerchantDeviceController {

    @Resource
    private IotService iotService;

    /**
     * 设备分页
     *
     * @param reqVO 筛选
     * @return 分页
     */
    @GetMapping("/devices/page")
    @Operation(summary = "设备分页")
    @PreAuthorize("@ss.hasPermission('booking:merchant-device:query')")
    public CommonResult<PageResult<MerchantDeviceRespVO>> page(@Valid MerchantDevicePageReqVO reqVO) {
        return success(iotService.getDevicePage(reqVO));
    }

    /**
     * 设备详情
     *
     * @param id 设备编号
     * @return 详情
     */
    @GetMapping("/devices/get")
    @Operation(summary = "设备详情")
    @Parameter(name = "id", description = "设备编号", required = true)
    @PreAuthorize("@ss.hasPermission('booking:merchant-device:query')")
    public CommonResult<MerchantDeviceRespVO> get(@RequestParam("id") Long id) {
        return success(iotService.getDevice(id));
    }

    /**
     * 登记设备（同 SN 本租户幂等返回已有 id）
     *
     * @param reqVO 设备
     * @return 设备编号
     */
    @PostMapping("/devices/create")
    @Operation(summary = "登记设备")
    @PreAuthorize("@ss.hasPermission('booking:merchant-device:create')")
    public CommonResult<Long> create(@Valid @RequestBody MerchantDeviceCreateReqVO reqVO) {
        return success(iotService.createDevice(reqVO));
    }

    /**
     * 绑定电闸到房间
     *
     * @param reqVO 房间与设备
     * @return 是否成功
     */
    @PostMapping("/rooms/bind-device")
    @Operation(summary = "绑定电闸到房间")
    @PreAuthorize("@ss.hasPermission('booking:merchant-device:create')")
    public CommonResult<Boolean> bindDevice(@Valid @RequestBody MerchantRoomBindDeviceReqVO reqVO) {
        iotService.bindRoom(reqVO);
        return success(true);
    }

    /**
     * 运维下发指令
     *
     * @param reqVO 设备、指令、原因
     * @return 指令结果
     */
    @PostMapping("/devices/command")
    @Operation(summary = "运维下发指令")
    @PreAuthorize("@ss.hasPermission('booking:merchant-device:create')")
    public CommonResult<MerchantDeviceCommandRespVO> command(@Valid @RequestBody MerchantDeviceCommandReqVO reqVO) {
        return success(iotService.sendOpsCommand(reqVO));
    }

    /**
     * 指令记录分页（只读）
     *
     * @param reqVO 筛选
     * @return 分页
     */
    @GetMapping("/iot/commands/page")
    @Operation(summary = "指令记录分页")
    @PreAuthorize("@ss.hasPermission('booking:merchant-device:query')")
    public CommonResult<PageResult<MerchantIotCommandRespVO>> commandPage(@Valid MerchantIotCommandPageReqVO reqVO) {
        return success(iotService.getCommandPage(reqVO));
    }

}
