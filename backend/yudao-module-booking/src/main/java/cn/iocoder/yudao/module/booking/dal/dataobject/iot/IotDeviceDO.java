package cn.iocoder.yudao.module.booking.dal.dataobject.iot;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 物联网设备 DO
 */
@TableName("rb_iot_device")
@KeySequence("rb_iot_device_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IotDeviceDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 商户编号 */
    private Long merchantId;
    /** 店铺编号 */
    private Long shopId;
    /** 设备序列号 */
    private String deviceSn;
    /** 设备名称 */
    private String deviceName;
    /** MQTT/HTTP */
    private String gatewayType;
    /** ONLINE/OFFLINE */
    private String onlineStatus;
    /** 最后心跳时间 */
    private LocalDateTime lastHeartbeatAt;
    /** 设备元数据 JSON */
    private String metaJson;
    /** ENABLE/DISABLE */
    private String status;

}
