package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支付渠道
 */
@Getter
@AllArgsConstructor
public enum PaymentChannelEnum {

    WECHAT("WECHAT", "微信支付");

    private final String channel;
    private final String name;

}
