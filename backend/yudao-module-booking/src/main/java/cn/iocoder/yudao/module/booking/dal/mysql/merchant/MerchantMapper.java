package cn.iocoder.yudao.module.booking.dal.mysql.merchant;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantPageReqVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 商家经营资料 Mapper
 */
@Mapper
public interface MerchantMapper extends BaseMapperX<MerchantDO> {

    default MerchantDO selectByTenantId(Long tenantId) {
        return selectOne(MerchantDO::getTenantId, tenantId);
    }

    default MerchantDO selectByMerchantCode(String merchantCode) {
        return selectOne(MerchantDO::getMerchantCode, merchantCode);
    }

    default MerchantDO selectByTenantCode(String tenantCode) {
        return selectOne(MerchantDO::getTenantCode, tenantCode);
    }

    default List<MerchantDO> selectListByTenantIds(Collection<Long> tenantIds) {
        return selectList(MerchantDO::getTenantId, tenantIds);
    }

    default List<MerchantDO> selectListByTenantId(Long tenantId) {
        return selectList(new LambdaQueryWrapperX<MerchantDO>()
                .eq(MerchantDO::getTenantId, tenantId)
                .orderByDesc(MerchantDO::getId));
    }

    default PageResult<MerchantDO> selectPageByTenant(Long tenantId, String shortName, String status,
                                                      cn.iocoder.yudao.framework.common.pojo.PageParam pageParam) {
        return selectPage(pageParam, new LambdaQueryWrapperX<MerchantDO>()
                .eq(MerchantDO::getTenantId, tenantId)
                .likeIfPresent(MerchantDO::getShortName, shortName)
                .eqIfPresent(MerchantDO::getStatus, status)
                .orderByDesc(MerchantDO::getId));
    }

    default PageResult<MerchantDO> selectOpsPage(OpsTenantPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MerchantDO>()
                .likeIfPresent(MerchantDO::getTenantCode, reqVO.getTenantCode())
                .eqIfPresent(MerchantDO::getBookingStatus, reqVO.getBookingStatus())
                .orderByDesc(MerchantDO::getId));
    }

}
