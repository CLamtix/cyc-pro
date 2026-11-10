package cn.iocoder.yudao.module.booking.service.cs;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.booking.dal.dataobject.cs.CsSessionDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.mysql.cs.CsSessionMapper;
import cn.iocoder.yudao.module.booking.enums.CsSessionStatusEnum;
import cn.iocoder.yudao.module.booking.framework.scope.StaffScopeService;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.CS_SESSION_CLOSED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.CS_SESSION_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.TENANT_NOT_EXISTS;

/**
 * 客服会话服务
 */
@Service
@Validated
@Slf4j
public class CsSessionServiceImpl implements CsSessionService {

    @Resource
    private CsSessionMapper csSessionMapper;
    @Resource
    private BookingTenantService bookingTenantService;
    @Resource
    private StaffScopeService staffScopeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close(Long sessionId) {
        CsSessionDO session = getRequired(sessionId);
        staffScopeService.assertShopAccessible(session.getMerchantId(), session.getShopId());
        if (CsSessionStatusEnum.CLOSED.getStatus().equals(session.getStatus())) {
            throw exception(CS_SESSION_CLOSED);
        }
        Long staffId = SecurityFrameworkUtils.getLoginUserId();
        CsSessionDO update = new CsSessionDO();
        update.setId(sessionId);
        update.setStatus(CsSessionStatusEnum.CLOSED.getStatus());
        if (session.getStaffId() == null) {
            update.setStaffId(staffId);
        }
        csSessionMapper.updateById(update);
    }

    @Override
    public CsSessionDO getRequired(Long sessionId) {
        CsSessionDO session = csSessionMapper.selectById(sessionId);
        if (session == null) {
            throw exception(CS_SESSION_NOT_EXISTS);
        }
        return session;
    }

    /**
     * 按入口码取商户（保留给 close 等兼容路径）
     *
     * @param entryCode shopCode 或兼容旧 tenantCode
     * @return 商户
     */
    private MerchantDO requireTenant(String entryCode) {
        if (StrUtil.isBlank(entryCode)) {
            throw exception(TENANT_NOT_EXISTS);
        }
        MerchantDO merchant = bookingTenantService.getByTenantCode(entryCode);
        if (merchant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        return merchant;
    }

}
