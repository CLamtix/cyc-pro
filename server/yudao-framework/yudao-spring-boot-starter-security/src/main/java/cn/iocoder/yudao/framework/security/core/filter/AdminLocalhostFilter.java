package cn.iocoder.yudao.framework.security.core.filter;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.web.config.WebProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 管理端只允许本机访问。
 *
 * <p>管理端通过端口转发进来，连接对端是 127.0.0.1。这里只看 {@link HttpServletRequest#getRemoteAddr()}，
 * 不看 X-Forwarded-For / X-Real-IP，避免请求头伪造成本机地址。
 * 非本机访问 {@code /admin-api/**} 时不报错，直接返回成功且 data 为空。
 *
 * <p>文件下载和短信厂商回调不是管理端页面发起的，保持原样放行。
 */
@RequiredArgsConstructor
public class AdminLocalhostFilter extends OncePerRequestFilter {

    private static final String LOOPBACK_IPV4 = "127.0.0.1";
    private static final String LOOPBACK_IPV6 = "::1";
    private static final String LOOPBACK_IPV6_FULL = "0:0:0:0:0:0:0:1";

    /**
     * 相对管理端前缀的放行路径。这些地址会被小程序、浏览器或短信厂商从公网访问。
     */
    private static final String[] PUBLIC_PATTERNS = {
            "/infra/file/*/get/**",
            "/system/sms/callback/**"
    };

    private final WebProperties webProperties;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = apiUri(request);
        if (!isAdminApi(uri)) {
            return true;
        }
        String prefix = webProperties.getAdminApi().getPrefix();
        for (String pattern : PUBLIC_PATTERNS) {
            if (pathMatcher.match(prefix + pattern, uri)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (isLoopback(request.getRemoteAddr())) {
            chain.doFilter(request, response);
            return;
        }
        ServletUtils.writeJSON(response, CommonResult.success(null));
    }

    private boolean isAdminApi(String uri) {
        String prefix = webProperties.getAdminApi().getPrefix();
        return StrUtil.equals(uri, prefix) || StrUtil.startWith(uri, prefix + "/");
    }

    private static String apiUri(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (StrUtil.isNotEmpty(contextPath) && uri.startsWith(contextPath)) {
            return uri.substring(contextPath.length());
        }
        return uri;
    }

    /**
     * 端口转发在 IPv4 下是 127.0.0.1；本机 IPv6 回环是 ::1，一并视为本机。
     */
    static boolean isLoopback(String ip) {
        return LOOPBACK_IPV4.equals(ip) || LOOPBACK_IPV6.equals(ip) || LOOPBACK_IPV6_FULL.equals(ip);
    }

}
