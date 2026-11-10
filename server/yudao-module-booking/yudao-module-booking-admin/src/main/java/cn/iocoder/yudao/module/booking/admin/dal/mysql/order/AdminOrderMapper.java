package cn.iocoder.yudao.module.booking.admin.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.booking.dal.mysql.order.OrderMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理端订单查询
 */
@Mapper
public interface AdminOrderMapper extends OrderMapper {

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

}
