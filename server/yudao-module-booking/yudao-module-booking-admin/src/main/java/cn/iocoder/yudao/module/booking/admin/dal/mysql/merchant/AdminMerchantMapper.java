package cn.iocoder.yudao.module.booking.admin.dal.mysql.merchant;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsTenantPageReqVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.mysql.merchant.MerchantMapper;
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
