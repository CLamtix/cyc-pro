package cn.iocoder.yudao.module.booking.controller.admin.job;

import cn.iocoder.yudao.framework.common.biz.system.permission.PermissionCommonApi;
import cn.iocoder.yudao.framework.common.biz.system.tenant.TenantCommonApi;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.controller.admin.job.vo.ScheduledJobTriggerReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.job.vo.ScheduledJobTypeRespVO;
import cn.iocoder.yudao.module.booking.enums.job.ScheduledJobTypeEnum;
import cn.iocoder.yudao.module.booking.job.BookingSmsRetryJob;
import cn.iocoder.yudao.module.booking.job.IotCommandRetryJob;
import cn.iocoder.yudao.module.booking.job.OrderAutoPowerJob;
import cn.iocoder.yudao.module.booking.job.OrderTimeoutCloseJob;
import cn.iocoder.yudao.module.infra.job.logger.AccessLogCleanJob;
import cn.iocoder.yudao.module.infra.job.logger.ErrorLogCleanJob;
import cn.iocoder.yudao.module.system.job.token.TokenCleanJob;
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

import java.util.Arrays;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.SCHEDULED_JOB_TRIGGER_NOT_ALLOWED;

/**
 * 管理后台 - 定时任务手动触发
 * <p>
 * 权限：infra:scheduled-job:query / trigger；另校验系统租户 + super_admin
 */
@Tag(name = "管理后台 - 定时任务")
@RestController
@RequestMapping("/infra/scheduled-job")
@Validated
@TenantIgnore
public class ScheduledJobController {

    private static final String ROLE_SUPER_ADMIN = "super_admin";

    @Resource
    private OrderTimeoutCloseJob orderTimeoutCloseJob;
    @Resource
    private OrderAutoPowerJob orderAutoPowerJob;
    @Resource
    private IotCommandRetryJob iotCommandRetryJob;
    @Resource
    private BookingSmsRetryJob bookingSmsRetryJob;
    @Resource
    private AccessLogCleanJob accessLogCleanJob;
    @Resource
    private ErrorLogCleanJob errorLogCleanJob;
    @Resource
    private TokenCleanJob tokenCleanJob;
    @Resource
    private TenantCommonApi tenantCommonApi;
    @Resource
    private PermissionCommonApi permissionCommonApi;

    @GetMapping("/types")
    @Operation(summary = "获得定时任务类型列表")
    @PreAuthorize("@ss.hasPermission('infra:scheduled-job:query')")
    public CommonResult<List<ScheduledJobTypeRespVO>> getTypes() {
        return success(Arrays.stream(ScheduledJobTypeEnum.values())
                .map(type -> new ScheduledJobTypeRespVO(type.name(), type.getName()))
                .toList());
    }

    @PostMapping("/trigger")
    @Operation(summary = "手动触发定时任务")
    @PreAuthorize("@ss.hasPermission('infra:scheduled-job:trigger')")
    public CommonResult<Boolean> trigger(@Valid @RequestBody ScheduledJobTriggerReqVO reqVO) {
        validateSystemSuperAdmin();
        switch (reqVO.getJobType()) {
            case ORDER_TIMEOUT_CLOSE -> orderTimeoutCloseJob.closeExpiredOrders();
            case ORDER_AUTO_POWER -> orderAutoPowerJob.autoPower();
            case IOT_COMMAND_RETRY -> iotCommandRetryJob.retryFailedCommands();
            case BOOKING_SMS_RETRY -> bookingSmsRetryJob.retryFailed();
            case ACCESS_LOG_CLEAN -> accessLogCleanJob.execute();
            case ERROR_LOG_CLEAN -> errorLogCleanJob.execute();
            case TOKEN_CLEAN -> tokenCleanJob.execute();
        }
        return success(true);
    }

    /**
     * 校验当前登录用户为系统租户的超级管理员
     */
    private void validateSystemSuperAdmin() {
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        if (loginUser == null || loginUser.getTenantId() == null) {
            throw exception(SCHEDULED_JOB_TRIGGER_NOT_ALLOWED);
        }
        if (!tenantCommonApi.isSystemTenant(loginUser.getTenantId())) {
            throw exception(SCHEDULED_JOB_TRIGGER_NOT_ALLOWED);
        }
        if (!permissionCommonApi.hasAnyRoles(loginUser.getId(), ROLE_SUPER_ADMIN)) {
            throw exception(SCHEDULED_JOB_TRIGGER_NOT_ALLOWED);
        }
    }

}
