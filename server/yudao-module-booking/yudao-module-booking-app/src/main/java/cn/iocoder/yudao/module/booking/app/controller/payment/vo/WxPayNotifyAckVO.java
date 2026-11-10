package cn.iocoder.yudao.module.booking.app.controller.payment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 微信支付回调应答（非业务 CommonResult）
 */
@Schema(description = "微信支付回调应答")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WxPayNotifyAckVO {

    @Schema(description = "SUCCESS / FAIL")
    private String code;
    @Schema(description = "说明")
    private String message;

    /**
     * 成功应答
     *
     * @return 应答
     */
    public static WxPayNotifyAckVO success() {
        return new WxPayNotifyAckVO("SUCCESS", "成功");
    }

    /**
     * 失败应答
     *
     * @param message 说明
     * @return 应答
     */
    public static WxPayNotifyAckVO fail(String message) {
        return new WxPayNotifyAckVO("FAIL", message);
    }

}
