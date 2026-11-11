package com.cyc.era.module.system.dal.mysql.tenant;

import com.cyc.era.framework.common.pojo.PageResult;
import com.cyc.era.framework.mybatis.core.mapper.BaseMapperX;
import com.cyc.era.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.cyc.era.framework.mybatis.core.util.MyBatisUtils;
import com.cyc.era.module.system.controller.admin.tenant.vo.tenant.TenantPageReqVO;
import com.cyc.era.module.system.dal.dataobject.tenant.TenantDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TenantMapper extends BaseMapperX<TenantDO> {

    default PageResult<TenantDO> selectPage(TenantPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TenantDO>()
                .likeIfPresent(TenantDO::getName, reqVO.getName())
                .likeIfPresent(TenantDO::getContactName, reqVO.getContactName())
                .likeIfPresent(TenantDO::getContactMobile, reqVO.getContactMobile())
                .eqIfPresent(TenantDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(TenantDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TenantDO::getId));
    }

    default TenantDO selectByName(String name) {
        return selectOne(TenantDO::getName, name);
    }

    default TenantDO selectByTenantCode(String tenantCode) {
        return selectOne(TenantDO::getTenantCode, tenantCode);
    }

    default List<TenantDO> selectListByWebsite(String website) {
        return selectList(new LambdaQueryWrapperX<TenantDO>()
                .apply(MyBatisUtils.findInSet("websites"), website));
    }

    default Long selectCountByPackageId(Long packageId) {
        return selectCount(TenantDO::getPackageId, packageId);
    }

    default List<TenantDO> selectListByPackageId(Long packageId) {
        return selectList(TenantDO::getPackageId, packageId);
    }

    default List<TenantDO> selectListByStatus(Integer status) {
        return selectList(TenantDO::getStatus, status);
    }

    default Long selectCountByTenantType(Integer tenantType) {
        return selectCount(TenantDO::getTenantType, tenantType);
    }

}
