package cn.iocoder.yudao.module.booking.service.cs;

import cn.iocoder.yudao.module.booking.dal.dataobject.cs.CsSessionDO;

/**
 * 客服会话基础能力：关闭与加载。创建和分页在各自模块。
 */
public interface CsSessionService {

    /**
     * 管理端关闭会话
     *
     * @param sessionId 会话编号
     */
    void close(Long sessionId);

    /**
     * 加载会话，不存在则抛 27001
     *
     * @param sessionId 会话编号
     * @return 会话
     */
    CsSessionDO getRequired(Long sessionId);

}
