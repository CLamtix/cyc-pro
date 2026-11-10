package cn.iocoder.yudao.framework.common.util.monitor;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.ttl.TransmittableThreadLocal;
import org.slf4j.MDC;

/**
 * 链路追踪工具类
 *
 * 考虑到每个 starter 都需要用到该工具类，所以放到 common 模块下的 util 包下
 *
 * @author 芋道源码
 */
public class TracerUtils {

    /**
     * 链路追踪编号 MDC Key
     */
    public static final String TRACE_ID_MDC_KEY = "traceId";

    /**
     * 使用 TransmittableThreadLocal，保证异步线程也能拿到 traceId
     */
    private static final TransmittableThreadLocal<String> TRACE_ID = new TransmittableThreadLocal<>();

    /**
     * 私有化构造方法
     */
    private TracerUtils() {
    }

    /**
     * 获得链路追踪编号
     *
     * @return 链路追踪编号；不存在时返回空字符串
     */
    public static String getTraceId() {
        String traceId = TRACE_ID.get();
        return traceId != null ? traceId : "";
    }

    /**
     * 创建链路追踪编号
     *
     * @return 新的链路追踪编号
     */
    public static String createTraceId() {
        return IdUtil.fastSimpleUUID();
    }

    /**
     * 设置链路追踪编号，并写入 MDC，方便日志打印
     *
     * @param traceId 链路追踪编号
     */
    public static void setTraceId(String traceId) {
        if (StrUtil.isBlank(traceId)) {
            clear();
            return;
        }
        TRACE_ID.set(traceId);
        MDC.put(TRACE_ID_MDC_KEY, traceId);
    }

    /**
     * 清理链路追踪编号
     */
    public static void clear() {
        TRACE_ID.remove();
        MDC.remove(TRACE_ID_MDC_KEY);
    }

}
