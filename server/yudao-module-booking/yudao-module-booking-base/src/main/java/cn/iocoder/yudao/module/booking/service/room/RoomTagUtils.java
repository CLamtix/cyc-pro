package cn.iocoder.yudao.module.booking.service.room;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 房间标签字段：逗号分隔或 JSON 数组
 */
public final class RoomTagUtils {

    private RoomTagUtils() {
    }

    /**
     * 解析标签字符串
     *
     * @param tags 逗号分隔或 JSON 数组
     * @return 标签列表
     */
    public static List<String> parseTags(String tags) {
        if (StrUtil.isBlank(tags)) {
            return Collections.emptyList();
        }
        String trimmed = tags.trim();
        if (trimmed.startsWith("[")) {
            List<String> list = JsonUtils.parseArray(trimmed, String.class);
            return list != null ? list : Collections.emptyList();
        }
        return Arrays.stream(trimmed.split(","))
                .map(String::trim)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toList());
    }

    /**
     * 序列化标签为 JSON 数组字符串
     *
     * @param tags 标签
     * @return JSON 或 null
     */
    public static String formatTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return null;
        }
        List<String> cleaned = tags.stream()
                .filter(StrUtil::isNotBlank)
                .map(String::trim)
                .collect(Collectors.toList());
        if (cleaned.isEmpty()) {
            return null;
        }
        return JsonUtils.toJsonString(cleaned);
    }

}
