package cn.iocoder.yudao.module.lottery.enums.dlt;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 大乐透号码分区：红区 / 蓝区。
 */
@Getter
@AllArgsConstructor
public enum DltNumberZoneEnum {

    RED("red", "红区"),
    BLUE("blue", "蓝区");

    private final String type;
    private final String name;

}
