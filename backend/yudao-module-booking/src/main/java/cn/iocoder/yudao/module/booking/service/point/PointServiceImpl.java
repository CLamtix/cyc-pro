package cn.iocoder.yudao.module.booking.service.point;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantPointAdjustReqVO;
import cn.iocoder.yudao.module.booking.controller.app.point.vo.AppPointAccountRespVO;
import cn.iocoder.yudao.module.booking.controller.app.point.vo.AppPointLedgerPageReqVO;
import cn.iocoder.yudao.module.booking.controller.app.point.vo.AppPointLedgerRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.PointAccountDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.PointLedgerDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.booking.dal.mysql.member.PointAccountMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.member.PointLedgerMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.order.OrderMapper;
import cn.iocoder.yudao.module.booking.enums.PointBizTypeEnum;
import cn.iocoder.yudao.module.booking.framework.config.BookingPointProperties;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.POINT_ADJUST_INVALID;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.POINT_DEDUCT_EXCEED_LIMIT;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.POINT_NOT_ENOUGH;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.TENANT_NOT_EXISTS;

/**
 * 积分账户服务：预扣/确认/回滚/赠送/调账
 */
@Service
@Validated
@Slf4j
public class PointServiceImpl implements PointService {

    @Resource
    private PointAccountMapper pointAccountMapper;
    @Resource
    private PointLedgerMapper pointLedgerMapper;
    @Resource
    private PointLedgerService pointLedgerService;
    @Resource
    private OrderMapper orderMapper;
    @Resource
    private BookingTenantService bookingTenantService;
    @Resource
    private BookingPointProperties bookingPointProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PointAccountDO ensureAccount(Long tenantId, Long userId) {
        PointAccountDO exists = pointAccountMapper.selectByTenantIdAndUserId(tenantId, userId);
        if (exists != null) {
            return exists;
        }
        PointAccountDO account = new PointAccountDO();
        account.setTenantId(tenantId);
        account.setUserId(userId);
        account.setBalance(0);
        account.setFrozen(0);
        account.setUpdatedAt(LocalDateTime.now());
        try {
            pointAccountMapper.insert(account);
            return account;
        } catch (DuplicateKeyException ex) {
            return pointAccountMapper.selectByTenantIdAndUserId(tenantId, userId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppPointAccountRespVO getMe(String tenantCode) {
        MerchantDO merchant = requireTenant(tenantCode);
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        AppPointAccountRespVO[] holder = new AppPointAccountRespVO[1];
        TenantUtils.execute(merchant.getTenantId(), () -> {
            PointAccountDO account = ensureAccount(merchant.getTenantId(), userId);
            holder[0] = toAccountResp(account);
        });
        return holder[0];
    }

    @Override
    public PageResult<AppPointLedgerRespVO> getLedgerPage(AppPointLedgerPageReqVO reqVO) {
        MerchantDO merchant = requireTenant(reqVO.getTenantCode());
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        PageResult<AppPointLedgerRespVO>[] holder = new PageResult[1];
        TenantUtils.execute(merchant.getTenantId(), () -> {
            ensureAccount(merchant.getTenantId(), userId);
            PageResult<PointLedgerDO> page = pointLedgerMapper.selectPageByUserId(reqVO, userId);
            List<AppPointLedgerRespVO> list = page.getList() == null ? Collections.emptyList()
                    : page.getList().stream().map(this::toLedgerResp).collect(Collectors.toList());
            holder[0] = new PageResult<>(list, page.getTotal());
        });
        return holder[0];
    }

    @Override
    public DeductPreview previewDeduct(Long userId, int payableFen, Integer requestedPoints) {
        DeductPreview preview = new DeductPreview();
        preview.setPoints(0);
        preview.setDeductFen(0);
        if (userId == null || requestedPoints == null || requestedPoints <= 0 || payableFen <= 0) {
            return preview;
        }
        int fenPerPoint = Math.max(1, bookingPointProperties.getFenPerPoint());
        int maxDeductBp = bookingPointProperties.getMaxDeductBp() <= 0
                ? 10000 : bookingPointProperties.getMaxDeductBp();
        PointAccountDO account = pointAccountMapper.selectByUserIdForUpdate(userId);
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
    public void freezeOnCreate(Long userId, Long orderId, int points) {
        if (userId == null || orderId == null || points <= 0) {
            return;
        }
        String bizId = String.valueOf(orderId);
        // 1. 已预扣则幂等返回
        if (pointLedgerService.getByBiz(PointBizTypeEnum.DEDUCT.getType(), bizId) != null) {
            return;
        }
        // 2. 记账扣可用
        pointLedgerService.record(userId, -points, PointBizTypeEnum.DEDUCT.getType(), bizId, "下单抵扣");
        // 3. 增加冻结
        addFrozen(userId, points);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmDeduct(Long orderId) {
        if (orderId == null) {
            return;
        }
        PointLedgerDO ledger = pointLedgerService.getByBiz(PointBizTypeEnum.DEDUCT.getType(), String.valueOf(orderId));
        if (ledger == null) {
            return;
        }
        int points = Math.abs(ledger.getChangeAmount() == null ? 0 : ledger.getChangeAmount());
        if (points <= 0) {
            return;
        }
        addFrozen(ledger.getUserId(), -points);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollbackDeduct(Long orderId) {
        if (orderId == null) {
            return;
        }
        String bizId = String.valueOf(orderId);
        PointLedgerDO deduct = pointLedgerService.getByBiz(PointBizTypeEnum.DEDUCT.getType(), bizId);
        if (deduct == null) {
            return;
        }
        if (pointLedgerService.getByBiz(PointBizTypeEnum.DEDUCT_ROLLBACK.getType(), bizId) != null) {
            return;
        }
        int points = Math.abs(deduct.getChangeAmount() == null ? 0 : deduct.getChangeAmount());
        if (points <= 0) {
            return;
        }
        // 1. 回滚可用余额
        pointLedgerService.record(deduct.getUserId(), points,
                PointBizTypeEnum.DEDUCT_ROLLBACK.getType(), bizId, "关单回滚预扣");
        // 2. 释放冻结
        addFrozen(deduct.getUserId(), -points);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rewardByOrder(Long orderId) {
        if (orderId == null) {
            return;
        }
        String bizId = String.valueOf(orderId);
        if (pointLedgerService.getByBiz(PointBizTypeEnum.ORDER_REWARD.getType(), bizId) != null) {
            return;
        }
        OrderDO order = orderMapper.selectById(orderId);
        if (order == null || order.getUserId() == null) {
            return;
        }
        int payFen = order.getPayAmountFen() == null ? 0 : order.getPayAmountFen();
        int fenPer = Math.max(1, bookingPointProperties.getRewardFenPerPoint());
        int points = payFen / fenPer;
        if (points <= 0) {
            return;
        }
        pointLedgerService.record(order.getUserId(), points,
                PointBizTypeEnum.ORDER_REWARD.getType(), bizId, "消费赠送");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjust(MerchantPointAdjustReqVO reqVO) {
        if (reqVO.getChangeAmount() == null || reqVO.getChangeAmount() == 0) {
            throw exception(POINT_ADJUST_INVALID);
        }
        String bizId = IdUtil.getSnowflakeNextIdStr();
        String remark = StrUtil.blankToDefault(reqVO.getRemark(), "人工调账");
        pointLedgerService.record(reqVO.getUserId(), reqVO.getChangeAmount(),
                PointBizTypeEnum.ADJUST.getType(), bizId, remark);
    }

    /**
     * 调整冻结积分，结果不小于 0
     *
     * @param userId C 端用户编号
     * @param delta  增量（负为减少）
     */
    private void addFrozen(Long userId, int delta) {
        if (userId == null || delta == 0) {
            return;
        }
        PointAccountDO account = pointAccountMapper.selectByUserIdForUpdate(userId);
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

    /**
     * 组装账户响应
     *
     * @param account 账户
     * @return VO
     */
    private AppPointAccountRespVO toAccountResp(PointAccountDO account) {
        AppPointAccountRespVO respVO = new AppPointAccountRespVO();
        respVO.setBalance(account.getBalance() == null ? 0 : account.getBalance());
        respVO.setFrozen(account.getFrozen() == null ? 0 : account.getFrozen());
        respVO.setFenPerPoint(Math.max(1, bookingPointProperties.getFenPerPoint()));
        respVO.setMaxDeductBp(bookingPointProperties.getMaxDeductBp() <= 0
                ? 10000 : bookingPointProperties.getMaxDeductBp());
        return respVO;
    }

    /**
     * 流水转 VO
     *
     * @param ledger 流水
     * @return VO
     */
    private AppPointLedgerRespVO toLedgerResp(PointLedgerDO ledger) {
        return BeanUtils.toBean(ledger, AppPointLedgerRespVO.class);
    }

    /**
     * 按 code 取租户
     *
     * @param tenantCode 企业 code
     * @return 租户
     */
    private MerchantDO requireTenant(String tenantCode) {
        if (StrUtil.isBlank(tenantCode)) {
            throw exception(TENANT_NOT_EXISTS);
        }
        MerchantDO merchant = bookingTenantService.getByTenantCode(tenantCode);
        if (merchant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        return merchant;
    }

}
