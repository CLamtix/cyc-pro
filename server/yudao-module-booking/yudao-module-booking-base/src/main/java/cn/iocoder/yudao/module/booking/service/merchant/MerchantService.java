package cn.iocoder.yudao.module.booking.service.merchant;

import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.util.BookingCodeGenerator;

import java.util.Collection;
import java.util.List;

/**
 * 商户 Service：租户内 CRUD；注销仅运营端
 */
public interface MerchantService {

    /**
     * 生成唯一 merchant_code
     *
     * @return 8 位大写字母+数字商户码
     * @see BookingCodeGenerator#nextMerchantCode()
     */
    String generateMerchantCode();

    /**
     * 按主键查询，不存在抛错
     *
     * @param id 商户编号
     * @return 商户
     */
    MerchantDO getRequired(Long id);

    /**
     * 按租户编号查询（多商户时勿依赖；过渡期存量 1:1）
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
     * 按小程序兼容入口 code 查询（忽略租户隔离；P7 前）
     *
     * @param tenantCode 旧企业 code
     * @return 商家，可空
     */
    MerchantDO getByTenantCode(String tenantCode);

    /**
     * 按商户 code 查询
     *
     * @param merchantCode 商户入口码
     * @return 商家，可空
     */
    MerchantDO getByMerchantCode(String merchantCode);

    /**
     * 按租户编号批量查询
     *
     * @param tenantIds 租户编号集合
     * @return 商家列表
     */
    List<MerchantDO> listByTenantIds(Collection<Long> tenantIds);

    /**
     * 同步商户 status（按下属店开业情况；注销态不改）
     *
     * @param merchantId 商户编号
     */
    void refreshStatusByShops(Long merchantId);

}
