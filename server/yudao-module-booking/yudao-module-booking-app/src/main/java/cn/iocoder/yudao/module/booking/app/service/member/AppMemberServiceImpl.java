package cn.iocoder.yudao.module.booking.app.service.member;

import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.booking.app.controller.member.vo.AppMemberRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberLevelDO;
import cn.iocoder.yudao.module.booking.service.member.BookingMemberService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

/**
 * 小程序会员：当前商户会员档案
 */
@Service
@Validated
public class AppMemberServiceImpl implements AppMemberService {

    private static final int NO_DISCOUNT_BP = 10000;

    @Resource
    private BookingMemberService bookingMemberService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppMemberRespVO getMe(String entryCode) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        MemberDO member = bookingMemberService.ensureMember(entryCode, userId);
        MemberLevelDO level = bookingMemberService.getLevel(member.getMerchantId(), member.getLevelCode());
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

}
