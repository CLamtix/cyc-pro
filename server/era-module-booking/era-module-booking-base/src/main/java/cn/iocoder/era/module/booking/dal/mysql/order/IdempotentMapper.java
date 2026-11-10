package cn.iocoder.era.module.booking.dal.mysql.order;

import cn.iocoder.era.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.era.module.booking.dal.dataobject.order.IdempotentDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 接口幂等 Mapper
 */
@Mapper
public interface IdempotentMapper extends BaseMapperX<IdempotentDO> {

    /**
     * 按幂等键查询
     *
     * @param idemKey 幂等键
     * @return 记录
     */
    default IdempotentDO selectByIdemKey(String idemKey) {
        return selectOne(IdempotentDO::getIdemKey, idemKey);
    }

}
