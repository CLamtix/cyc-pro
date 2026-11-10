package cn.iocoder.yudao.module.booking.dal.mysql.room;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomBusyDO;
import cn.iocoder.yudao.module.booking.enums.RoomBusyStatusEnum;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 房间占用区间 Mapper
 */
@Mapper
public interface RoomBusyMapper extends BaseMapperX<RoomBusyDO> {

    /**
     * 查询与 [startAt, endAt) 重叠且未释放的占用
     *
     * @param roomId  房间编号
     * @param startAt 区间开始
     * @param endAt   区间结束
     * @return 占用列表
     */
    default List<RoomBusyDO> selectOverlap(Long roomId, LocalDateTime startAt, LocalDateTime endAt) {
        return selectList(new LambdaQueryWrapperX<RoomBusyDO>()
                .eq(RoomBusyDO::getRoomId, roomId)
                .in(RoomBusyDO::getStatus, Arrays.asList(
                        RoomBusyStatusEnum.HOLD.getStatus(),
                        RoomBusyStatusEnum.CONFIRMED.getStatus()))
                .lt(RoomBusyDO::getStartAt, endAt)
                .gt(RoomBusyDO::getEndAt, startAt));
    }

    /**
     * 按订单查询占用
     *
     * @param orderId 订单编号
     * @return 占用
     */
    default RoomBusyDO selectByOrderId(Long orderId) {
        return selectOne(RoomBusyDO::getOrderId, orderId);
    }

    /**
     * 将订单占用更新为指定状态（仅 HOLD/CONFIRMED 可变更）
     *
     * @param orderId 订单编号
     * @param status  目标状态
     */
    default void updateStatusByOrderId(Long orderId, String status) {
        update(null, new LambdaUpdateWrapper<RoomBusyDO>()
                .eq(RoomBusyDO::getOrderId, orderId)
                .in(RoomBusyDO::getStatus, Arrays.asList(
                        RoomBusyStatusEnum.HOLD.getStatus(),
                        RoomBusyStatusEnum.CONFIRMED.getStatus()))
                .set(RoomBusyDO::getStatus, status));
    }

}
