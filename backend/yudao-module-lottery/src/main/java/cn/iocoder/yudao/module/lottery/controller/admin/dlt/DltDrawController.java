package cn.iocoder.yudao.module.lottery.controller.admin.dlt;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltDrawImportReqVO;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltDrawImportRespVO;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltDrawPageReqVO;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltDrawRespVO;
import cn.iocoder.yudao.module.lottery.service.dlt.DltDrawService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 大乐透开奖")
@RestController
@RequestMapping("/lottery/dlt-draw")
@Validated
public class DltDrawController {

    @Resource
    private DltDrawService dltDrawService;

    @GetMapping("/page")
    @Operation(summary = "获得大乐透开奖分页")
    @PreAuthorize("@ss.hasPermission('lottery:dlt-draw:query')")
    public CommonResult<PageResult<DltDrawRespVO>> getDltDrawPage(@Validated DltDrawPageReqVO pageReqVO) {
        return success(dltDrawService.getDltDrawPage(pageReqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "获得大乐透开奖详情")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('lottery:dlt-draw:query')")
    public CommonResult<DltDrawRespVO> getDltDraw(@RequestParam("id") Long id) {
        return success(dltDrawService.getDltDraw(id));
    }

    @PostMapping("/import-json")
    @Operation(summary = "从 JSON 文件导入大乐透开奖数据",
            description = "读取后端服务器本地 JSON 文件，按期号幂等导入；适合体彩历史开奖批量初始化")
    @PreAuthorize("@ss.hasPermission('lottery:dlt-draw:import')")
    public CommonResult<DltDrawImportRespVO> importDltDrawJson(@Valid @RequestBody DltDrawImportReqVO reqVO) {
        return success(dltDrawService.importFromJson(reqVO));
    }

}
