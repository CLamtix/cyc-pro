package cn.iocoder.yudao.module.booking.service.room;

import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ROOM_NOT_EXISTS;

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
