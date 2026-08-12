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
 * 权限标识预留：booking:merchant-device:query/create（菜单 SQL 见 booking.sql，09 批接入套餐）
 */
@Tag(name = "管理端 - 企业设备")
@RestController
@RequestMapping("/booking/merchant")
@Validated
public class MerchantDeviceController {

    @Resource
    private IotService iotService;

    @GetMapping("/devices/page")
    @Operation(summary = "设备分页")
    public CommonResult<PageResult<MerchantDeviceRespVO>> page(@Valid MerchantDevicePageReqVO reqVO) {
        return success(iotService.getDevicePage(reqVO));
    }

    @GetMapping("/devices/get")
    @Operation(summary = "设备详情")
    @Parameter(name = "id", description = "设备编号", required = true)
    public CommonResult<MerchantDeviceRespVO> get(@RequestParam("id") Long id) {
        return success(iotService.getDevice(id));
    }

    @PostMapping("/devices/create")
    @Operation(summary = "登记设备")
    public CommonResult<Long> create(@Valid @RequestBody MerchantDeviceCreateReqVO reqVO) {
        return success(iotService.createDevice(reqVO));
    }

    @PostMapping("/rooms/bind-device")
    @Operation(summary = "绑定电闸到房间")
    public CommonResult<Boolean> bindDevice(@Valid @RequestBody MerchantRoomBindDeviceReqVO reqVO) {
        iotService.bindRoom(reqVO);
        return success(true);
    }

    @PostMapping("/devices/command")
    @Operation(summary = "运维下发指令")
    public CommonResult<MerchantDeviceCommandRespVO> command(@Valid @RequestBody MerchantDeviceCommandReqVO reqVO) {
        return success(iotService.sendOpsCommand(reqVO));
    }

    @GetMapping("/iot/commands/page")
    @Operation(summary = "指令记录分页")
    public CommonResult<PageResult<MerchantIotCommandRespVO>> commandPage(@Valid MerchantIotCommandPageReqVO reqVO) {
        return success(iotService.getCommandPage(reqVO));
    }

}
