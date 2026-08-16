package cn.iocoder.yudao.module.booking.dal.dataobject.merchant;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商家经营资料 DO（与 system_tenant 1:1，仅普通租户）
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
     * 小程序入口 code，开业后生成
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
     * 开业状态：DRAFT / OPEN / CLOSED
     */
    private String bookingStatus;
    /**
     * 开业时间
     */
    private LocalDateTime openedAt;
    /**
     * 地址
     */
    private String address;
    /**
     * 纬度
     */
    private BigDecimal latitude;
    /**
     * 经度
     */
    private BigDecimal longitude;
    /**
     * 微信支付商户号
     */
    private String wxMchId;
    /**
     * 主页配置 JSON
     */
    private String configJson;

}
