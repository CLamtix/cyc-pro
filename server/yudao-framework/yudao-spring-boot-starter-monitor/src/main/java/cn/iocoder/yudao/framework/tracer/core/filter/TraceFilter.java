package cn.iocoder.yudao.framework.tracer.core.filter;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.monitor.TracerUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Trace 过滤器：生成 / 传递 traceId，并写入响应 header
 *
 * @author 芋道源码
 */
public class TraceFilter extends OncePerRequestFilter {

    /**
     * Header 名 - 链路追踪编号
     */
    public static final String HEADER_NAME_TRACE_ID = "trace-id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // 优先复用上游传递的 traceId，否则生成新的
        String traceId = request.getHeader(HEADER_NAME_TRACE_ID);
        if (StrUtil.isBlank(traceId)) {
            traceId = TracerUtils.createTraceId();
        }
        TracerUtils.setTraceId(traceId);
        // 设置响应 traceId
        response.setHeader(HEADER_NAME_TRACE_ID, traceId);
        try {
            // 继续过滤
            chain.doFilter(request, response);
        } finally {
            TracerUtils.clear();
        }
    }

}
