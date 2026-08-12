package cn.iocoder.yudao.module.booking.service.member;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.controller.app.member.vo.AppMemberRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberLevelDO;
import cn.iocoder.yudao.module.booking.dal.mysql.member.MemberLevelMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.member.MemberMapper;
import cn.iocoder.yudao.module.booking.enums.MemberStatusEnum;
import cn.iocoder.yudao.module.booking.service.point.PointService;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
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
    public MemberDO ensureMember(String tenantCode, Long userId) {
        TenantDO tenant = requireTenant(tenantCode);
        MemberDO[] holder = new MemberDO[1];
        TenantUtils.execute(tenant.getId(), () -> holder[0] = doEnsure(tenant.getId(), userId));
        return holder[0];
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppMemberRespVO getMe(String tenantCode) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        MemberDO member = ensureMember(tenantCode, userId);
        MemberLevelDO level = getLevel(member.getTenantId(), member.getLevelCode());
        AppMemberRespVO respVO = new AppMemberRespVO();
        respVO.setId(member.getId());
        respVO.setUserId(member.getUserId());
        respVO.setLevelCode(member.getLevelCode());
        respVO.setLevelName(level != null ? level.getLevelName() : null);
        respVO.setDiscountBp(level != null && level.getDiscountBp() != null ? level.getDiscountBp() : NO_DISCOUNT_BP);
        respVO.setStatus(member.getStatus());
        respVO.setJoinedAt(member.getJoinedAt());
        respVO.setExpireAt(member.getExpireAt());
        return respVO;
    }

    @Override
    public MemberDO getUsable(Long tenantId, Long userId) {
        if (tenantId == null || userId == null) {
            return null;
        }
        MemberDO member = memberMapper.selectByTenantIdAndUserId(tenantId, userId);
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
    public MemberLevelDO getLevel(Long tenantId, String levelCode) {
        if (tenantId == null || StrUtil.isBlank(levelCode)) {
            return null;
        }
        return memberLevelMapper.selectByTenantIdAndLevelCode(tenantId, levelCode);
    }

    @Override
    public int resolveDiscountBp(MemberDO member) {
        if (member == null) {
            return NO_DISCOUNT_BP;
        }
        MemberLevelDO level = getLevel(member.getTenantId(), member.getLevelCode());
        if (level == null || level.getDiscountBp() == null) {
            return NO_DISCOUNT_BP;
        }
        return level.getDiscountBp();
    }

    /**
     * 租户内创建或返回会员，并保证积分账户存在
     *
     * @param tenantId 租户编号
     * @param userId   用户编号
     * @return 会员
     */
    private MemberDO doEnsure(Long tenantId, Long userId) {
        // 1. 已有档案则补账户后返回
        MemberDO exists = memberMapper.selectByTenantIdAndUserId(tenantId, userId);
        if (exists != null) {
            pointService.ensureAccount(tenantId, userId);
            return exists;
        }
        // 2. 确保默认等级
        ensureDefaultLevel(tenantId);
        // 3. 插入会员
        MemberDO member = new MemberDO();
        member.setTenantId(tenantId);
        member.setUserId(userId);
        member.setLevelCode(DEFAULT_LEVEL_CODE);
        member.setStatus(MemberStatusEnum.ENABLE.getStatus());
        member.setJoinedAt(LocalDateTime.now());
        try {
            memberMapper.insert(member);
        } catch (DuplicateKeyException ex) {
            member = memberMapper.selectByTenantIdAndUserId(tenantId, userId);
        }
        // 4. 初始化积分账户
        pointService.ensureAccount(tenantId, userId);
        return member;
    }

    /**
     * 租户无 DEFAULT 等级时创建普通会员档
     *
     * @param tenantId 租户编号
     */
    private void ensureDefaultLevel(Long tenantId) {
        MemberLevelDO level = memberLevelMapper.selectByTenantIdAndLevelCode(tenantId, DEFAULT_LEVEL_CODE);
        if (level != null) {
            return;
        }
        MemberLevelDO row = new MemberLevelDO();
        row.setTenantId(tenantId);
        row.setLevelCode(DEFAULT_LEVEL_CODE);
        row.setLevelName(DEFAULT_LEVEL_NAME);
        row.setDiscountBp(NO_DISCOUNT_BP);
        row.setMinPoint(0);
        try {
            memberLevelMapper.insert(row);
        } catch (DuplicateKeyException ignored) {
            log.debug("[ensureDefaultLevel][租户已有默认等级 tenantId={}]", tenantId);
        }
    }

    /**
     * 按 code 取租户，不存在则抛错
     *
     * @param tenantCode 企业 code
     * @return 租户
     */
    private TenantDO requireTenant(String tenantCode) {
        if (StrUtil.isBlank(tenantCode)) {
            throw exception(TENANT_NOT_EXISTS);
        }
        TenantDO tenant = bookingTenantService.getByTenantCode(tenantCode);
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        return tenant;
    }

}
