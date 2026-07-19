package cn.iocoder.yudao.module.lottery.service.dlt;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltTrendListReqVO;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltTrendRowRespVO;
import cn.iocoder.yudao.module.lottery.dal.dataobject.dlt.DltDrawDO;
import cn.iocoder.yudao.module.lottery.dal.dataobject.dlt.DltDrawNumberDO;
import cn.iocoder.yudao.module.lottery.dal.mysql.dlt.DltDrawMapper;
import cn.iocoder.yudao.module.lottery.dal.mysql.dlt.DltDrawNumberMapper;
import cn.iocoder.yudao.module.lottery.enums.dlt.DltNumberSortTypeEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Validated
public class DltTrendServiceImpl implements DltTrendService {

    @Resource
    private DltDrawMapper dltDrawMapper;
    @Resource
    private DltDrawNumberMapper dltDrawNumberMapper;

    @Override
    public List<DltTrendRowRespVO> getTrendList(DltTrendListReqVO reqVO) {
        List<DltDrawDO> recentDraws = dltDrawMapper.selectRecentList(reqVO.getLimit());
        if (CollUtil.isEmpty(recentDraws)) {
            return Collections.emptyList();
        }
        // 走势图从上到下由旧到新，最后一行为最近一期
        Collections.reverse(recentDraws);

        List<Long> drawIds = recentDraws.stream().map(DltDrawDO::getId).toList();
        Map<Long, DltDrawNumberDO> numberMap = dltDrawNumberMapper
                .selectListByDrawIdsAndSortType(drawIds, DltNumberSortTypeEnum.NATURAL_SORT.getType())
                .stream()
                .collect(Collectors.toMap(DltDrawNumberDO::getDrawId, item -> item, (a, b) -> a));

        List<DltTrendRowRespVO> rows = new ArrayList<>(recentDraws.size());
        for (DltDrawDO draw : recentDraws) {
            DltDrawNumberDO numberDO = numberMap.get(draw.getId());
            if (numberDO == null) {
                continue;
            }
            DltTrendRowRespVO row = new DltTrendRowRespVO();
            row.setLotteryDrawNum(draw.getLotteryDrawNum());
            row.setLotteryDrawTime(draw.getLotteryDrawTime().toString());
            row.setRedNumbers(List.of(numberDO.getRed1(), numberDO.getRed2(), numberDO.getRed3(),
                    numberDO.getRed4(), numberDO.getRed5()));
            row.setBlueNumbers(List.of(numberDO.getBlue1(), numberDO.getBlue2()));
            rows.add(row);
        }
        return rows;
    }

}
