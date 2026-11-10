package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 房间上下架状态
 */
@Getter
@AllArgsConstructor
public enum RoomStatusEnum {

    DRAFT("DRAFT", "草稿"),
    ON_SHELF("ON_SHELF", "上架"),
    OFF_SHELF("OFF_SHELF", "下架");

    private final String status;
    private final String name;

}
