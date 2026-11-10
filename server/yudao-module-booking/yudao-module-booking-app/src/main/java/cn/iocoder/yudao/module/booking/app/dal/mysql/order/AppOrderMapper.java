package cn.iocoder.yudao.module.booking.app.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.booking.dal.mysql.order.OrderMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 小程序订单查询。单表条件写在本模块，不改 base 的 {@link OrderMapper}。
 */
@Mapper
public interface AppOrderMapper extends OrderMapper {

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

}
