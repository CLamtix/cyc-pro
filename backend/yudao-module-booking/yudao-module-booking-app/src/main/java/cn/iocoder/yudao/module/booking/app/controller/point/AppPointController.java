package cn.iocoder.yudao.module.booking.app.controller.point;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.app.controller.point.vo.AppPointAccountRespVO;
import cn.iocoder.yudao.module.booking.app.controller.point.vo.AppPointLedgerPageReqVO;
import cn.iocoder.yudao.module.booking.app.controller.point.vo.AppPointLedgerRespVO;
import cn.iocoder.yudao.module.booking.app.service.point.AppPointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * C 端 - 积分余额与流水
 */
@Tag(name = "用户 App - 积分")
@RestController
@RequestMapping("/booking/points")
@Validated
@TenantIgnore
public class AppPointController {

    @Resource
    private AppPointService appPointService;

    @GetMapping("/me")
    @Operation(summary = "积分余额")
    public CommonResult<AppPointAccountRespVO> me(
            @RequestParam(value = "shopCode", required = false) String shopCode,
            @RequestParam(value = "tenantCode", required = false) String tenantCode,
            @RequestHeader(value = "X-Tenant-Code", required = false) String tenantCodeHeader) {
        String entry = StrUtil.blankToDefault(shopCode, StrUtil.blankToDefault(tenantCode, tenantCodeHeader));
        return success(appPointService.getMe(entry));
    }

    @GetMapping("/ledgers")
    @Operation(summary = "积分流水")
    public CommonResult<PageResult<AppPointLedgerRespVO>> ledgers(
            @Valid AppPointLedgerPageReqVO reqVO,
            @RequestHeader(value = "X-Tenant-Code", required = false) String tenantCodeHeader) {
        if (StrUtil.isBlank(reqVO.getShopCode()) && StrUtil.isBlank(reqVO.getTenantCode())) {
            reqVO.setTenantCode(tenantCodeHeader);
        }
        return success(appPointService.getLedgerPage(reqVO));
    }

}
