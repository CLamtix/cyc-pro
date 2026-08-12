package cn.iocoder.yudao.module.booking.dal.mysql.room;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomBusyDO;
import cn.iocoder.yudao.module.booking.enums.RoomBusyStatusEnum;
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

}
