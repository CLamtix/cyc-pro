package cn.iocoder.yudao.module.booking.service.cs;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantCsSessionPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantCsSessionRespVO;
import cn.iocoder.yudao.module.booking.controller.app.cs.vo.AppCsSessionRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.cs.CsSessionDO;

/**
 * 客服会话：创建/获取、关闭、管理端分页
 */
public interface CsSessionService {

    /**
     * C 端创建或返回进行中的会话
     *
     * @param tenantCode 企业 code
     * @return 会话
     */
    AppCsSessionRespVO createOrGet(String tenantCode);

    /**
     * 管理端关闭会话
     *
     * @param sessionId 会话编号
     */
    void close(Long sessionId);

    /**
     * 管理端会话分页
     *
     * @param reqVO 查询
     * @return 分页
     */
    PageResult<MerchantCsSessionRespVO> getMerchantPage(MerchantCsSessionPageReqVO reqVO);

    /**
     * 加载会话，不存在则抛 27001
     *
     * @param sessionId 会话编号
     * @return 会话
     */
    CsSessionDO getRequired(Long sessionId);

}
