package cn.iocoder.yudao.module.booking.service.point;

import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.PointAccountDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.PointLedgerDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.booking.dal.mysql.member.PointAccountMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.order.OrderMapper;
import cn.iocoder.yudao.module.booking.enums.PointBizTypeEnum;
import cn.iocoder.yudao.module.booking.framework.config.BookingPointProperties;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.POINT_DEDUCT_EXCEED_LIMIT;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.POINT_NOT_ENOUGH;

/**
 * 积分账户服务：预扣/确认/回滚/赠送/调账（按商户）
 */
@Service
@Validated
public class PointServiceImpl implements PointService {

    @Resource
    private PointAccountMapper pointAccountMapper;
    @Resource
    private PointLedgerService pointLedgerService;
    @Resource
    private OrderMapper orderMapper;
    @Resource
    private BookingPointProperties bookingPointProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PointAccountDO ensureAccount(Long merchantId, Long tenantId, Long userId) {
        PointAccountDO exists = pointAccountMapper.selectByMerchantIdAndUserId(merchantId, userId);
        if (exists != null) {
            return exists;
        }
        PointAccountDO account = new PointAccountDO();
        account.setTenantId(tenantId);
        account.setMerchantId(merchantId);
        account.setUserId(userId);
        account.setBalance(0);
        account.setFrozen(0);
        account.setUpdatedAt(LocalDateTime.now());
        try {
            pointAccountMapper.insert(account);
            return account;
        } catch (DuplicateKeyException ex) {
            return pointAccountMapper.selectByMerchantIdAndUserId(merchantId, userId);
        }
    }

    @Override
    public DeductPreview previewDeduct(Long merchantId, Long userId, int payableFen, Integer requestedPoints) {
        DeductPreview preview = new DeductPreview();
        preview.setPoints(0);
        preview.setDeductFen(0);
        if (merchantId == null || userId == null || requestedPoints == null || requestedPoints <= 0 || payableFen <= 0) {
            return preview;
        }
        int fenPerPoint = Math.max(1, bookingPointProperties.getFenPerPoint());
        int maxDeductBp = bookingPointProperties.getMaxDeductBp() <= 0
                ? 10000 : bookingPointProperties.getMaxDeductBp();
        PointAccountDO account = pointAccountMapper.selectByMerchantIdAndUserIdForUpdate(merchantId, userId);
        int balance = account == null || account.getBalance() == null ? 0 : account.getBalance();
        int maxByAmount = payableFen / fenPerPoint;
        int maxByRatio = (int) ((long) payableFen * maxDeductBp / 10000 / fenPerPoint);
        int maxAllowed = Math.min(balance, Math.min(maxByAmount, maxByRatio));
        if (requestedPoints > maxAllowed) {
            if (requestedPoints > balance) {
                throw exception(POINT_NOT_ENOUGH);
            }
            throw exception(POINT_DEDUCT_EXCEED_LIMIT);
        }
        preview.setPoints(requestedPoints);
        preview.setDeductFen(requestedPoints * fenPerPoint);
        return preview;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freezeOnCreate(Long merchantId, Long userId, Long orderId, int points) {
        if (merchantId == null || userId == null || orderId == null || points <= 0) {
            return;
        }
        String bizId = String.valueOf(orderId);
        // 1. 已预扣则幂等返回
        if (pointLedgerService.getByBiz(merchantId, PointBizTypeEnum.DEDUCT.getType(), bizId) != null) {
            return;
        }
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        // 2. 记账扣可用
        pointLedgerService.record(merchantId, tenantId, userId, -points,
                PointBizTypeEnum.DEDUCT.getType(), bizId, "下单抵扣");
        // 3. 增加冻结
        addFrozen(merchantId, userId, points);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmDeduct(Long orderId) {
        if (orderId == null) {
            return;
        }
        OrderDO order = orderMapper.selectById(orderId);
        if (order == null || order.getMerchantId() == null) {
            return;
        }
        PointLedgerDO ledger = pointLedgerService.getByBiz(
                order.getMerchantId(), PointBizTypeEnum.DEDUCT.getType(), String.valueOf(orderId));
        if (ledger == null) {
            return;
        }
        int points = Math.abs(ledger.getChangeAmount() == null ? 0 : ledger.getChangeAmount());
        if (points <= 0) {
            return;
        }
        addFrozen(order.getMerchantId(), ledger.getUserId(), -points);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollbackDeduct(Long orderId) {
        if (orderId == null) {
            return;
        }
        OrderDO order = orderMapper.selectById(orderId);
        if (order == null || order.getMerchantId() == null) {
            return;
        }
        Long merchantId = order.getMerchantId();
        String bizId = String.valueOf(orderId);
        PointLedgerDO deduct = pointLedgerService.getByBiz(merchantId, PointBizTypeEnum.DEDUCT.getType(), bizId);
        if (deduct == null) {
            return;
        }
        if (pointLedgerService.getByBiz(merchantId, PointBizTypeEnum.DEDUCT_ROLLBACK.getType(), bizId) != null) {
            return;
        }
        int points = Math.abs(deduct.getChangeAmount() == null ? 0 : deduct.getChangeAmount());
        if (points <= 0) {
            return;
        }
        // 1. 回滚可用余额
        pointLedgerService.record(merchantId, order.getTenantId(), deduct.getUserId(), points,
                PointBizTypeEnum.DEDUCT_ROLLBACK.getType(), bizId, "关单回滚预扣");
        // 2. 释放冻结
        addFrozen(merchantId, deduct.getUserId(), -points);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rewardByOrder(Long orderId) {
        if (orderId == null) {
            return;
        }
        OrderDO order = orderMapper.selectById(orderId);
        if (order == null || order.getUserId() == null || order.getMerchantId() == null) {
            return;
        }
        String bizId = String.valueOf(orderId);
        if (pointLedgerService.getByBiz(order.getMerchantId(), PointBizTypeEnum.ORDER_REWARD.getType(), bizId) != null) {
            return;
        }
        int payFen = order.getPayAmountFen() == null ? 0 : order.getPayAmountFen();
        int fenPer = Math.max(1, bookingPointProperties.getRewardFenPerPoint());
        int points = payFen / fenPer;
        if (points <= 0) {
            return;
        }
        pointLedgerService.record(order.getMerchantId(), order.getTenantId(), order.getUserId(), points,
                PointBizTypeEnum.ORDER_REWARD.getType(), bizId, "消费赠送");
    }

    /**
     * 调整冻结积分，结果不小于 0
     *
     * @param merchantId 商户编号
     * @param userId     C 端用户编号
     * @param delta      增量（负为减少）
     */
    private void addFrozen(Long merchantId, Long userId, int delta) {
        if (merchantId == null || userId == null || delta == 0) {
            return;
        }
        PointAccountDO account = pointAccountMapper.selectByMerchantIdAndUserIdForUpdate(merchantId, userId);
        if (account == null) {
            return;
        }
        int frozen = account.getFrozen() == null ? 0 : account.getFrozen();
        int next = Math.max(frozen + delta, 0);
        PointAccountDO update = new PointAccountDO();
        update.setId(account.getId());
        update.setFrozen(next);
        update.setUpdatedAt(LocalDateTime.now());
        pointAccountMapper.updateById(update);
    }

}
