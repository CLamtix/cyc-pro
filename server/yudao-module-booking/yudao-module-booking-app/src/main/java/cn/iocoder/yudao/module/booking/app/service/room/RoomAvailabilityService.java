package cn.iocoder.yudao.module.booking.app.service.room;

import cn.iocoder.yudao.module.booking.app.controller.room.vo.AppRoomAvailabilityRespVO;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 房间可约查询与占用冲突检测（连续时长 + rb_room_busy）
 */
public interface RoomAvailabilityService {

    /**
     * 查询某日可约时段，slots 含 OPEN/SOLD
     *
     * @param roomId 房间编号
     * @param date   日期
     * @return 可约结果
     */
    AppRoomAvailabilityRespVO getAvailability(Long roomId, LocalDate date);

    /**
     * 是否与未释放占用冲突（区间半开 [startAt, endAt)）
     *
     * @param roomId  房间编号
     * @param startAt 开始
     * @param endAt   结束
     * @return true 表示冲突
     */
    boolean hasConflict(Long roomId, LocalDateTime startAt, LocalDateTime endAt);

}
