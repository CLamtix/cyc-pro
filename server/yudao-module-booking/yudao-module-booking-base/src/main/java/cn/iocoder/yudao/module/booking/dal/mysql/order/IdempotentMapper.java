package cn.iocoder.yudao.module.booking.dal.mysql.order;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.IdempotentDO;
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
