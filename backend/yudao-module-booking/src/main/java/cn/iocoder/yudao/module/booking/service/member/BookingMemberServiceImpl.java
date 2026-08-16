package cn.iocoder.yudao.module.booking.service.member;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantMemberPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantMemberRespVO;
import cn.iocoder.yudao.module.booking.controller.app.member.vo.AppMemberRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberLevelDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.PointAccountDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.booking.dal.mysql.member.MemberLevelMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.member.MemberMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.member.PointAccountMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.order.OrderMapper;
import cn.iocoder.yudao.module.booking.enums.MemberStatusEnum;
import cn.iocoder.yudao.module.booking.service.point.PointService;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import cn.iocoder.yudao.module.system.api.social.SocialUserApi;
import cn.iocoder.yudao.module.system.api.social.dto.SocialUserRespDTO;
import cn.iocoder.yudao.module.system.enums.social.SocialTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;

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
    private PointAccountMapper pointAccountMapper;
    @Resource
    private OrderMapper orderMapper;
    @Resource
    private BookingTenantService bookingTenantService;
    @Resource
    private PointService pointService;
    @Resource
    private SocialUserApi socialUserApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberDO ensureMember(String tenantCode, Long userId) {
        MerchantDO merchant = requireTenant(tenantCode);
        MemberDO[] holder = new MemberDO[1];
        TenantUtils.execute(merchant.getTenantId(), () -> holder[0] = doEnsure(merchant.getTenantId(), userId));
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

    @Override
    public PageResult<MerchantMemberRespVO> getMerchantPage(MerchantMemberPageReqVO reqVO) {
        // 1. 手机号走本企业订单联系方式反查 userId
        Collection<Long> mobileUserIds = null;
        if (StrUtil.isNotBlank(reqVO.getMobile())) {
            List<OrderDO> orders = orderMapper.selectList(new LambdaQueryWrapperX<OrderDO>()
                    .like(OrderDO::getContactMobile, reqVO.getMobile().trim()));
            mobileUserIds = convertSet(orders, OrderDO::getUserId);
            mobileUserIds.removeIf(Objects::isNull);
            if (CollUtil.isEmpty(mobileUserIds)) {
                return PageResult.empty();
            }
        }
        // 2. 分页会员
        PageResult<MemberDO> page = memberMapper.selectMerchantPage(reqVO, mobileUserIds);
        if (CollUtil.isEmpty(page.getList())) {
            return PageResult.empty(page.getTotal());
        }
        // 3. 补等级、积分、昵称、脱敏手机
        Set<Long> userIds = convertSet(page.getList(), MemberDO::getUserId);
        Map<String, MemberLevelDO> levelMap = convertMap(memberLevelMapper.selectList(), MemberLevelDO::getLevelCode);
        Map<Long, PointAccountDO> accountMap = convertMap(
                pointAccountMapper.selectList(PointAccountDO::getUserId, userIds), PointAccountDO::getUserId);
        Map<Long, String> mobileMap = latestMobileByUser(userIds);
        List<MerchantMemberRespVO> list = new ArrayList<>(page.getList().size());
        for (MemberDO member : page.getList()) {
            list.add(toMerchantResp(member, levelMap, accountMap, mobileMap));
        }
        return new PageResult<>(list, page.getTotal());
    }

    /**
     * 组装管理端会员行
     *
     * @param member     档案
     * @param levelMap   等级
     * @param accountMap 积分账户
     * @param mobileMap  最近订单手机
     * @return VO
     */
    private MerchantMemberRespVO toMerchantResp(MemberDO member,
                                                Map<String, MemberLevelDO> levelMap,
                                                Map<Long, PointAccountDO> accountMap,
                                                Map<Long, String> mobileMap) {
        MerchantMemberRespVO respVO = new MerchantMemberRespVO();
        respVO.setId(member.getId());
        respVO.setUserId(member.getUserId());
        respVO.setLevelCode(member.getLevelCode());
        MemberLevelDO level = levelMap.get(member.getLevelCode());
        respVO.setLevelName(level != null ? level.getLevelName() : null);
        respVO.setStatus(member.getStatus());
        respVO.setJoinedAt(member.getJoinedAt());
        respVO.setExpireAt(member.getExpireAt());
        PointAccountDO account = accountMap.get(member.getUserId());
        respVO.setPointBalance(account != null && account.getBalance() != null ? account.getBalance() : 0);
        respVO.setPointFrozen(account != null && account.getFrozen() != null ? account.getFrozen() : 0);
        respVO.setMobileMasked(maskMobile(mobileMap.get(member.getUserId())));
        respVO.setNickname(loadNickname(member.getUserId()));
        return respVO;
    }

    /**
     * 取用户最近一笔订单的联系手机
     *
     * @param userIds 用户编号
     * @return userId → 手机
     */
    private Map<Long, String> latestMobileByUser(Set<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        List<OrderDO> orders = orderMapper.selectList(new LambdaQueryWrapperX<OrderDO>()
                .in(OrderDO::getUserId, userIds)
                .isNotNull(OrderDO::getContactMobile)
                .orderByDesc(OrderDO::getId));
        Map<Long, String> map = new java.util.LinkedHashMap<>();
        for (OrderDO order : orders) {
            if (order.getUserId() == null || StrUtil.isBlank(order.getContactMobile())) {
                continue;
            }
            map.putIfAbsent(order.getUserId(), order.getContactMobile());
        }
        return map;
    }

    /**
     * 微信昵称，查不到则空
     *
     * @param userId C 端用户
     * @return 昵称
     */
    private String loadNickname(Long userId) {
        if (userId == null) {
            return null;
        }
        try {
            SocialUserRespDTO socialUser = socialUserApi.getSocialUserByUserId(
                    UserTypeEnum.MEMBER.getValue(), userId, SocialTypeEnum.WECHAT_MINI_PROGRAM.getType());
            return socialUser != null ? socialUser.getNickname() : null;
        } catch (Exception ex) {
            log.debug("[loadNickname][无社交资料 userId={}]", userId);
            return null;
        }
    }

    /**
     * 手机号脱敏
     *
     * @param mobile 明文
     * @return 脱敏
     */
    private String maskMobile(String mobile) {
        if (StrUtil.isBlank(mobile)) {
            return null;
        }
        return DesensitizedUtil.mobilePhone(mobile);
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
