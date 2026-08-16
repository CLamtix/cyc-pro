package cn.iocoder.yudao.module.booking.dal.mysql.cs;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantCsSessionPageReqVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.cs.CsSessionDO;
import cn.iocoder.yudao.module.booking.enums.CsSessionStatusEnum;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客服会话 Mapper
 */
@Mapper
public interface CsSessionMapper extends BaseMapperX<CsSessionDO> {

    /**
     * 当前用户在指定店铺进行中的会话
     *
     * @param shopId 店铺编号
     * @param userId C 端用户编号
     * @return 会话，可能为空
     */
    default CsSessionDO selectOpenByShopIdAndUserId(Long shopId, Long userId) {
        return selectOne(new LambdaQueryWrapperX<CsSessionDO>()
                .eq(CsSessionDO::getShopId, shopId)
                .eq(CsSessionDO::getUserId, userId)
                .eq(CsSessionDO::getStatus, CsSessionStatusEnum.OPEN.getStatus())
                .orderByDesc(CsSessionDO::getId)
                .last("LIMIT 1"));
    }

    /**
     * 当前用户进行中的会话（兼容旧数据无 shop_id）
     *
     * @param userId C 端用户编号
     * @return 会话，可能为空
     */
    default CsSessionDO selectOpenByUserId(Long userId) {
        return selectOne(new LambdaQueryWrapperX<CsSessionDO>()
                .eq(CsSessionDO::getUserId, userId)
                .eq(CsSessionDO::getStatus, CsSessionStatusEnum.OPEN.getStatus())
                .orderByDesc(CsSessionDO::getId)
                .last("LIMIT 1"));
    }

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
