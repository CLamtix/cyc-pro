package cn.iocoder.yudao.module.booking.app.service.idempotent;

/**
 * 写接口幂等：Idempotency-Key + rb_idempotent
 */
public interface IdempotentService {

    /**
     * 读取未过期的缓存响应
     *
     * @param idemKey 幂等键
     * @param type    响应类型
     * @param <T>     类型
     * @return 缓存响应，无则 null
     */
    <T> T getIfPresent(String idemKey, Class<T> type);

    /**
     * 写入首次成功响应
     *
     * @param idemKey      幂等键
     * @param response     响应对象
     * @param expireHours  过期小时
     */
    void save(String idemKey, Object response, int expireHours);

}
