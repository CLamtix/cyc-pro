package cn.iocoder.yudao.module.lottery.dal.mysql.dlt;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.lottery.dal.dataobject.dlt.DltDrawNumberDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface DltDrawNumberMapper extends BaseMapperX<DltDrawNumberDO> {

    default List<DltDrawNumberDO> selectListByDrawIdsAndSortType(Collection<Long> drawIds, String sortType) {
        return selectList(new LambdaQueryWrapperX<DltDrawNumberDO>()
                .in(DltDrawNumberDO::getDrawId, drawIds)
                .eq(DltDrawNumberDO::getSortType, sortType));
    }

    default List<DltDrawNumberDO> selectListByDrawId(Long drawId) {
        return selectList(DltDrawNumberDO::getDrawId, drawId);
    }

    default void deleteByDrawId(Long drawId) {
        delete(DltDrawNumberDO::getDrawId, drawId);
    }

    default void deleteByDrawIds(Collection<Long> drawIds) {
        delete(new LambdaQueryWrapperX<DltDrawNumberDO>().in(DltDrawNumberDO::getDrawId, drawIds));
    }

}
