package cn.iocoder.yudao.module.booking.controller.admin.merchant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantCsMessageCreateReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantCsMessagePageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantCsMessageRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantCsSessionCloseReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantCsSessionPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantCsSessionRespVO;
import cn.iocoder.yudao.module.booking.service.cs.CsMessageService;
import cn.iocoder.yudao.module.booking.service.cs.CsSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理端 - 企业客服会话与回复。
 * <p>
 * 权限标识预留：booking:merchant-cs:query/reply（菜单 SQL 见 booking.sql，09 批接入套餐）
 */
@Tag(name = "管理端 - 企业客服")
@RestController
@RequestMapping("/booking/merchant/cs")
@Validated
public class MerchantCsController {

    @Resource
    private CsSessionService csSessionService;
    @Resource
    private CsMessageService csMessageService;

    @GetMapping("/sessions/page")
    @Operation(summary = "会话分页")
    public CommonResult<PageResult<MerchantCsSessionRespVO>> sessionPage(@Valid MerchantCsSessionPageReqVO reqVO) {
        return success(csSessionService.getMerchantPage(reqVO));
    }

    @GetMapping("/messages/page")
    @Operation(summary = "会话消息分页")
    public CommonResult<PageResult<MerchantCsMessageRespVO>> messagePage(@Valid MerchantCsMessagePageReqVO reqVO) {
        return success(csMessageService.getMerchantPage(reqVO));
    }

    @PostMapping("/messages/create")
    @Operation(summary = "客服回复")
    public CommonResult<MerchantCsMessageRespVO> createMessage(
            @Valid @RequestBody MerchantCsMessageCreateReqVO reqVO) {
        return success(csMessageService.createStaffMessage(reqVO));
    }

    @PostMapping("/sessions/close")
    @Operation(summary = "关闭会话")
    public CommonResult<Boolean> close(@Valid @RequestBody MerchantCsSessionCloseReqVO reqVO) {
        csSessionService.close(reqVO.getSessionId());
        return success(true);
    }

}
