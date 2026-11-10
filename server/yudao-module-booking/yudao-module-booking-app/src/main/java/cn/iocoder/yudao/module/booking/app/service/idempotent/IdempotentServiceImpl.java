package cn.iocoder.yudao.module.booking.app.service.idempotent;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.IdempotentDO;
import cn.iocoder.yudao.module.booking.dal.mysql.order.IdempotentMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 接口幂等实现
 */
@Service
@Slf4j
public class IdempotentServiceImpl implements IdempotentService {

    @Resource
    private IdempotentMapper idempotentMapper;

    @Override
    @TenantIgnore
    public <T> T getIfPresent(String idemKey, Class<T> type) {
        if (StrUtil.isBlank(idemKey)) {
            return null;
        }
        IdempotentDO row = idempotentMapper.selectByIdemKey(idemKey);
        if (row == null || row.getExpireAt() == null || row.getExpireAt().isBefore(LocalDateTime.now())) {
            return null;
        }
        if (StrUtil.isBlank(row.getResponseJson())) {
            return null;
        }
        return JsonUtils.parseObject(row.getResponseJson(), type);
    }

    @Override
    @TenantIgnore
    public void save(String idemKey, Object response, int expireHours) {
        if (StrUtil.isBlank(idemKey) || response == null) {
            return;
        }
        String json = JsonUtils.toJsonString(response);
        IdempotentDO row = new IdempotentDO();
        row.setIdemKey(idemKey);
        row.setResponseJson(json);
        row.setResponseHash(DigestUtil.md5Hex(json));
        row.setExpireAt(LocalDateTime.now().plusHours(expireHours));
        row.setCreateTime(LocalDateTime.now());
        try {
            idempotentMapper.insert(row);
        } catch (DuplicateKeyException ex) {
            log.info("[save][幂等键已存在 idemKey={}]", idemKey);
        }
    }

}
