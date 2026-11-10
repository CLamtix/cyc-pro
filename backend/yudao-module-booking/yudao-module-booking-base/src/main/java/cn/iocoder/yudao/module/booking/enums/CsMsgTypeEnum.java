package cn.iocoder.yudao.module.booking.enums;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 客服消息类型
 */
@Getter
@AllArgsConstructor
public enum CsMsgTypeEnum {

    TEXT("TEXT", "文本"),
    IMAGE("IMAGE", "图片");

    private final String type;
    private final String name;

    /**
     * 非法值回落为 TEXT
     *
     * @param raw 入参
     * @return 合法类型
     */
    public static String normalize(String raw) {
        if (StrUtil.equalsIgnoreCase(raw, IMAGE.type)) {
            return IMAGE.type;
        }
        return TEXT.type;
    }

}
