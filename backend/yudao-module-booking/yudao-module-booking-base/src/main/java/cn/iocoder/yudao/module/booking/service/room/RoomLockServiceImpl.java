package cn.iocoder.yudao.module.booking.service.room;

import cn.iocoder.yudao.module.booking.dal.redis.RedisKeyConstants;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.function.Supplier;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.INVENTORY_LOCK_FAILED;

/**
 * 房间库存 Redis 锁实现。Key：booking:room:lock:{roomId}
 */
@Service
@Slf4j
public class RoomLockServiceImpl implements RoomLockService {

    /** 锁租约：覆盖一次短 HTTP 请求即可 */
    private static final Duration LOCK_TTL = Duration.ofSeconds(10);

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public <T> T execute(Long roomId, Supplier<T> action) {
        String key = String.format(RedisKeyConstants.ROOM_LOCK, roomId);
        Boolean locked = stringRedisTemplate.opsForValue().setIfAbsent(key, "1", LOCK_TTL);
        if (!Boolean.TRUE.equals(locked)) {
            throw exception(INVENTORY_LOCK_FAILED);
        }
        try {
            return action.get();
        } finally {
            stringRedisTemplate.delete(key);
        }
    }

    @Override
    public void execute(Long roomId, Runnable action) {
        execute(roomId, () -> {
            action.run();
            return null;
        });
    }

}
