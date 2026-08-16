package cn.iocoder.yudao.module.booking.dal.mysql.member;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.PointLedgerDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 积分流水 Mapper
 */
@Mapper
public interface PointLedgerMapper extends BaseMapperX<PointLedgerDO> {

    /**
     * 按商户 + 业务类型 + 业务单号查询（幂等键）
     *
     * @param merchantId 商户编号
     * @param bizType    业务类型
     * @param bizId      业务单号
     * @return 流水
     */
    default PointLedgerDO selectByMerchantBiz(Long merchantId, String bizType, String bizId) {
        return selectOne(new LambdaQueryWrapperX<PointLedgerDO>()
                .eq(PointLedgerDO::getMerchantId, merchantId)
                .eq(PointLedgerDO::getBizType, bizType)
                .eq(PointLedgerDO::getBizId, bizId));
    }

    /**
     * 用户流水分页，按时间倒序（当前租户上下文内；可再按商户过滤）
     *
     * @param pageParam  分页
     * @param merchantId 商户编号，可空
     * @param userId     C 端用户编号
     * @return 分页
     */
    default PageResult<PointLedgerDO> selectPageByUserId(PageParam pageParam, Long merchantId, Long userId) {
        return selectPage(pageParam, new LambdaQueryWrapperX<PointLedgerDO>()
                .eqIfPresent(PointLedgerDO::getMerchantId, merchantId)
                .eq(PointLedgerDO::getUserId, userId)
                .orderByDesc(PointLedgerDO::getId));
    }

}
