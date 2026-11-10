package cn.iocoder.yudao.module.booking.app.controller.room;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.app.controller.room.vo.AppRoomAvailabilityRespVO;
import cn.iocoder.yudao.module.booking.app.controller.room.vo.AppRoomPageReqVO;
import cn.iocoder.yudao.module.booking.app.controller.room.vo.AppRoomRespVO;
import cn.iocoder.yudao.module.booking.app.service.room.AppRoomService;
import cn.iocoder.yudao.module.booking.app.service.room.RoomAvailabilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * C 端 - 房间列表、详情、可约时段
 */
@Tag(name = "用户 App - 房间")
@RestController
@RequestMapping("/booking/rooms")
@Validated
public class AppRoomController {

    @Resource
    private AppRoomService appRoomService;
    @Resource
    private RoomAvailabilityService roomAvailabilityService;

    @GetMapping
    @PermitAll
    @TenantIgnore
    @Operation(summary = "上架房间列表")
    @Parameter(name = "shopCode", description = "店铺入口码（优先）")
    @Parameter(name = "tenantCode", description = "兼容旧企业码")
    public CommonResult<List<AppRoomRespVO>> list(
            @RequestParam(value = "shopCode", required = false) String shopCode,
            @RequestParam(value = "tenantCode", required = false) String tenantCode) {
        return success(appRoomService.getAppRoomList(StrUtil.blankToDefault(shopCode, tenantCode)));
    }

    /**
     * 上架房间分页，供进店后房间列表使用
     *
     * @param reqVO 店铺码与分页
     * @return 分页
     */
    @GetMapping("/page")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "上架房间分页")
    public CommonResult<PageResult<AppRoomRespVO>> page(@Valid AppRoomPageReqVO reqVO) {
        return success(appRoomService.getAppRoomPage(reqVO));
    }

    @GetMapping("/get")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "房间详情")
    @Parameter(name = "id", description = "房间编号", required = true)
    public CommonResult<AppRoomRespVO> get(@RequestParam("id") @NotNull Long id) {
        return success(appRoomService.getAppRoom(id));
    }

    @GetMapping("/availability")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "某日可约时段")
    public CommonResult<AppRoomAvailabilityRespVO> availability(
            @RequestParam("roomId") @NotNull Long roomId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return success(roomAvailabilityService.getAvailability(roomId, date));
    }

}
