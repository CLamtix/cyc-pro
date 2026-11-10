package cn.iocoder.yudao.module.booking.admin.controller.merchant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.*;
import cn.iocoder.yudao.module.booking.admin.service.room.AdminRoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理端 - 企业房间 CRUD、上下架、价格规则、图片。
 * <p>
 * 权限：booking:merchant-room:query/create/update/delete
 */
@Tag(name = "管理端 - 企业房间")
@RestController
@RequestMapping("/booking/merchant/rooms")
@Validated
public class MerchantRoomController {

    @Resource
    private AdminRoomService adminRoomService;

    /**
     * 本企业房间分页
     *
     * @param reqVO 名称、状态筛选
     * @return 分页
     */
    @GetMapping("/page")
    @Operation(summary = "房间分页")
    @PreAuthorize("@ss.hasPermission('booking:merchant-room:query')")
    public CommonResult<PageResult<MerchantRoomRespVO>> page(@Valid MerchantRoomPageReqVO reqVO) {
        return success(adminRoomService.getMerchantRoomPage(reqVO));
    }

    /**
     * 房间详情（含价格规则与相册）
     *
     * @param id 房间编号
     * @return 详情
     */
    @GetMapping("/get")
    @Operation(summary = "房间详情")
    @Parameter(name = "id", description = "房间编号", required = true)
    @PreAuthorize("@ss.hasPermission('booking:merchant-room:query')")
    public CommonResult<MerchantRoomRespVO> get(@RequestParam("id") Long id) {
        return success(adminRoomService.getMerchantRoom(id));
    }

    /**
     * 新建房间（默认草稿）
     *
     * @param reqVO 基础信息、相册、价格规则
     * @return 房间编号
     */
    @PostMapping("/create")
    @Operation(summary = "新建房间")
    @PreAuthorize("@ss.hasPermission('booking:merchant-room:create')")
    public CommonResult<Long> create(@Valid @RequestBody MerchantRoomCreateReqVO reqVO) {
        return success(adminRoomService.createRoom(reqVO));
    }

    /**
     * 更新房间基础信息
     *
     * @param reqVO 房间
     * @return 是否成功
     */
    @PostMapping("/update")
    @Operation(summary = "更新房间")
    @PreAuthorize("@ss.hasPermission('booking:merchant-room:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody MerchantRoomUpdateReqVO reqVO) {
        adminRoomService.updateRoom(reqVO);
        return success(true);
    }

    /**
     * 逻辑删除房间（上架中不可删）
     *
     * @param reqVO 房间编号
     * @return 是否成功
     */
    @PostMapping("/delete")
    @Operation(summary = "删除房间")
    @PreAuthorize("@ss.hasPermission('booking:merchant-room:delete')")
    public CommonResult<Boolean> delete(@Valid @RequestBody MerchantRoomDeleteReqVO reqVO) {
        adminRoomService.deleteRoom(reqVO.getId());
        return success(true);
    }

    /**
     * 上架 / 下架
     *
     * @param reqVO 房间编号与目标状态
     * @return 是否成功
     */
    @PostMapping("/update-status")
    @Operation(summary = "上架 / 下架")
    @PreAuthorize("@ss.hasPermission('booking:merchant-room:update')")
    public CommonResult<Boolean> updateStatus(@Valid @RequestBody MerchantRoomUpdateStatusReqVO reqVO) {
        adminRoomService.updateStatus(reqVO);
        return success(true);
    }

    /**
     * 全量替换价格规则
     *
     * @param reqVO 房间编号与规则列表
     * @return 是否成功
     */
    @PostMapping("/update-price-rules")
    @Operation(summary = "更新价格规则")
    @PreAuthorize("@ss.hasPermission('booking:merchant-room:update')")
    public CommonResult<Boolean> updatePriceRules(@Valid @RequestBody MerchantRoomUpdatePriceRulesReqVO reqVO) {
        adminRoomService.updatePriceRules(reqVO);
        return success(true);
    }

    /**
     * 全量替换相册
     *
     * @param reqVO 房间编号与图片 URL
     * @return 是否成功
     */
    @PostMapping("/update-images")
    @Operation(summary = "更新房间图片")
    @PreAuthorize("@ss.hasPermission('booking:merchant-room:update')")
    public CommonResult<Boolean> updateImages(@Valid @RequestBody MerchantRoomUpdateImagesReqVO reqVO) {
        adminRoomService.updateImages(reqVO);
        return success(true);
    }

}
