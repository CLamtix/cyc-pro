package cn.iocoder.yudao.module.booking.app.service.member;

import cn.iocoder.yudao.module.booking.app.controller.member.vo.AppMemberRespVO;

/**
 * 小程序会员：当前商户会员档案
 */
public interface AppMemberService {

    /**
     * 当前商户会员（无档则静默开通）
     *
     * @param entryCode shopCode 或兼容旧 tenantCode
     * @return 会员信息
     */
    AppMemberRespVO getMe(String entryCode);

}
