package cn.iocoder.yudao.framework.mybatis.core.p6spy;

import cn.hutool.core.util.StrUtil;
import com.p6spy.engine.spy.appender.MessageFormattingStrategy;

/**
 * P6Spy 日志格式：耗时 + 线程 + Mapper + 参数已填充的完整 SQL。
 */
public class YudaoP6SpyLogger implements MessageFormattingStrategy {

    @Override
    public String formatMessage(int connectionId, String now, long elapsed, String category,
                                String prepared, String sql, String url) {
        if (StrUtil.isBlank(sql)) {
            return "";
        }
        String mapper = StrUtil.blankToDefault(P6spySqlContext.getMapper(), "unknown");
        String thread = Thread.currentThread().getName();
        return " Consume Time：" + elapsed + " ms | Thread：" + thread
                + " | Mapper：" + mapper + " | " + now
                + "\n Execute SQL：" + sql.replaceAll("[\\s]+", " ") + "\n";
    }

}
