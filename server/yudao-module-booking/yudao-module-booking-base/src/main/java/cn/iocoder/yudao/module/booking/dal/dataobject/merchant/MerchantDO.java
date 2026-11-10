package cn.iocoder.yudao.module.booking.dal.dataobject.merchant;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商家 DO（租户 1:N）。
 * <p>P1：保留 tenant_code / booking_status / 地址等兼容字段，供旧开业与 C 端入口使用；P3 起经营字段下沉 shop。
 */
@TableName("rb_merchant")
@KeySequence("rb_merchant_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantDO extends TenantBaseDO {

    @TableId
    private Long id;
    /**
     * 商户入口 code（选店页）
     */
    private String merchantCode;
    /**
     * 兼容旧小程序入口 code（P7 前与 shop_code 同源回填）
     */
    private String tenantCode;
    /**
     * 展示简称
     */
    private String shortName;
    /**
     * Logo 地址
     */
    private String logoUrl;
    /**
     * 业态：STUDY/CHESS/BILLIARD/MEETING 等
     */
    private String category;
    /**
     * 商户状态：DRAFT / OPEN / CLOSED / CANCELLED
     */
    private String status;
    /**
     * 兼容旧开业状态：DRAFT / OPEN / CLOSED（P3 后停写）
     */
    private String bookingStatus;
    /**
     * 开业时间（兼容）
     */
    private LocalDateTime openedAt;
    /**
     * 地址（兼容，P3 下沉 shop）
     */
    private String address;
    /**
     * 纬度（兼容）
     */
    private BigDecimal latitude;
    /**
     * 经度（兼容）
     */
    private BigDecimal longitude;
    /**
     * 微信支付商户号
     */
    private String wxMchId;
    /**
     * 主页配置 JSON（兼容，P3 下沉 shop）
     */
    private String configJson;

}
