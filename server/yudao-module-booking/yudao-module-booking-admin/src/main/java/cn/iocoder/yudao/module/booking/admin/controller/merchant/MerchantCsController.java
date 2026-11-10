package cn.iocoder.yudao.module.booking.admin.controller.merchant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsMessageCreateReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsMessagePageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsMessageRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsSessionCloseReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsSessionPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsSessionRespVO;
import cn.iocoder.yudao.module.booking.admin.service.cs.AdminCsMessageService;
import cn.iocoder.yudao.module.booking.admin.service.cs.AdminCsSessionService;
import cn.iocoder.yudao.module.booking.service.cs.CsSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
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
 * 权限：booking:merchant-cs:query/reply
 */
@Tag(name = "管理端 - 企业客服")
@RestController
@RequestMapping("/booking/merchant/cs")
@Validated
public class MerchantCsController {

    @Resource
    private CsSessionService csSessionService;
    @Resource
    private AdminCsSessionService adminCsSessionService;
    @Resource
    private AdminCsMessageService adminCsMessageService;

    /**
     * 会话分页
     *
     * @param reqVO 筛选
     * @return 分页
     */
    @GetMapping("/sessions/page")
    @Operation(summary = "会话分页")
    @PreAuthorize("@ss.hasPermission('booking:merchant-cs:query')")
    public CommonResult<PageResult<MerchantCsSessionRespVO>> sessionPage(@Valid MerchantCsSessionPageReqVO reqVO) {
        return success(adminCsSessionService.getMerchantPage(reqVO));
    }

    /**
     * 会话消息分页
     *
     * @param reqVO 会话编号
     * @return 分页
     */
    @GetMapping("/messages/page")
    @Operation(summary = "会话消息分页")
    @PreAuthorize("@ss.hasPermission('booking:merchant-cs:query')")
    public CommonResult<PageResult<MerchantCsMessageRespVO>> messagePage(@Valid MerchantCsMessagePageReqVO reqVO) {
        return success(adminCsMessageService.getMerchantPage(reqVO));
    }

    /**
     * 客服回复
     *
     * @param reqVO 消息
     * @return 已发送消息
     */
    @PostMapping("/messages/create")
    @Operation(summary = "客服回复")
    @PreAuthorize("@ss.hasPermission('booking:merchant-cs:reply')")
    public CommonResult<MerchantCsMessageRespVO> createMessage(
            @Valid @RequestBody MerchantCsMessageCreateReqVO reqVO) {
        return success(adminCsMessageService.createStaffMessage(reqVO));
    }

    /**
     * 关闭会话
     *
     * @param reqVO 会话编号
     * @return 是否成功
     */
    @PostMapping("/sessions/close")
    @Operation(summary = "关闭会话")
    @PreAuthorize("@ss.hasPermission('booking:merchant-cs:reply')")
    public CommonResult<Boolean> close(@Valid @RequestBody MerchantCsSessionCloseReqVO reqVO) {
        csSessionService.close(reqVO.getSessionId());
        return success(true);
    }

}
