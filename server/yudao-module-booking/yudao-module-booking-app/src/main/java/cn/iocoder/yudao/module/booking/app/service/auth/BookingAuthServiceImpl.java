package cn.iocoder.yudao.module.booking.app.service.auth;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.biz.system.oauth2.OAuth2TokenCommonApi;
import cn.iocoder.yudao.framework.common.biz.system.oauth2.dto.OAuth2AccessTokenCreateReqDTO;
import cn.iocoder.yudao.framework.common.biz.system.oauth2.dto.OAuth2AccessTokenRespDTO;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.booking.app.controller.auth.vo.AppAuthLoginRespVO;
import cn.iocoder.yudao.module.booking.app.controller.auth.vo.AppAuthWxLoginReqVO;
import cn.iocoder.yudao.module.booking.service.member.BookingMemberService;
import cn.iocoder.yudao.module.system.api.social.SocialUserApi;
import cn.iocoder.yudao.module.system.api.social.dto.SocialUserBindReqDTO;
import cn.iocoder.yudao.module.system.api.social.dto.SocialUserRespDTO;
import cn.iocoder.yudao.module.system.enums.oauth2.OAuth2ClientConstants;
import cn.iocoder.yudao.module.system.enums.social.SocialTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.WX_LOGIN_FAILED;

/**
 * C 端认证服务实现：复用 SocialUserApi + OAuth2Token
 */
@Service
@Validated
@Slf4j
public class BookingAuthServiceImpl implements BookingAuthService {

    private static final String DEFAULT_STATE = "default";
    private static final long DEFAULT_EXPIRES_IN = 604800L;

    @Resource
    private SocialUserApi socialUserApi;
    @Resource
    private OAuth2TokenCommonApi oauth2TokenApi;
    @Resource
    private BookingMemberService bookingMemberService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppAuthLoginRespVO wxLogin(AppAuthWxLoginReqVO reqVO) {
        // 1. 微信 code 换社交用户
        String state = StrUtil.blankToDefault(reqVO.getState(), DEFAULT_STATE);
        SocialUserRespDTO socialUser;
        try {
            socialUser = socialUserApi.getSocialUserByCode(
                    UserTypeEnum.MEMBER.getValue(),
                    SocialTypeEnum.WECHAT_MINI_PROGRAM.getType(),
                    reqVO.getCode(),
                    state);
        } catch (Exception ex) {
            log.warn("[wxLogin][微信登录失败] code={}", reqVO.getCode(), ex);
            throw exception(WX_LOGIN_FAILED);
        }
        if (socialUser == null) {
            throw exception(WX_LOGIN_FAILED);
        }
        // 2. 未绑定则分配 MEMBER 用户编号并绑定
        Long userId = socialUser.getUserId();
        if (userId == null) {
            userId = IdUtil.getSnowflakeNextId();
            socialUserApi.bindSocialUser(new SocialUserBindReqDTO(
                    userId,
                    UserTypeEnum.MEMBER.getValue(),
                    SocialTypeEnum.WECHAT_MINI_PROGRAM.getType(),
                    reqVO.getCode(),
                    state));
        }
        // 3. 可选：按入口码静默开会员与积分账户
        String entryCode = StrUtil.blankToDefault(reqVO.getShopCode(), reqVO.getTenantCode());
        if (StrUtil.isNotBlank(entryCode)) {
            bookingMemberService.ensureMember(entryCode, userId);
        }
        // 4. 签发 Token
        OAuth2AccessTokenCreateReqDTO tokenReq = new OAuth2AccessTokenCreateReqDTO();
        tokenReq.setUserId(userId);
        tokenReq.setUserType(UserTypeEnum.MEMBER.getValue());
        tokenReq.setClientId(OAuth2ClientConstants.CLIENT_ID);
        OAuth2AccessTokenRespDTO token = oauth2TokenApi.createAccessToken(tokenReq);
        return buildLoginResp(token, socialUser, userId);
    }

    @Override
    public AppAuthLoginRespVO refresh(String refreshToken) {
        // 1. 刷新令牌
        OAuth2AccessTokenRespDTO token = oauth2TokenApi.refreshAccessToken(
                refreshToken, OAuth2ClientConstants.CLIENT_ID);
        AppAuthLoginRespVO respVO = new AppAuthLoginRespVO();
        respVO.setToken(token.getAccessToken());
        respVO.setRefreshToken(token.getRefreshToken());
        respVO.setExpiresIn(calcExpiresIn(token.getExpiresTime()));
        // 2. 附带当前社交资料
        SocialUserRespDTO socialUser = socialUserApi.getSocialUserByUserId(
                UserTypeEnum.MEMBER.getValue(), token.getUserId(),
                SocialTypeEnum.WECHAT_MINI_PROGRAM.getType());
        respVO.setUser(buildUserInfo(token.getUserId(), socialUser));
        return respVO;
    }

    @Override
    public AppAuthLoginRespVO.UserInfo getMe() {
        // 1. 当前登录用户
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return null;
        }
        // 2. 社交资料
        SocialUserRespDTO socialUser = socialUserApi.getSocialUserByUserId(
                UserTypeEnum.MEMBER.getValue(), userId,
                SocialTypeEnum.WECHAT_MINI_PROGRAM.getType());
        return buildUserInfo(userId, socialUser);
    }

    /**
     * 组装登录响应
     *
     * @param token      令牌
     * @param socialUser 社交用户
     * @param userId     用户编号
     * @return 登录响应
     */
    private AppAuthLoginRespVO buildLoginResp(OAuth2AccessTokenRespDTO token,
                                              SocialUserRespDTO socialUser,
                                              Long userId) {
        AppAuthLoginRespVO respVO = new AppAuthLoginRespVO();
        respVO.setToken(token.getAccessToken());
        respVO.setRefreshToken(token.getRefreshToken());
        respVO.setExpiresIn(calcExpiresIn(token.getExpiresTime()));
        respVO.setUser(buildUserInfo(userId, socialUser));
        return respVO;
    }

    /**
     * 组装用户信息
     *
     * @param userId     用户编号
     * @param socialUser 社交用户
     * @return 用户信息
     */
    private AppAuthLoginRespVO.UserInfo buildUserInfo(Long userId, SocialUserRespDTO socialUser) {
        AppAuthLoginRespVO.UserInfo user = new AppAuthLoginRespVO.UserInfo();
        user.setId(userId);
        if (socialUser != null) {
            user.setNickname(socialUser.getNickname());
            user.setAvatar(socialUser.getAvatar());
        }
        return user;
    }

    /**
     * 计算剩余过期秒数
     *
     * @param expiresTime 过期时间
     * @return 秒数
     */
    private Long calcExpiresIn(LocalDateTime expiresTime) {
        if (expiresTime == null) {
            return DEFAULT_EXPIRES_IN;
        }
        long seconds = Duration.between(LocalDateTime.now(), expiresTime).getSeconds();
        return Math.max(seconds, 0L);
    }

}
