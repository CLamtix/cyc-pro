package cn.iocoder.yudao.module.booking.app.service.cs;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.app.controller.cs.vo.AppCsMessageCreateReqVO;
import cn.iocoder.yudao.module.booking.app.controller.cs.vo.AppCsMessagePageReqVO;
import cn.iocoder.yudao.module.booking.app.controller.cs.vo.AppCsMessageRespVO;

/**
 * 小程序客服消息：用户发送与分页拉取
 */
public interface AppCsMessageService {

    /**
     * C 端发消息
     *
     * @param tenantCode 企业 code
     * @param reqVO      消息
     * @return 消息
     */
    AppCsMessageRespVO createUserMessage(String tenantCode, AppCsMessageCreateReqVO reqVO);

    /**
     * C 端拉消息
     *
     * @param tenantCode 企业 code
     * @param reqVO      分页
     * @return 分页
     */
    PageResult<AppCsMessageRespVO> getAppPage(String tenantCode, AppCsMessagePageReqVO reqVO);

}
