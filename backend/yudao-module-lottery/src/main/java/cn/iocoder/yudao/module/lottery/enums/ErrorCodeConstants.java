package cn.iocoder.yudao.module.lottery.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * Lottery 错误码枚举类
 *
 * lottery 系统，使用 1-030-000-000 段
 */
public interface ErrorCodeConstants {

    ErrorCode DLT_DRAW_NOT_EXISTS = new ErrorCode(1_030_001_000, "大乐透开奖记录不存在");

}
