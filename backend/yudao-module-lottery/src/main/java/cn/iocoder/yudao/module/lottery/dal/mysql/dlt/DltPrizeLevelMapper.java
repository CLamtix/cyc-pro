package cn.iocoder.yudao.module.lottery.dal.mysql.dlt;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.lottery.dal.dataobject.dlt.DltPrizeLevelDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface DltPrizeLevelMapper extends BaseMapperX<DltPrizeLevelDO> {

    default List<DltPrizeLevelDO> selectListByDrawId(Long drawId) {
        return selectList(DltPrizeLevelDO::getDrawId, drawId);
    }

    default void deleteByDrawId(Long drawId) {
        delete(DltPrizeLevelDO::getDrawId, drawId);
    }

    default void deleteByDrawIds(Collection<Long> drawIds) {
        delete(new LambdaQueryWrapperX<DltPrizeLevelDO>().in(DltPrizeLevelDO::getDrawId, drawIds));
    }

}
