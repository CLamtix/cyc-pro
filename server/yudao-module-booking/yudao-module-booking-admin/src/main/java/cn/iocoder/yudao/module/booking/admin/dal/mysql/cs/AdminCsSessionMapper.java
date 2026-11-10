package cn.iocoder.yudao.module.booking.admin.dal.mysql.cs;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsSessionPageReqVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.cs.CsSessionDO;
import cn.iocoder.yudao.module.booking.dal.mysql.cs.CsSessionMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理端客服会话查询
 */
@Mapper
public interface AdminCsSessionMapper extends CsSessionMapper {

    /**
     * 管理端会话分页
     *
     * @param reqVO 查询
     * @return 分页
     */
    default PageResult<CsSessionDO> selectMerchantPage(MerchantCsSessionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CsSessionDO>()
                .eqIfPresent(CsSessionDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(CsSessionDO::getShopId, reqVO.getShopId())
                .eqIfPresent(CsSessionDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CsSessionDO::getUserId, reqVO.getUserId())
                .orderByDesc(CsSessionDO::getLastMsgAt)
                .orderByDesc(CsSessionDO::getId));
    }

}
