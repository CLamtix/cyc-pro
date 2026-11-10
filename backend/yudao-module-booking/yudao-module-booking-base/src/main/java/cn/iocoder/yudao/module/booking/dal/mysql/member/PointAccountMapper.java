package cn.iocoder.yudao.module.booking.dal.mysql.member;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.PointAccountDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 积分账户 Mapper
 */
@Mapper
public interface PointAccountMapper extends BaseMapperX<PointAccountDO> {

    /**
     * 按商户 + 用户查询账户
     *
     * @param merchantId 商户编号
     * @param userId     C 端用户编号
     * @return 账户
     */
    default PointAccountDO selectByMerchantIdAndUserId(Long merchantId, Long userId) {
        return selectOne(PointAccountDO::getMerchantId, merchantId, PointAccountDO::getUserId, userId);
    }

    /**
     * 按商户 + 用户加行锁（须在租户上下文中）
     *
     * @param merchantId 商户编号
     * @param userId     C 端用户编号
     * @return 账户
     */
    default PointAccountDO selectByMerchantIdAndUserIdForUpdate(Long merchantId, Long userId) {
        return selectOneForUpdate(PointAccountDO::getMerchantId, merchantId, PointAccountDO::getUserId, userId);
    }

}
