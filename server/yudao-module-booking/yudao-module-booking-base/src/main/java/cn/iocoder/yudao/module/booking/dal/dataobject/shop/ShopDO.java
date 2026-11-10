package cn.iocoder.yudao.module.booking.dal.dataobject.shop;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 店铺 DO（商户 1:N；C 端主入口为 shop_code）
 */
@TableName("rb_shop")
@KeySequence("rb_shop_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 商户编号 */
    private Long merchantId;
    /** 店铺入口 code */
    private String shopCode;
    /** 店铺名称 */
    private String name;
    /** Logo */
    private String logoUrl;
    /** 地址 */
    private String address;
    /** 纬度 */
    private BigDecimal latitude;
    /** 经度 */
    private BigDecimal longitude;
    /** 主页配置 JSON */
    private String configJson;
    /** DRAFT / OPEN / CLOSED / CANCELLED */
    private String bookingStatus;
    /** 开业时间 */
    private LocalDateTime openedAt;

}
