package cn.iocoder.yudao.module.booking.controller.admin.merchant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.*;
import cn.iocoder.yudao.module.booking.service.room.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理端 - 企业房间 CRUD、上下架、价格规则、图片。
 * <p>
 * 权限标识预留：booking:merchant-room:query/create/update/delete（菜单 SQL 见 booking.sql，09 批接入套餐）
 */
@Tag(name = "管理端 - 企业房间")
@RestController
@RequestMapping("/booking/merchant/rooms")
@Validated
public class MerchantRoomController {

    @Resource
    private RoomService roomService;

    @GetMapping("/page")
    @Operation(summary = "房间分页")
    public CommonResult<PageResult<MerchantRoomRespVO>> page(@Valid MerchantRoomPageReqVO reqVO) {
        return success(roomService.getMerchantRoomPage(reqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "房间详情")
    @Parameter(name = "id", description = "房间编号", required = true)
    public CommonResult<MerchantRoomRespVO> get(@RequestParam("id") Long id) {
        return success(roomService.getMerchantRoom(id));
    }

    @PostMapping("/create")
    @Operation(summary = "新建房间")
    public CommonResult<Long> create(@Valid @RequestBody MerchantRoomCreateReqVO reqVO) {
        return success(roomService.createRoom(reqVO));
    }

    @PostMapping("/update")
    @Operation(summary = "更新房间")
    public CommonResult<Boolean> update(@Valid @RequestBody MerchantRoomUpdateReqVO reqVO) {
        roomService.updateRoom(reqVO);
        return success(true);
    }

    @PostMapping("/delete")
    @Operation(summary = "删除房间")
    public CommonResult<Boolean> delete(@Valid @RequestBody MerchantRoomDeleteReqVO reqVO) {
        roomService.deleteRoom(reqVO.getId());
        return success(true);
    }

    @PostMapping("/update-status")
    @Operation(summary = "上架 / 下架")
    public CommonResult<Boolean> updateStatus(@Valid @RequestBody MerchantRoomUpdateStatusReqVO reqVO) {
        roomService.updateStatus(reqVO);
        return success(true);
    }

    @PostMapping("/update-price-rules")
    @Operation(summary = "更新价格规则")
    public CommonResult<Boolean> updatePriceRules(@Valid @RequestBody MerchantRoomUpdatePriceRulesReqVO reqVO) {
        roomService.updatePriceRules(reqVO);
        return success(true);
    }

    @PostMapping("/update-images")
    @Operation(summary = "更新房间图片")
    public CommonResult<Boolean> updateImages(@Valid @RequestBody MerchantRoomUpdateImagesReqVO reqVO) {
        roomService.updateImages(reqVO);
        return success(true);
    }

}
