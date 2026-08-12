package cn.iocoder.yudao.module.booking.dal.mysql.iot;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.RoomDeviceDO;
import cn.iocoder.yudao.module.booking.enums.IotBindTypeEnum;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 房间设备绑定 Mapper
 */
@Mapper
public interface RoomDeviceMapper extends BaseMapperX<RoomDeviceDO> {

    /**
     * 查询房间的电闸绑定
     *
     * @param roomId 房间编号
     * @return 绑定，可能为空
     */
    default RoomDeviceDO selectPowerByRoomId(Long roomId) {
        return selectOne(new LambdaQueryWrapperX<RoomDeviceDO>()
                .eq(RoomDeviceDO::getRoomId, roomId)
                .eq(RoomDeviceDO::getBindType, IotBindTypeEnum.POWER.getType())
                .last("LIMIT 1"));
    }

    /**
     * 查询房间全部绑定
     *
     * @param roomId 房间编号
     * @return 绑定列表
     */
    default List<RoomDeviceDO> selectListByRoomId(Long roomId) {
        return selectList(RoomDeviceDO::getRoomId, roomId);
    }

    /**
     * 查询设备绑定
     *
     * @param roomId   房间
     * @param deviceId 设备
     * @return 绑定
     */
    default RoomDeviceDO selectByRoomAndDevice(Long roomId, Long deviceId) {
        return selectOne(new LambdaQueryWrapperX<RoomDeviceDO>()
                .eq(RoomDeviceDO::getRoomId, roomId)
                .eq(RoomDeviceDO::getDeviceId, deviceId));
    }

}
