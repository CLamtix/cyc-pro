package cn.iocoder.yudao.module.booking.admin.service.member;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantMemberPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantMemberRespVO;
import cn.iocoder.yudao.module.booking.admin.dal.mysql.member.AdminMemberMapper;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberLevelDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.PointAccountDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.booking.dal.mysql.member.MemberLevelMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.member.PointAccountMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.order.OrderMapper;
import cn.iocoder.yudao.module.booking.framework.scope.StaffScopeService;
import cn.iocoder.yudao.module.system.api.social.SocialUserApi;
import cn.iocoder.yudao.module.system.api.social.dto.SocialUserRespDTO;
import cn.iocoder.yudao.module.system.enums.social.SocialTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;

/**
 * 管理端会员：本企业会员分页
 */
@Service
@Validated
@Slf4j
public class AdminMemberServiceImpl implements AdminMemberService {

    @Resource
    private AdminMemberMapper adminMemberMapper;
    @Resource
    private MemberLevelMapper memberLevelMapper;
    @Resource
    private PointAccountMapper pointAccountMapper;
    @Resource
    private OrderMapper orderMapper;
    @Resource
    private SocialUserApi socialUserApi;
    @Resource
    private StaffScopeService staffScopeService;

    @Override
    public PageResult<MerchantMemberRespVO> getMerchantPage(MerchantMemberPageReqVO reqVO) {
        // 0. StaffScope：会员按商户共享，店长也看本商户会员
        Long[] filter = staffScopeService.applyFilter(reqVO.getMerchantId(), null);
        reqVO.setMerchantId(filter[0]);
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
        PageResult<MemberDO> page = adminMemberMapper.selectMerchantPage(reqVO, mobileUserIds);
        if (CollUtil.isEmpty(page.getList())) {
            return PageResult.empty(page.getTotal());
        }
        // 3. 补等级、积分、昵称、脱敏手机
        Set<Long> userIds = convertSet(page.getList(), MemberDO::getUserId);
        Map<String, MemberLevelDO> levelMap = convertMap(memberLevelMapper.selectList(), MemberLevelDO::getLevelCode);
        List<PointAccountDO> accounts = pointAccountMapper.selectList(new LambdaQueryWrapperX<PointAccountDO>()
                .eqIfPresent(PointAccountDO::getMerchantId, reqVO.getMerchantId())
                .in(PointAccountDO::getUserId, userIds));
        Map<Long, PointAccountDO> accountMap = convertMap(accounts, PointAccountDO::getUserId);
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

}
