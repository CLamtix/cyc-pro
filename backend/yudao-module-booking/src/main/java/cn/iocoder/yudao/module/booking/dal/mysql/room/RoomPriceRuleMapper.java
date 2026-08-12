package cn.iocoder.yudao.module.booking.dal.mysql.room;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomPriceRuleDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 房间价格规则 Mapper
 */
@Mapper
public interface RoomPriceRuleMapper extends BaseMapperX<RoomPriceRuleDO> {

    /**
     * 查询启用中的价格规则
     *
     * @param roomIds 房间编号集合
     * @return 规则列表
     */
    default List<RoomPriceRuleDO> selectEnableListByRoomIds(Collection<Long> roomIds) {
        if (roomIds == null || roomIds.isEmpty()) {
            return Collections.emptyList();
        }
        return selectList(new LambdaQueryWrapperX<RoomPriceRuleDO>()
                .in(RoomPriceRuleDO::getRoomId, roomIds)
                .eq(RoomPriceRuleDO::getStatus, "ENABLE"));
    }

    /**
     * 查询房间全部价格规则（含停用，按优先级倒序）
     *
     * @param roomId 房间编号
     * @return 规则列表
     */
    default List<RoomPriceRuleDO> selectListByRoomId(Long roomId) {
        return selectList(new LambdaQueryWrapperX<RoomPriceRuleDO>()
                .eq(RoomPriceRuleDO::getRoomId, roomId)
                .orderByDesc(RoomPriceRuleDO::getPriority)
                .orderByAsc(RoomPriceRuleDO::getId));
    }

    /**
     * 按房间逻辑删除全部价格规则
     *
     * @param roomId 房间编号
     */
    default void deleteByRoomId(Long roomId) {
        delete(new LambdaQueryWrapperX<RoomPriceRuleDO>().eq(RoomPriceRuleDO::getRoomId, roomId));
    }

}
