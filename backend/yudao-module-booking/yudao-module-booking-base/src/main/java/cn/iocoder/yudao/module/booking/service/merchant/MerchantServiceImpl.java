package cn.iocoder.yudao.module.booking.service.merchant;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.merchant.MerchantMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.shop.ShopMapper;
import cn.iocoder.yudao.module.booking.enums.BookingStatusEnum;
import cn.iocoder.yudao.module.booking.util.BookingCodeGenerator;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.MERCHANT_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.TENANT_NOT_EXISTS;

/**
 * 商户 Service 实现
 */
@Service
@Validated
public class MerchantServiceImpl implements MerchantService {

    @Resource
    private MerchantMapper merchantMapper;
    @Resource
    private ShopMapper shopMapper;
    @Resource
    private BookingCodeGenerator bookingCodeGenerator;

    @Override
    public String generateMerchantCode() {
        return bookingCodeGenerator.nextMerchantCode();
    }

    @Override
    public MerchantDO getRequired(Long id) {
        MerchantDO merchant = TenantUtils.executeIgnore(() -> merchantMapper.selectById(id));
        if (merchant == null) {
            throw exception(MERCHANT_NOT_EXISTS);
        }
        return merchant;
    }

    @Override
    public MerchantDO getByTenantId(Long tenantId) {
        if (tenantId == null) {
            return null;
        }
        return TenantUtils.executeIgnore(() -> merchantMapper.selectByTenantId(tenantId));
    }

    @Override
    public MerchantDO getRequiredByTenantId(Long tenantId) {
        MerchantDO merchant = getByTenantId(tenantId);
        if (merchant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        return merchant;
    }

    @Override
    public MerchantDO getByTenantCode(String tenantCode) {
        if (StrUtil.isBlank(tenantCode)) {
            return null;
        }
        return TenantUtils.executeIgnore(() -> merchantMapper.selectByTenantCode(tenantCode));
    }

    @Override
    public MerchantDO getByMerchantCode(String merchantCode) {
        if (StrUtil.isBlank(merchantCode)) {
            return null;
        }
        return TenantUtils.executeIgnore(() -> merchantMapper.selectByMerchantCode(merchantCode));
    }

    @Override
    public List<MerchantDO> listByTenantIds(Collection<Long> tenantIds) {
        if (CollUtil.isEmpty(tenantIds)) {
            return Collections.emptyList();
        }
        return TenantUtils.executeIgnore(() -> merchantMapper.selectListByTenantIds(tenantIds));
    }

    @Override
    public void refreshStatusByShops(Long merchantId) {
        MerchantDO merchant = getRequired(merchantId);
        if (BookingStatusEnum.CANCELLED.getStatus().equals(merchant.getStatus())) {
            return;
        }
        Long openCount = TenantUtils.executeIgnore(() ->
                shopMapper.selectCountByMerchantIdAndBookingStatus(merchantId, BookingStatusEnum.OPEN.getStatus()));
        String target = (openCount != null && openCount > 0)
                ? BookingStatusEnum.OPEN.getStatus()
                : BookingStatusEnum.CLOSED.getStatus();
        // 尚无任何店开业过则保持 DRAFT
        if (BookingStatusEnum.DRAFT.getStatus().equals(merchant.getStatus())
                && BookingStatusEnum.CLOSED.getStatus().equals(target)) {
            Long anyOpened = TenantUtils.executeIgnore(() -> shopMapper.selectCount(new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<ShopDO>()
                    .eq(ShopDO::getMerchantId, merchantId)
                    .in(ShopDO::getBookingStatus,
                            BookingStatusEnum.OPEN.getStatus(),
                            BookingStatusEnum.CLOSED.getStatus())));
            if (anyOpened == null || anyOpened <= 0) {
                return;
            }
        }
        if (Objects.equals(merchant.getStatus(), target)) {
            return;
        }
        MerchantDO update = new MerchantDO();
        update.setId(merchantId);
        update.setStatus(target);
        TenantUtils.executeIgnore(() -> merchantMapper.updateById(update));
    }

}
