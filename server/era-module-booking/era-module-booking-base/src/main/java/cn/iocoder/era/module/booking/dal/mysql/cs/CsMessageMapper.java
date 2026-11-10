package cn.iocoder.era.module.booking.dal.mysql.cs;

import cn.iocoder.era.framework.common.pojo.PageParam;
import cn.iocoder.era.framework.common.pojo.PageResult;
import cn.iocoder.era.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.era.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.era.module.booking.dal.dataobject.cs.CsMessageDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客服消息 Mapper
 */
@Mapper
public interface CsMessageMapper extends BaseMapperX<CsMessageDO> {

    /**
     * 按会话拉消息（新消息在前，便于轮询）
     *
     * @param pageParam 分页
     * @param sessionId 会话编号
     * @return 分页
     */
    default PageResult<CsMessageDO> selectPageBySessionId(PageParam pageParam, Long sessionId) {
        return selectPage(pageParam, new LambdaQueryWrapperX<CsMessageDO>()
                .eq(CsMessageDO::getSessionId, sessionId)
                .orderByDesc(CsMessageDO::getId));
    }

}
