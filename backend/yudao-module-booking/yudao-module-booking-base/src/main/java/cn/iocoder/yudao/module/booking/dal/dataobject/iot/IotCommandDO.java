package cn.iocoder.yudao.module.booking.dal.dataobject.iot;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 物联网指令 DO
 */
@TableName("rb_iot_command")
@KeySequence("rb_iot_command_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IotCommandDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 设备编号 */
    private Long deviceId;
    /** 房间编号 */
    private Long roomId;
    /** 订单编号 */
    private Long orderId;
    /** POWER_ON/POWER_OFF/QUERY */
    private String command;
    /** 请求唯一标识 */
    private String requestId;
    /** PENDING/SENT/ACK_OK/ACK_FAIL/TIMEOUT */
    private String status;
    /** 请求载荷 */
    private String requestPayload;
    /** 响应载荷 */
    private String responsePayload;
    /** 重试次数 */
    private Integer retryCount;
    /** 完成时间 */
    private LocalDateTime finishedAt;

}
