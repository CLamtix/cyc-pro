package cn.iocoder.yudao.module.booking.dal.dataobject.order;

import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 接口幂等 DO（无租户列，全表忽略隔离）
 */
@TableName("rb_idempotent")
@KeySequence("rb_idempotent_seq")
@Data
@TenantIgnore
public class IdempotentDO {

    @TableId
    private Long id;
    /** 幂等键 */
    private String idemKey;
    /** 响应摘要 */
    private String responseHash;
    /** 首次成功响应 JSON */
    private String responseJson;
    /** 过期时间 */
    private LocalDateTime expireAt;
    /** 创建时间 */
    private LocalDateTime createTime;

}
