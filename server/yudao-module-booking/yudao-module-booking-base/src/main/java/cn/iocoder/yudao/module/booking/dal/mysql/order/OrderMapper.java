package cn.iocoder.yudao.module.booking.dal.mysql.order;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.booking.enums.OrderPowerStatusEnum;
import cn.iocoder.yudao.module.booking.enums.OrderStatusEnum;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 预约订单 Mapper
 */
@Mapper
public interface OrderMapper extends BaseMapperX<OrderDO> {

    /**
     * 按业务单号查询
     *
     * @param orderNo 业务单号
     * @return 订单
     */
    default OrderDO selectByOrderNo(String orderNo) {
        return selectOne(OrderDO::getOrderNo, orderNo);
    }

    /**
     * 超时未支付订单（CREATED 且 pay_expire_at &lt; now）
     *
     * @param now   当前时间
     * @param limit 条数上限
     * @return 订单列表
     */
    default List<OrderDO> selectTimeoutCreated(LocalDateTime now, int limit) {
        return selectList(new LambdaQueryWrapperX<OrderDO>()
                .eq(OrderDO::getStatus, OrderStatusEnum.CREATED.getStatus())
                .lt(OrderDO::getPayExpireAt, now)
                .orderByAsc(OrderDO::getPayExpireAt)
                .last("LIMIT " + limit));
    }

    /**
     * 已到开始时间、未结束、待开闸的 PAID 订单
     *
     * @param now   当前时间
     * @param limit 条数上限
     * @return 订单列表
     */
    default List<OrderDO> selectDueAutoPowerOn(LocalDateTime now, int limit) {
        return selectList(new LambdaQueryWrapperX<OrderDO>()
                .eq(OrderDO::getStatus, OrderStatusEnum.PAID.getStatus())
                .le(OrderDO::getStartAt, now)
                .gt(OrderDO::getEndAt, now)
                .ne(OrderDO::getPowerStatus, OrderPowerStatusEnum.ON.getStatus())
                .orderByAsc(OrderDO::getStartAt)
                .last("LIMIT " + limit));
    }

    /**
     * 已过结束时间、待关闸完成的 PAID / IN_USE 订单
     *
     * @param now   当前时间
     * @param limit 条数上限
     * @return 订单列表
     */
    default List<OrderDO> selectDueAutoComplete(LocalDateTime now, int limit) {
        return selectList(new LambdaQueryWrapperX<OrderDO>()
                .in(OrderDO::getStatus, Arrays.asList(
                        OrderStatusEnum.PAID.getStatus(),
                        OrderStatusEnum.IN_USE.getStatus()))
                .le(OrderDO::getEndAt, now)
                .orderByAsc(OrderDO::getEndAt)
                .last("LIMIT " + limit));
    }

}
