package cn.iocoder.yudao.module.booking.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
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
     * C 端「我的订单」分页
     *
     * @param pageParam 分页
     * @param userId    用户编号
     * @param tenantId  租户，可空
     * @param status    状态，可空
     * @return 分页
     */
    default PageResult<OrderDO> selectPageByUser(PageParam pageParam, Long userId, Long tenantId, String status) {
        return selectPage(pageParam, new LambdaQueryWrapperX<OrderDO>()
                .eq(OrderDO::getUserId, userId)
                .eqIfPresent(OrderDO::getTenantId, tenantId)
                .eqIfPresent(OrderDO::getStatus, status)
                .orderByDesc(OrderDO::getId));
    }

    /**
     * 管理端订单分页
     *
     * @param pageParam  分页
     * @param merchantId 商户，可空
     * @param shopId     店铺，可空
     * @param status     状态，可空
     * @param roomId     房间，可空
     * @param orderNo    单号，可空
     * @return 分页
     */
    default PageResult<OrderDO> selectMerchantPage(PageParam pageParam, Long merchantId, Long shopId,
                                                   String status, Long roomId, String orderNo) {
        return selectPage(pageParam, new LambdaQueryWrapperX<OrderDO>()
                .eqIfPresent(OrderDO::getMerchantId, merchantId)
                .eqIfPresent(OrderDO::getShopId, shopId)
                .eqIfPresent(OrderDO::getStatus, status)
                .eqIfPresent(OrderDO::getRoomId, roomId)
                .likeIfPresent(OrderDO::getOrderNo, orderNo)
                .orderByDesc(OrderDO::getId));
    }

    /**
     * 运营端跨租户订单分页（调用方须忽略租户隔离）
     *
     * @param pageParam 分页
     * @param tenantId  租户，可空
     * @param status    状态，可空
     * @param orderNo   单号，可空
     * @return 分页
     */
    default PageResult<OrderDO> selectOpsPage(PageParam pageParam, Long tenantId, String status, String orderNo) {
        return selectPage(pageParam, new LambdaQueryWrapperX<OrderDO>()
                .eqIfPresent(OrderDO::getTenantId, tenantId)
                .eqIfPresent(OrderDO::getStatus, status)
                .likeIfPresent(OrderDO::getOrderNo, orderNo)
                .orderByDesc(OrderDO::getId));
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
