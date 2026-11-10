package cn.iocoder.yudao.module.booking.service.room;

import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;

/**
 * 房间基础能力：校验存在。管理端和小程序的查询写在各自模块。
 */
public interface RoomService {

    /**
     * 校验房间存在（当前租户）
     *
     * @param id 房间编号
     * @return 房间
     */
    RoomDO validateRoomExists(Long id);

}
