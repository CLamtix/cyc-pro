package cn.iocoder.yudao.module.booking.service.point;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.PointAccountDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.PointLedgerDO;
import cn.iocoder.yudao.module.booking.dal.mysql.member.PointAccountMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.member.PointLedgerMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.POINT_NOT_ENOUGH;

/**
 * 积分流水服务：行锁账户后记账，禁止绕过本类改余额
 */
@Service
@Validated
@Slf4j
public class PointLedgerServiceImpl implements PointLedgerService {

    @Resource
    private PointAccountMapper pointAccountMapper;
    @Resource
    private PointLedgerMapper pointLedgerMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PointLedgerDO record(Long merchantId, Long tenantId, Long userId, int changeAmount,
                                String bizType, String bizId, String remark) {
        // 1. 行锁账户
        PointAccountDO account = lockOrCreateAccount(merchantId, tenantId, userId);
        // 2. 业务键幂等
        PointLedgerDO exists = pointLedgerMapper.selectByMerchantBiz(merchantId, bizType, bizId);
        if (exists != null) {
            return exists;
        }
        // 3. 扣减时校验余额
        int balance = account.getBalance() == null ? 0 : account.getBalance();
        if (changeAmount < 0 && balance + changeAmount < 0) {
            throw exception(POINT_NOT_ENOUGH);
        }
        int balanceAfter = balance + changeAmount;
        // 4. 更新可用余额
        PointAccountDO update = new PointAccountDO();
        update.setId(account.getId());
        update.setBalance(balanceAfter);
        update.setUpdatedAt(LocalDateTime.now());
        pointAccountMapper.updateById(update);
        // 5. 写流水
        PointLedgerDO ledger = new PointLedgerDO();
        ledger.setMerchantId(merchantId);
        ledger.setUserId(userId);
        ledger.setAccountId(account.getId());
        ledger.setChangeAmount(changeAmount);
        ledger.setBalanceAfter(balanceAfter);
        ledger.setBizType(bizType);
        ledger.setBizId(bizId);
        ledger.setRemark(StrUtil.blankToDefault(remark, ""));
        try {
            pointLedgerMapper.insert(ledger);
        } catch (DuplicateKeyException ex) {
            log.info("[record][幂等命中 merchantId={} bizType={} bizId={}]", merchantId, bizType, bizId);
            return pointLedgerMapper.selectByMerchantBiz(merchantId, bizType, bizId);
        }
        return ledger;
    }

    @Override
    public PointLedgerDO getByBiz(Long merchantId, String bizType, String bizId) {
        if (merchantId == null || StrUtil.isBlank(bizType) || StrUtil.isBlank(bizId)) {
            return null;
        }
        return pointLedgerMapper.selectByMerchantBiz(merchantId, bizType, bizId);
    }

    /**
     * 加行锁加载账户，不存在则创建
     *
     * @param merchantId 商户编号
     * @param tenantId   租户编号
     * @param userId     C 端用户编号
     * @return 账户
     */
    private PointAccountDO lockOrCreateAccount(Long merchantId, Long tenantId, Long userId) {
        PointAccountDO account = pointAccountMapper.selectByMerchantIdAndUserIdForUpdate(merchantId, userId);
        if (account != null) {
            return account;
        }
        PointAccountDO created = new PointAccountDO();
        created.setTenantId(tenantId);
        created.setMerchantId(merchantId);
        created.setUserId(userId);
        created.setBalance(0);
        created.setFrozen(0);
        created.setUpdatedAt(LocalDateTime.now());
        try {
            pointAccountMapper.insert(created);
        } catch (DuplicateKeyException ignored) {
            log.debug("[lockOrCreateAccount][并发创建账户 merchantId={} userId={}]", merchantId, userId);
        }
        account = pointAccountMapper.selectByMerchantIdAndUserIdForUpdate(merchantId, userId);
        if (account == null) {
            throw exception(POINT_NOT_ENOUGH);
        }
        return account;
    }

}
