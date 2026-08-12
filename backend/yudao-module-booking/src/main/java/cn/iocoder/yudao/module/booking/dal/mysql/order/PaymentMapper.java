package cn.iocoder.yudao.module.booking.dal.mysql.order;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.PaymentDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 支付单 Mapper
 */
@Mapper
public interface PaymentMapper extends BaseMapperX<PaymentDO> {

    /**
     * 按支付单号查询
     *
     * @param payNo 支付单号
     * @return 支付单
     */
    default PaymentDO selectByPayNo(String payNo) {
        return selectOne(PaymentDO::getPayNo, payNo);
    }

    /**
     * 按订单查询最新一条支付单
     *
     * @param orderId 订单编号
     * @return 支付单
     */
    default PaymentDO selectByOrderId(Long orderId) {
        return selectOne(PaymentDO::getOrderId, orderId);
    }

}
