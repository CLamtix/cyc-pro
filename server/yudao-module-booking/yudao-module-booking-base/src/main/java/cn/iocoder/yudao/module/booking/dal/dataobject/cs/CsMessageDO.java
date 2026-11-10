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

/**
 * 客服消息 DO
 */
@TableName("rb_cs_message")
@KeySequence("rb_cs_message_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CsMessageDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 会话编号 */
    private Long sessionId;
    /** USER/STAFF/SYSTEM */
    private String senderType;
    /** 发送人编号 */
    private Long senderId;
    /** TEXT/IMAGE */
    private String msgType;
    /** 文本或图片 URL */
    private String content;

}
