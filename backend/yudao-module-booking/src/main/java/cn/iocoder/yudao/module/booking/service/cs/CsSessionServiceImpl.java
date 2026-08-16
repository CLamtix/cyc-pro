package cn.iocoder.yudao.module.booking.service.cs;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantCsSessionPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantCsSessionRespVO;
import cn.iocoder.yudao.module.booking.controller.app.cs.vo.AppCsSessionRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.cs.CsSessionDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.mysql.cs.CsSessionMapper;
import cn.iocoder.yudao.module.booking.enums.CsSessionStatusEnum;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppCsSessionRespVO createOrGet(String tenantCode) {
        // 1. 解析租户与当前用户
        MerchantDO merchant = requireTenant(tenantCode);
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        AppCsSessionRespVO[] holder = new AppCsSessionRespVO[1];
        TenantUtils.execute(merchant.getTenantId(), () -> {
            // 2. 已有 OPEN 会话则复用
            CsSessionDO open = csSessionMapper.selectOpenByUserId(userId);
            if (open != null) {
                holder[0] = BeanUtils.toBean(open, AppCsSessionRespVO.class);
                return;
            }
            // 3. 新建会话
            CsSessionDO session = new CsSessionDO();
            session.setUserId(userId);
            session.setStatus(CsSessionStatusEnum.OPEN.getStatus());
            session.setLastMsgAt(LocalDateTime.now());
            csSessionMapper.insert(session);
            holder[0] = BeanUtils.toBean(session, AppCsSessionRespVO.class);
        });
        return holder[0];
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close(Long sessionId) {
        CsSessionDO session = getRequired(sessionId);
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
    public PageResult<MerchantCsSessionRespVO> getMerchantPage(MerchantCsSessionPageReqVO reqVO) {
        PageResult<CsSessionDO> page = csSessionMapper.selectMerchantPage(reqVO);
        List<MerchantCsSessionRespVO> list = page.getList() == null ? Collections.emptyList()
                : page.getList().stream()
                .map(item -> BeanUtils.toBean(item, MerchantCsSessionRespVO.class))
                .collect(Collectors.toList());
        return new PageResult<>(list, page.getTotal());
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
     * 按 code 取租户
     *
     * @param tenantCode 企业 code
     * @return 租户
     */
    private MerchantDO requireTenant(String tenantCode) {
        if (StrUtil.isBlank(tenantCode)) {
            throw exception(TENANT_NOT_EXISTS);
        }
        MerchantDO merchant = bookingTenantService.getByTenantCode(tenantCode);
        if (merchant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        return merchant;
    }

}
