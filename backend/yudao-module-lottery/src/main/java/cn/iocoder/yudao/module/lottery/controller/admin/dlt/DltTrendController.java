package cn.iocoder.yudao.module.lottery.controller.admin.dlt;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltTrendListReqVO;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltTrendRowRespVO;
import cn.iocoder.yudao.module.lottery.service.dlt.DltTrendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 大乐透走势图")
@RestController
@RequestMapping("/lottery/dlt-trend")
@Validated
public class DltTrendController {

    @Resource
    private DltTrendService dltTrendService;

    @GetMapping("/list")
    @Operation(summary = "获得大乐透走势图数据")
    @PreAuthorize("@ss.hasPermission('lottery:dlt-trend:query')")
    public CommonResult<List<DltTrendRowRespVO>> getTrendList(@Validated DltTrendListReqVO reqVO) {
        return success(dltTrendService.getTrendList(reqVO));
    }

}
