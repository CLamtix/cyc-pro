package cn.iocoder.yudao.module.booking.dal.mysql.room;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomImageDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 房间图片 Mapper
 */
@Mapper
public interface RoomImageMapper extends BaseMapperX<RoomImageDO> {

    /**
     * 按房间查询图片（按排序）
     *
     * @param roomId 房间编号
     * @return 图片列表
     */
    default List<RoomImageDO> selectListByRoomId(Long roomId) {
        return selectList(new LambdaQueryWrapperX<RoomImageDO>()
                .eq(RoomImageDO::getRoomId, roomId)
                .orderByAsc(RoomImageDO::getSortNo)
                .orderByAsc(RoomImageDO::getId));
    }

    /**
     * 按房间批量查询图片
     *
     * @param roomIds 房间编号集合
     * @return 图片列表
     */
    default List<RoomImageDO> selectListByRoomIds(Collection<Long> roomIds) {
        if (roomIds == null || roomIds.isEmpty()) {
            return Collections.emptyList();
        }
        return selectList(new LambdaQueryWrapperX<RoomImageDO>()
                .in(RoomImageDO::getRoomId, roomIds)
                .orderByAsc(RoomImageDO::getSortNo)
                .orderByAsc(RoomImageDO::getId));
    }

    /**
     * 按房间逻辑删除全部图片
     *
     * @param roomId 房间编号
     */
    default void deleteByRoomId(Long roomId) {
        delete(new LambdaQueryWrapperX<RoomImageDO>().eq(RoomImageDO::getRoomId, roomId));
    }

}
