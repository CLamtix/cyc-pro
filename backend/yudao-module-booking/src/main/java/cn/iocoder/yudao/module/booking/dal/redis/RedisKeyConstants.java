package cn.iocoder.yudao.module.booking.dal.redis;

/**
 * Booking Redis Key
 */
public interface RedisKeyConstants {

    /**
     * 房间库存锁（单体防并发 HTTP）
     * <p>
     * KEY 格式：booking:room:lock:{roomId}
     * VALUE：占位字符串
     * 过期时间：见 {@code RoomLockService}
     */
    String ROOM_LOCK = "booking:room:lock:%s";

}
