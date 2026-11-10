package cn.iocoder.yudao.module.booking.app.service.auth;

import cn.iocoder.yudao.module.booking.app.controller.auth.vo.AppAuthLoginRespVO;
import cn.iocoder.yudao.module.booking.app.controller.auth.vo.AppAuthWxLoginReqVO;

/**
 * C 端认证服务：微信登录、刷新令牌、当前用户
 */
public interface BookingAuthService {

    /**
     * 微信小程序登录
     *
     * @param reqVO 登录请求
     * @return token 与用户信息
     */
    AppAuthLoginRespVO wxLogin(AppAuthWxLoginReqVO reqVO);

    /**
     * 刷新访问令牌
     *
     * @param refreshToken 刷新令牌
     * @return 新 token
     */
    AppAuthLoginRespVO refresh(String refreshToken);

    /**
     * 当前登录用户信息
     *
     * @return 用户信息
     */
    AppAuthLoginRespVO.UserInfo getMe();

}
