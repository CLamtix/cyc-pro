package cn.iocoder.yudao.module.system.util;

import cn.hutool.core.util.RandomUtil;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
import cn.iocoder.yudao.module.system.dal.mysql.tenant.TenantMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.TENANT_CODE_GENERATE_FAILED;

/**
 * 租户对内编码生成（非 C 端扫码入口）：8 位 [a-z0-9]
 */
@Component
public class TenantCodeGenerator {

    public static final int CODE_LENGTH = 8;
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final int MAX_RETRY = 20;

    @Resource
    private TenantMapper tenantMapper;

    public String nextTenantCode() {
        for (int i = 0; i < MAX_RETRY; i++) {
            String code = RandomUtil.randomString(ALPHABET, CODE_LENGTH);
            TenantDO exists = tenantMapper.selectByTenantCode(code);
            if (exists == null) {
                return code;
            }
        }
        throw exception(TENANT_CODE_GENERATE_FAILED);
    }

}
