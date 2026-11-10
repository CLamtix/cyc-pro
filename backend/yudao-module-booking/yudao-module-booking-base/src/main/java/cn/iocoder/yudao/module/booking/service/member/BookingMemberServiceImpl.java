package cn.iocoder.yudao.module.booking.service.member;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberLevelDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.mysql.member.MemberLevelMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.member.MemberMapper;
import cn.iocoder.yudao.module.booking.enums.MemberStatusEnum;
import cn.iocoder.yudao.module.booking.service.point.PointService;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.TENANT_NOT_EXISTS;

/**
 * 企业会员服务：静默开档、默认等级、折扣基点
 */
@Service
@Validated
@Slf4j
public class BookingMemberServiceImpl implements BookingMemberService {

    private static final String DEFAULT_LEVEL_CODE = "DEFAULT";
    private static final String DEFAULT_LEVEL_NAME = "普通会员";
    private static final int NO_DISCOUNT_BP = 10000;

    @Resource
    private MemberMapper memberMapper;
    @Resource
    private MemberLevelMapper memberLevelMapper;
    @Resource
    private BookingTenantService bookingTenantService;
    @Resource
    private PointService pointService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberDO ensureMember(String entryCode, Long userId) {
        MerchantDO merchant = requireMerchantByEntry(entryCode);
        MemberDO[] holder = new MemberDO[1];
        TenantUtils.execute(merchant.getTenantId(),
                () -> holder[0] = doEnsure(merchant.getId(), merchant.getTenantId(), userId));
        return holder[0];
    }

    @Override
    public MemberDO getUsable(Long merchantId, Long userId) {
        if (merchantId == null || userId == null) {
            return null;
        }
        MemberDO member = memberMapper.selectByMerchantIdAndUserId(merchantId, userId);
        if (member == null) {
            return null;
        }
        if (!MemberStatusEnum.ENABLE.getStatus().equals(member.getStatus())) {
            return null;
        }
        if (member.getExpireAt() != null && member.getExpireAt().isBefore(LocalDateTime.now())) {
            return null;
        }
        return member;
    }

    @Override
    public MemberLevelDO getLevel(Long merchantId, String levelCode) {
        if (merchantId == null || StrUtil.isBlank(levelCode)) {
            return null;
        }
        return memberLevelMapper.selectByMerchantIdAndLevelCode(merchantId, levelCode);
    }

    @Override
    public int resolveDiscountBp(MemberDO member) {
        if (member == null) {
            return NO_DISCOUNT_BP;
        }
        MemberLevelDO level = getLevel(member.getMerchantId(), member.getLevelCode());
        if (level == null || level.getDiscountBp() == null) {
            return NO_DISCOUNT_BP;
        }
        return level.getDiscountBp();
    }

    /**
     * 商户内创建或返回会员，并保证积分账户存在
     *
     * @param merchantId 商户编号
     * @param tenantId   租户编号
     * @param userId     用户编号
     * @return 会员
     */
    private MemberDO doEnsure(Long merchantId, Long tenantId, Long userId) {
        // 1. 已有档案则补账户后返回
        MemberDO exists = memberMapper.selectByMerchantIdAndUserId(merchantId, userId);
        if (exists != null) {
            pointService.ensureAccount(merchantId, tenantId, userId);
            return exists;
        }
        // 2. 确保默认等级
        ensureDefaultLevel(merchantId, tenantId);
        // 3. 插入会员
        MemberDO member = new MemberDO();
        member.setTenantId(tenantId);
        member.setMerchantId(merchantId);
        member.setUserId(userId);
        member.setLevelCode(DEFAULT_LEVEL_CODE);
        member.setStatus(MemberStatusEnum.ENABLE.getStatus());
        member.setJoinedAt(LocalDateTime.now());
        try {
            memberMapper.insert(member);
        } catch (DuplicateKeyException ex) {
            member = memberMapper.selectByMerchantIdAndUserId(merchantId, userId);
        }
        // 4. 初始化积分账户
        pointService.ensureAccount(merchantId, tenantId, userId);
        return member;
    }

    /**
     * 商户无 DEFAULT 等级时创建普通会员档
     *
     * @param merchantId 商户编号
     * @param tenantId   租户编号
     */
    private void ensureDefaultLevel(Long merchantId, Long tenantId) {
        MemberLevelDO level = memberLevelMapper.selectByMerchantIdAndLevelCode(merchantId, DEFAULT_LEVEL_CODE);
        if (level != null) {
            return;
        }
        MemberLevelDO row = new MemberLevelDO();
        row.setTenantId(tenantId);
        row.setMerchantId(merchantId);
        row.setLevelCode(DEFAULT_LEVEL_CODE);
        row.setLevelName(DEFAULT_LEVEL_NAME);
        row.setDiscountBp(NO_DISCOUNT_BP);
        row.setMinPoint(0);
        try {
            memberLevelMapper.insert(row);
        } catch (DuplicateKeyException ignored) {
            log.debug("[ensureDefaultLevel][商户已有默认等级 merchantId={}]", merchantId);
        }
    }

    /**
     * 按入口码取商户，不存在则抛错
     *
     * @param entryCode shopCode 或兼容旧 tenantCode
     * @return 商户
     */
    private MerchantDO requireMerchantByEntry(String entryCode) {
        if (StrUtil.isBlank(entryCode)) {
            throw exception(TENANT_NOT_EXISTS);
        }
        MerchantDO merchant = bookingTenantService.getByTenantCode(entryCode);
        if (merchant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        return merchant;
    }

}
