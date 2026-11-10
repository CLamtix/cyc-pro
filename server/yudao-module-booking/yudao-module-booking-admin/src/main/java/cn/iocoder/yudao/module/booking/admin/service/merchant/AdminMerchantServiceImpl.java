package cn.iocoder.yudao.module.booking.admin.service.merchant;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCreateReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantUpdateReqVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.merchant.MerchantMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.shop.ShopMapper;
import cn.iocoder.yudao.module.booking.enums.BookingStatusEnum;
import cn.iocoder.yudao.module.booking.framework.scope.StaffScope;
import cn.iocoder.yudao.module.booking.framework.scope.StaffScopeService;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.util.BookingFileHelper;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
import cn.iocoder.yudao.module.system.dal.mysql.tenant.TenantMapper;
import cn.iocoder.yudao.module.system.enums.tenant.TenantTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.MERCHANT_CANCELLED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.MERCHANT_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.MERCHANT_SYSTEM_TENANT_NOT_ALLOWED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.STAFF_SCOPE_DENIED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.STAFF_SCOPE_NOT_BOUND;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.TENANT_NOT_EXISTS;

/**
 * 管理端商户：租户内创建、更新、查询与运营注销
 */
@Service
@Validated
@Slf4j
public class AdminMerchantServiceImpl implements AdminMerchantService {

    @Resource
    private MerchantMapper merchantMapper;
    @Resource
    private ShopMapper shopMapper;
    @Resource
    private TenantMapper tenantMapper;
    @Resource
    private BookingFileHelper bookingFileHelper;
    @Resource
    private StaffScopeService staffScopeService;
    @Resource
    private MerchantService merchantService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createMerchant(MerchantCreateReqVO reqVO) {
        // 仅租户级可建商户
        if (!staffScopeService.getCurrent().isTenantWide()) {
            throw exception(STAFF_SCOPE_DENIED);
        }
        TenantDO tenant = getRequiredCurrentNormalTenant();
        String merchantCode = merchantService.generateMerchantCode();
        String logoUrl = bookingFileHelper.promoteUrl(reqVO.getLogoUrl(), tenant.getId(), merchantCode);
        MerchantDO merchant = MerchantDO.builder()
                .merchantCode(merchantCode)
                .shortName(reqVO.getShortName())
                .logoUrl(logoUrl)
                .category(reqVO.getCategory())
                .wxMchId(reqVO.getWxMchId())
                .status(BookingStatusEnum.DRAFT.getStatus())
                .bookingStatus(BookingStatusEnum.DRAFT.getStatus()) // 兼容列，P3 起业务以 status 为准
                .build();
        merchant.setTenantId(tenant.getId());
        merchantMapper.insert(merchant);
        log.info("[createMerchant][tenantId={} merchantId={} code={}]", tenant.getId(), merchant.getId(), merchantCode);
        return merchant.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMerchant(MerchantUpdateReqVO reqVO) {
        MerchantDO merchant = getRequiredInCurrentTenant(reqVO.getId());
        staffScopeService.assertMerchantAccessible(merchant.getId());
        assertNotCancelled(merchant);
        String logoUrl = bookingFileHelper.promoteUrl(reqVO.getLogoUrl(), merchant.getTenantId(),
                StrUtil.blankToDefault(merchant.getMerchantCode(), merchant.getTenantCode()));
        MerchantDO update = new MerchantDO();
        update.setId(merchant.getId());
        update.setShortName(reqVO.getShortName());
        update.setLogoUrl(logoUrl);
        update.setCategory(reqVO.getCategory());
        update.setWxMchId(reqVO.getWxMchId());
        merchantMapper.updateById(update);
    }

    @Override
    public MerchantRespVO getMerchant(Long id) {
        MerchantDO merchant = getRequiredInCurrentTenant(id);
        staffScopeService.assertMerchantAccessible(merchant.getId());
        return BeanUtils.toBean(merchant, MerchantRespVO.class);
    }

    @Override
    public PageResult<MerchantRespVO> getMerchantPage(MerchantPageReqVO reqVO) {
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        StaffScope scope = staffScopeService.getCurrent();
        String shortName = reqVO.getShortName();
        String status = reqVO.getStatus();
        if (scope.getLevel() == StaffScope.Level.SHOP || scope.getLevel() == StaffScope.Level.MERCHANT) {
            if (scope.getMerchantId() == null) {
                throw exception(STAFF_SCOPE_NOT_BOUND);
            }
            // 子账号仅看本商户
            MerchantDO merchant = getRequiredInCurrentTenant(scope.getMerchantId());
            return new PageResult<>(Collections.singletonList(BeanUtils.toBean(merchant, MerchantRespVO.class)), 1L);
        }
        PageResult<MerchantDO> page = merchantMapper.selectPageByTenant(tenantId, shortName, status, reqVO);
        return BeanUtils.toBean(page, MerchantRespVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelMerchant(Long merchantId) {
        MerchantDO merchant = TenantUtils.executeIgnore(() -> merchantMapper.selectById(merchantId));
        if (merchant == null) {
            throw exception(MERCHANT_NOT_EXISTS);
        }
        assertNormalTenantById(merchant.getTenantId());
        if (BookingStatusEnum.CANCELLED.getStatus().equals(merchant.getStatus())) {
            return;
        }
        MerchantDO update = new MerchantDO();
        update.setId(merchant.getId());
        update.setStatus(BookingStatusEnum.CANCELLED.getStatus());
        TenantUtils.executeIgnore(() -> merchantMapper.updateById(update));

        List<ShopDO> shops = TenantUtils.executeIgnore(() -> shopMapper.selectListByMerchantId(merchantId));
        if (CollUtil.isNotEmpty(shops)) {
            for (ShopDO shop : shops) {
                if (BookingStatusEnum.CANCELLED.getStatus().equals(shop.getBookingStatus())) {
                    continue;
                }
                ShopDO shopUpdate = new ShopDO();
                shopUpdate.setId(shop.getId());
                shopUpdate.setBookingStatus(BookingStatusEnum.CANCELLED.getStatus());
                TenantUtils.executeIgnore(() -> shopMapper.updateById(shopUpdate));
            }
        }
        log.info("[cancelMerchant][merchantId={}] 注销并级联店铺", merchantId);
    }

    private MerchantDO getRequiredInCurrentTenant(Long id) {
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        MerchantDO merchant = merchantMapper.selectById(id);
        if (merchant == null || !Objects.equals(merchant.getTenantId(), tenantId)) {
            throw exception(MERCHANT_NOT_EXISTS);
        }
        return merchant;
    }

    private void assertNotCancelled(MerchantDO merchant) {
        if (BookingStatusEnum.CANCELLED.getStatus().equals(merchant.getStatus())) {
            throw exception(MERCHANT_CANCELLED);
        }
    }

    private TenantDO getRequiredCurrentNormalTenant() {
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        TenantDO tenant = tenantMapper.selectById(tenantId);
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        assertNormalTenant(tenant);
        return tenant;
    }

    private void assertNormalTenantById(Long tenantId) {
        TenantDO tenant = TenantUtils.executeIgnore(() -> tenantMapper.selectById(tenantId));
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        assertNormalTenant(tenant);
    }

    private void assertNormalTenant(TenantDO tenant) {
        if (isSystemTenant(tenant)) {
            throw exception(MERCHANT_SYSTEM_TENANT_NOT_ALLOWED);
        }
    }

    private boolean isSystemTenant(TenantDO tenant) {
        if (tenant == null) {
            return false;
        }
        if (tenant.getTenantType() != null) {
            return Objects.equals(tenant.getTenantType(), TenantTypeEnum.SYSTEM.getType());
        }
        return Objects.equals(tenant.getPackageId(), TenantDO.PACKAGE_ID_SYSTEM);
    }

}
