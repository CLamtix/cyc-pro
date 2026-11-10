package cn.iocoder.yudao.framework.mybatis.core.p6spy;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 当前线程正在执行的 MyBatis MappedStatement id，供 P6Spy 日志打印 Mapper。
 * <p>使用栈以支持嵌套 Mapper 调用。
 */
public final class P6spySqlContext {

    private static final ThreadLocal<Deque<String>> MAPPER = ThreadLocal.withInitial(ArrayDeque::new);

    private P6spySqlContext() {
    }

    public static void setMapper(String mapperId) {
        MAPPER.get().push(mapperId);
    }

    public static String getMapper() {
        Deque<String> stack = MAPPER.get();
        return stack.isEmpty() ? null : stack.peek();
    }

    public static void clear() {
        Deque<String> stack = MAPPER.get();
        if (!stack.isEmpty()) {
            stack.pop();
        }
        if (stack.isEmpty()) {
            MAPPER.remove();
        }
    }

}
