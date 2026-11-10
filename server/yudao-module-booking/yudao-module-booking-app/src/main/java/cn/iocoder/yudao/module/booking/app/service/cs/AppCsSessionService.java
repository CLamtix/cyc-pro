package cn.iocoder.yudao.module.booking.app.service.cs;

import cn.iocoder.yudao.module.booking.app.controller.cs.vo.AppCsSessionRespVO;

/**
 * 小程序客服会话：创建或获取进行中的会话
 */
public interface AppCsSessionService {

    /**
     * C 端创建或返回进行中的会话
     *
     * @param tenantCode 企业 code
     * @return 会话
     */
    AppCsSessionRespVO createOrGet(String tenantCode);

}
