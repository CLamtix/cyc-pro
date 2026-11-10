package cn.iocoder.yudao.module.booking.app.controller.cs;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.app.controller.cs.vo.AppCsMessageCreateReqVO;
import cn.iocoder.yudao.module.booking.app.controller.cs.vo.AppCsMessagePageReqVO;
import cn.iocoder.yudao.module.booking.app.controller.cs.vo.AppCsMessageRespVO;
import cn.iocoder.yudao.module.booking.app.controller.cs.vo.AppCsSessionCreateReqVO;
import cn.iocoder.yudao.module.booking.app.controller.cs.vo.AppCsSessionRespVO;
import cn.iocoder.yudao.module.booking.app.service.cs.AppCsMessageService;
import cn.iocoder.yudao.module.booking.app.service.cs.AppCsSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * C 端 - 客服会话与消息（HTTP 轮询）
 */
@Tag(name = "用户 App - 客服")
@RestController
@RequestMapping("/booking/cs")
@Validated
@TenantIgnore
public class AppCsController {

    @Resource
    private AppCsSessionService appCsSessionService;
    @Resource
    private AppCsMessageService appCsMessageService;

    @PostMapping("/sessions/create")
    @Operation(summary = "创建或获取会话")
    public CommonResult<AppCsSessionRespVO> createSession(
            @Valid @RequestBody AppCsSessionCreateReqVO reqVO,
            @RequestHeader(value = "X-Tenant-Code", required = false) String tenantCodeHeader) {
        return success(appCsSessionService.createOrGet(
                StrUtil.blankToDefault(reqVO.getShopCode(),
                        StrUtil.blankToDefault(reqVO.getTenantCode(), tenantCodeHeader))));
    }

    @GetMapping("/messages/page")
    @Operation(summary = "拉消息")
    public CommonResult<PageResult<AppCsMessageRespVO>> messagePage(
            @Valid AppCsMessagePageReqVO reqVO,
            @RequestHeader(value = "X-Tenant-Code", required = false) String tenantCodeHeader) {
        return success(appCsMessageService.getAppPage(
                StrUtil.blankToDefault(reqVO.getShopCode(),
                        StrUtil.blankToDefault(reqVO.getTenantCode(), tenantCodeHeader)), reqVO));
    }

    @PostMapping("/messages/create")
    @Operation(summary = "发消息")
    public CommonResult<AppCsMessageRespVO> createMessage(
            @Valid @RequestBody AppCsMessageCreateReqVO reqVO,
            @RequestHeader(value = "X-Tenant-Code", required = false) String tenantCodeHeader) {
        return success(appCsMessageService.createUserMessage(
                StrUtil.blankToDefault(reqVO.getShopCode(),
                        StrUtil.blankToDefault(reqVO.getTenantCode(), tenantCodeHeader)), reqVO));
    }

}
