package cn.iocoder.yudao.module.booking.util;

import cn.hutool.core.util.StrUtil;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * 预约业务时间：API 层统一东八区 ISO-8601 字符串
 */
public final class BookingDateTimes {

    public static final ZoneOffset CST = ZoneOffset.ofHours(8);
    public static final ZoneId SHANGHAI = ZoneId.of("Asia/Shanghai");
    private static final DateTimeFormatter ISO_OFFSET = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX");

    private BookingDateTimes() {
    }

    /**
     * 格式化为东八区 ISO-8601
     *
     * @param time 本地时间（按上海时区理解）
     * @return 字符串，空则 null
     */
    public static String format(LocalDateTime time) {
        if (time == null) {
            return null;
        }
        return time.atOffset(CST).format(ISO_OFFSET);
    }

    /**
     * 解析 ISO-8601（含偏移）为上海本地时间
     *
     * @param text 时间字符串
     * @return 本地时间，空或非法则 null
     */
    public static LocalDateTime parse(String text) {
        if (StrUtil.isBlank(text)) {
            return null;
        }
        try {
            OffsetDateTime odt = OffsetDateTime.parse(text.trim());
            return odt.atZoneSameInstant(SHANGHAI).toLocalDateTime();
        } catch (DateTimeParseException ex) {
            try {
                return LocalDateTime.parse(text.trim());
            } catch (DateTimeParseException ignored) {
                return null;
            }
        }
    }

}
