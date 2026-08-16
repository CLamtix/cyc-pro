package cn.iocoder.yudao.module.booking.service.merchant;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.mysql.merchant.MerchantMapper;
import cn.iocoder.yudao.module.booking.enums.BookingStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.TENANT_NOT_EXISTS;

/**
 * 商家经营资料 Service 实现
 */
@Service
@Validated
public class MerchantServiceImpl implements MerchantService {

    @Resource
    private MerchantMapper merchantMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MerchantDO initForTenant(Long tenantId) {
        MerchantDO exists = TenantUtils.executeIgnore(() -> merchantMapper.selectByTenantId(tenantId));
        if (exists != null) {
            return exists;
        }
        MerchantDO merchant = new MerchantDO();
        merchant.setTenantId(tenantId);
        merchant.setBookingStatus(BookingStatusEnum.DRAFT.getStatus());
        try {
            TenantUtils.executeIgnore(() -> merchantMapper.insert(merchant));
        } catch (DuplicateKeyException ignored) {
            return TenantUtils.executeIgnore(() -> merchantMapper.selectByTenantId(tenantId));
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
    public List<MerchantDO> listByTenantIds(Collection<Long> tenantIds) {
        if (CollUtil.isEmpty(tenantIds)) {
            return Collections.emptyList();
        }
        return TenantUtils.executeIgnore(() -> merchantMapper.selectListByTenantIds(tenantIds));
    }

}
