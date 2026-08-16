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
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.cs.CsSessionMapper;
import cn.iocoder.yudao.module.booking.enums.CsSessionStatusEnum;
import cn.iocoder.yudao.module.booking.framework.scope.StaffScopeService;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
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
    @Resource
    private MerchantService merchantService;
    @Resource
    private StaffScopeService staffScopeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppCsSessionRespVO createOrGet(String entryCode) {
        // 1. 解析店铺与当前用户
        ShopDO shop = bookingTenantService.resolveShopByEntryCode(entryCode);
        if (shop == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        MerchantDO merchant = merchantService.getRequired(shop.getMerchantId());
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        AppCsSessionRespVO[] holder = new AppCsSessionRespVO[1];
        TenantUtils.execute(shop.getTenantId(), () -> {
            // 2. 本店已有 OPEN 会话则复用
            CsSessionDO open = csSessionMapper.selectOpenByShopIdAndUserId(shop.getId(), userId);
            if (open != null) {
                holder[0] = BeanUtils.toBean(open, AppCsSessionRespVO.class);
                return;
            }
            // 3. 新建会话
            CsSessionDO session = new CsSessionDO();
            session.setMerchantId(merchant.getId());
            session.setShopId(shop.getId());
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
    public PageResult<MerchantCsSessionRespVO> getMerchantPage(MerchantCsSessionPageReqVO reqVO) {
        Long[] filter = staffScopeService.applyFilter(reqVO.getMerchantId(), reqVO.getShopId());
        reqVO.setMerchantId(filter[0]);
        reqVO.setShopId(filter[1]);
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
