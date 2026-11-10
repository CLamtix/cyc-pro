package cn.iocoder.yudao.module.booking.service.member;

import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberLevelDO;

/**
 * 企业会员：静默开档、等级折扣（按商户隔离，同商户多店共享）
 */
public interface BookingMemberService {

    /**
     * 确保商户下存在会员档案（微信登录静默开通），并初始化积分账户
     *
     * @param entryCode shopCode 或兼容旧 tenantCode
     * @param userId    C 端用户编号
     * @return 会员档案
     */
    MemberDO ensureMember(String entryCode, Long userId);

    /**
     * 可用会员：ENABLE 且未过期；否则 null（算价按非会员）
     *
     * @param merchantId 商户编号
     * @param userId     C 端用户编号
     * @return 会员，不可用则 null
     */
    MemberDO getUsable(Long merchantId, Long userId);

    /**
     * 查询等级；无则 null
     *
     * @param merchantId 商户编号
     * @param levelCode  等级编码
     * @return 等级
     */
    MemberLevelDO getLevel(Long merchantId, String levelCode);

    /**
     * 会员折扣基点，10000=无折扣；非会员返回 10000
     *
     * @param member 可用会员，可空
     * @return 基点
     */
    int resolveDiscountBp(MemberDO member);

}
