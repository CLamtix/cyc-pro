package cn.iocoder.era.module.booking.dal.mysql.order;

import cn.iocoder.era.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.era.module.booking.dal.dataobject.order.RefundDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 退款单 Mapper
 */
@Mapper
public interface RefundMapper extends BaseMapperX<RefundDO> {

    /**
     * 按退款单号查询
     *
     * @param refundNo 退款单号
     * @return 退款单
     */
    default RefundDO selectByRefundNo(String refundNo) {
        return selectOne(RefundDO::getRefundNo, refundNo);
    }

}
