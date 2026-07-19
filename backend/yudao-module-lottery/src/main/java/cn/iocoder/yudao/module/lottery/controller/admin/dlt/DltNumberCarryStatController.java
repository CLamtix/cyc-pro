package cn.iocoder.yudao.module.lottery.controller.admin.dlt;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltNumberCarryStatComputeRespVO;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltNumberCarryStatPageReqVO;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltNumberCarryStatRespVO;
import cn.iocoder.yudao.module.lottery.service.dlt.DltNumberCarryStatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 大乐透号码带出统计")
@RestController
@RequestMapping("/lottery/dlt-carry-stat")
@Validated
public class DltNumberCarryStatController {

    @Resource
    private DltNumberCarryStatService dltNumberCarryStatService;

    @PostMapping("/compute")
    @Operation(summary = "重新计算号码带出统计",
            description = "先清空历史统计，再基于全部开奖期次按相邻期配对重新计算并入库")
    @PreAuthorize("@ss.hasPermission('lottery:dlt-carry-stat:compute')")
    public CommonResult<DltNumberCarryStatComputeRespVO> computeCarryStat() {
        return success(dltNumberCarryStatService.computeAndSave());
    }

    @GetMapping("/page")
    @Operation(summary = "获得号码带出统计分页")
    @PreAuthorize("@ss.hasPermission('lottery:dlt-carry-stat:query')")
    public CommonResult<PageResult<DltNumberCarryStatRespVO>> getCarryStatPage(
            @Validated DltNumberCarryStatPageReqVO pageReqVO) {
        return success(dltNumberCarryStatService.getCarryStatPage(pageReqVO));
    }

    @GetMapping("/list")
    @Operation(summary = "获得全部号码带出统计")
    @PreAuthorize("@ss.hasPermission('lottery:dlt-carry-stat:query')")
    public CommonResult<List<DltNumberCarryStatRespVO>> getCarryStatList() {
        return success(dltNumberCarryStatService.getCarryStatList());
    }

}
