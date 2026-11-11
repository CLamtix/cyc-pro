package com.cyc.era.module.booking.service.room;

import com.cyc.era.module.booking.dal.dataobject.room.RoomDO;
import com.cyc.era.module.booking.dal.mysql.room.RoomMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static com.cyc.era.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.cyc.era.module.booking.enums.ErrorCodeConstants.ROOM_NOT_EXISTS;

/**
 * 房间基础能力
 */
@Service
@Validated
public class RoomServiceImpl implements RoomService {

    @Resource
    private RoomMapper roomMapper;

    @Override
    public RoomDO validateRoomExists(Long id) {
        RoomDO room = roomMapper.selectById(id);
        if (room == null) {
            throw exception(ROOM_NOT_EXISTS);
        }
        return room;
    }

}
