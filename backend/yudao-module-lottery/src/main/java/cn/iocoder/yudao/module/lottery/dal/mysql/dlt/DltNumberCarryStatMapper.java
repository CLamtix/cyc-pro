package cn.iocoder.yudao.module.lottery.dal.mysql.dlt;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltNumberCarryStatPageReqVO;
import cn.iocoder.yudao.module.lottery.dal.dataobject.dlt.DltNumberCarryStatDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DltNumberCarryStatMapper extends BaseMapperX<DltNumberCarryStatDO> {

    default PageResult<DltNumberCarryStatDO> selectPage(DltNumberCarryStatPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DltNumberCarryStatDO>()
                .eqIfPresent(DltNumberCarryStatDO::getMainNumber, reqVO.getMainNumber())
                .eqIfPresent(DltNumberCarryStatDO::getZoneType, reqVO.getZoneType())
                .orderByAsc(DltNumberCarryStatDO::getZoneType)
                .orderByAsc(DltNumberCarryStatDO::getMainNumber));
    }

    default void deleteAll() {
        delete(new LambdaQueryWrapperX<>());
    }

    default List<DltNumberCarryStatDO> selectListAll() {
        return selectList(new LambdaQueryWrapperX<DltNumberCarryStatDO>()
                .orderByAsc(DltNumberCarryStatDO::getZoneType)
                .orderByAsc(DltNumberCarryStatDO::getMainNumber));
    }

}
