package cn.iocoder.yudao.module.booking.app.controller.payment.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * C 端 - 小程序支付参数，直传 wx.requestPayment
 */
@Schema(description = "C 端 - 预支付 Response VO")
@Data
public class AppPaymentPrepayRespVO {

    @Schema(description = "时间戳（秒）")
    private String timeStamp;
    @Schema(description = "随机串")
    private String nonceStr;
    @Schema(description = "prepay_id 包")
    @JsonProperty("package")
    private String packageValue;
    @Schema(description = "签名类型", example = "RSA")
    private String signType;
    @Schema(description = "支付签名")
    private String paySign;
    @Schema(description = "是否 mock 支付（本地联调，前端走 mock-confirm）")
    private Boolean mock;

}
