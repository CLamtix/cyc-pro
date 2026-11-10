package cn.iocoder.yudao.module.booking.dal.dataobject.cs;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * 客服会话 DO
 */
@TableName("rb_cs_session")
@KeySequence("rb_cs_session_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CsSessionDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 商户编号 */
    private Long merchantId;
    /** 店铺编号 */
    private Long shopId;
    /** C 端用户编号 */
    private Long userId;
    /** 接待员工编号（system_users.id） */
    private Long staffId;
    /** OPEN/CLOSED */
    private String status;
    /** 最后消息时间 */
    private LocalDateTime lastMsgAt;

}
