package cn.iocoder.yudao.module.booking.service.merchant;

import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;

import java.util.Collection;
import java.util.List;

/**
 * 商家经营资料 Service
 */
public interface MerchantService {

    /**
     * 为普通租户初始化空商家行（幂等）
     *
     * @param tenantId 租户编号
     * @return 商家
     */
    MerchantDO initForTenant(Long tenantId);

    /**
     * 按租户编号查询
     *
     * @param tenantId 租户编号
     * @return 商家，可空
     */
    MerchantDO getByTenantId(Long tenantId);

    /**
     * 按租户编号查询，不存在则抛错
     *
     * @param tenantId 租户编号
     * @return 商家
     */
    MerchantDO getRequiredByTenantId(Long tenantId);

    /**
     * 按小程序 code 查询（忽略租户隔离）
     *
     * @param tenantCode 企业 code
     * @return 商家，可空
     */
    MerchantDO getByTenantCode(String tenantCode);

    /**
     * 按租户编号批量查询
     *
     * @param tenantIds 租户编号集合
     * @return 商家列表
     */
    List<MerchantDO> listByTenantIds(Collection<Long> tenantIds);

}
