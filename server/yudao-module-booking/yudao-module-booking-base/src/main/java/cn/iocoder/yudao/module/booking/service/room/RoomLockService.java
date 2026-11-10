package cn.iocoder.yudao.module.booking.service.room;

import java.util.function.Supplier;

/**
 * 房间库存 Redis 锁：单体场景防并发 HTTP
 */
public interface RoomLockService {

    /**
     * 在房间锁内执行，获取失败抛出 21004
     *
     * @param roomId 房间编号
     * @param action 业务
     * @param <T>    返回类型
     * @return 业务结果
     */
    <T> T execute(Long roomId, Supplier<T> action);

    /**
     * 在房间锁内执行无返回值逻辑
     *
     * @param roomId 房间编号
     * @param action 业务
     */
    void execute(Long roomId, Runnable action);

}
