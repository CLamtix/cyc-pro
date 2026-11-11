package com.cyc.era.module.booking.admin.dal.mysql.merchant;

import com.cyc.era.framework.common.pojo.PageResult;
import com.cyc.era.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.cyc.era.module.booking.admin.controller.ops.vo.OpsTenantPageReqVO;
import com.cyc.era.module.booking.dal.dataobject.merchant.MerchantDO;
import com.cyc.era.module.booking.dal.mysql.merchant.MerchantMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理端商家运营分页
 */
@Mapper
public interface AdminMerchantMapper extends MerchantMapper {

    default PageResult<MerchantDO> selectOpsPage(OpsTenantPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MerchantDO>()
                .likeIfPresent(MerchantDO::getTenantCode, reqVO.getTenantCode())
                .eqIfPresent(MerchantDO::getBookingStatus, reqVO.getBookingStatus())
                .orderByDesc(MerchantDO::getId));
    }

}
