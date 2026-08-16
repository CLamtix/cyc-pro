package cn.iocoder.yudao.module.booking.service.member;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantMemberPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantMemberRespVO;
import cn.iocoder.yudao.module.booking.controller.app.member.vo.AppMemberRespVO;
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
     * 当前商户会员（无档则静默开通）
     *
     * @param entryCode shopCode 或兼容旧 tenantCode
     * @return 会员信息
     */
    AppMemberRespVO getMe(String entryCode);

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

    /**
     * 管理端本企业会员分页
     *
     * @param reqVO 筛选
     * @return 分页
     */
    PageResult<MerchantMemberRespVO> getMerchantPage(MerchantMemberPageReqVO reqVO);

}
