package cn.iocoder.yudao.module.lottery.dal.mysql.dlt;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltDrawPageReqVO;
import cn.iocoder.yudao.module.lottery.dal.dataobject.dlt.DltDrawDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface DltDrawMapper extends BaseMapperX<DltDrawDO> {

    default PageResult<DltDrawDO> selectPage(DltDrawPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DltDrawDO>()
                .likeIfPresent(DltDrawDO::getLotteryDrawNum, reqVO.getLotteryDrawNum())
                .betweenIfPresent(DltDrawDO::getLotteryDrawTime, reqVO.getLotteryDrawTime())
                .orderByDesc(DltDrawDO::getLotteryDrawTime)
                .orderByDesc(DltDrawDO::getLotteryDrawNum));
    }

    default DltDrawDO selectByLotteryDrawNum(String lotteryDrawNum) {
        return selectOne(DltDrawDO::getLotteryDrawNum, lotteryDrawNum);
    }

    default List<DltDrawDO> selectListByLotteryDrawNums(Collection<String> lotteryDrawNums) {
        // 租户插件自动追加 tenant_id 条件，用于导入时批量判断期号是否已存在
        return selectList(new LambdaQueryWrapperX<DltDrawDO>()
                .in(DltDrawDO::getLotteryDrawNum, lotteryDrawNums));
    }

    default List<DltDrawDO> selectListOrderByDrawTimeAsc() {
        return selectList(new LambdaQueryWrapperX<DltDrawDO>()
                .orderByAsc(DltDrawDO::getLotteryDrawTime)
                .orderByAsc(DltDrawDO::getLotteryDrawNum));
    }

    default List<DltDrawDO> selectRecentList(int limit) {
        return selectList(new LambdaQueryWrapperX<DltDrawDO>()
                .orderByDesc(DltDrawDO::getLotteryDrawTime)
                .orderByDesc(DltDrawDO::getLotteryDrawNum)
                .last("LIMIT " + limit));
    }

}
