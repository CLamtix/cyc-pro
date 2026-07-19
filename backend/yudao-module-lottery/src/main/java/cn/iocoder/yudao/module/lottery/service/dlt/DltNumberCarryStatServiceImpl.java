package cn.iocoder.yudao.module.lottery.service.dlt;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltNumberCarryStatComputeRespVO;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltNumberCarryStatPageReqVO;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltNumberCarryStatRespVO;
import cn.iocoder.yudao.module.lottery.dal.dataobject.dlt.DltDrawDO;
import cn.iocoder.yudao.module.lottery.dal.dataobject.dlt.DltDrawNumberDO;
import cn.iocoder.yudao.module.lottery.dal.dataobject.dlt.DltNumberCarryStatDO;
import cn.iocoder.yudao.module.lottery.dal.mysql.dlt.DltDrawMapper;
import cn.iocoder.yudao.module.lottery.dal.mysql.dlt.DltDrawNumberMapper;
import cn.iocoder.yudao.module.lottery.dal.mysql.dlt.DltNumberCarryStatMapper;
import cn.iocoder.yudao.module.lottery.enums.dlt.DltNumberSortTypeEnum;
import cn.iocoder.yudao.module.lottery.enums.dlt.DltNumberZoneEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 大乐透号码带出统计 Service 实现。
 * <p>
 * 相邻两期配对：上一期每个号码 × 下一期同分区每个号码，各计 1 次带出。
 */
@Service
@Validated
public class DltNumberCarryStatServiceImpl implements DltNumberCarryStatService {

    private static final int INSERT_BATCH_SIZE = 500;

    @Resource
    private DltNumberCarryStatMapper dltNumberCarryStatMapper;
    @Resource
    private DltDrawMapper dltDrawMapper;
    @Resource
    private DltDrawNumberMapper dltDrawNumberMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DltNumberCarryStatComputeRespVO computeAndSave() {
        long startTime = System.currentTimeMillis();

        dltNumberCarryStatMapper.deleteAll();

        List<DltDrawDO> draws = dltDrawMapper.selectListOrderByDrawTimeAsc();
        if (draws.size() < 2) {
            return DltNumberCarryStatComputeRespVO.builder()
                    .pairCount(0)
                    .rowCount(0)
                    .durationMs(System.currentTimeMillis() - startTime)
                    .build();
        }

        List<Long> drawIds = draws.stream().map(DltDrawDO::getId).toList();
        Map<Long, DltDrawNumberDO> numberMap = dltDrawNumberMapper
                .selectListByDrawIdsAndSortType(drawIds, DltNumberSortTypeEnum.NATURAL_SORT.getType())
                .stream()
                .collect(Collectors.toMap(DltDrawNumberDO::getDrawId, item -> item, (a, b) -> a));

        Map<Integer, Map<Integer, Integer>> redStats = new HashMap<>();
        Map<Integer, Map<Integer, Integer>> blueStats = new HashMap<>();
        int pairCount = 0;
        for (int i = 0; i < draws.size() - 1; i++) {
            DltDrawNumberDO prev = numberMap.get(draws.get(i).getId());
            DltDrawNumberDO next = numberMap.get(draws.get(i + 1).getId());
            if (prev == null || next == null) {
                continue;
            }
            pairCount++;
            accumulateCarryStats(redStats, getRedNumbers(prev), getRedNumbers(next));
            accumulateCarryStats(blueStats, getBlueNumbers(prev), getBlueNumbers(next));
        }

        List<DltNumberCarryStatDO> insertList = new ArrayList<>();
        buildStatRows(insertList, redStats, DltNumberZoneEnum.RED);
        buildStatRows(insertList, blueStats, DltNumberZoneEnum.BLUE);
        if (CollUtil.isNotEmpty(insertList)) {
            dltNumberCarryStatMapper.insertBatch(insertList, INSERT_BATCH_SIZE);
        }

        return DltNumberCarryStatComputeRespVO.builder()
                .pairCount(pairCount)
                .rowCount(insertList.size())
                .durationMs(System.currentTimeMillis() - startTime)
                .build();
    }

    @Override
    public PageResult<DltNumberCarryStatRespVO> getCarryStatPage(DltNumberCarryStatPageReqVO pageReqVO) {
        PageResult<DltNumberCarryStatDO> pageResult = dltNumberCarryStatMapper.selectPage(pageReqVO);
        return BeanUtils.toBean(pageResult, DltNumberCarryStatRespVO.class);
    }

    @Override
    public List<DltNumberCarryStatRespVO> getCarryStatList() {
        return BeanUtils.toBean(dltNumberCarryStatMapper.selectListAll(), DltNumberCarryStatRespVO.class);
    }

    private void accumulateCarryStats(Map<Integer, Map<Integer, Integer>> stats,
                                      int[] mainNumbers, int[] carryNumbers) {
        for (int main : mainNumbers) {
            Map<Integer, Integer> carryMap = stats.computeIfAbsent(main, key -> new HashMap<>());
            for (int carry : carryNumbers) {
                carryMap.merge(carry, 1, Integer::sum);
            }
        }
    }

    private void buildStatRows(List<DltNumberCarryStatDO> insertList,
                               Map<Integer, Map<Integer, Integer>> stats,
                               DltNumberZoneEnum zone) {
        for (Map.Entry<Integer, Map<Integer, Integer>> entry : stats.entrySet()) {
            DltNumberCarryStatDO row = new DltNumberCarryStatDO();
            row.setMainNumber(entry.getKey());
            row.setZoneType(zone.getType());

            Map<String, Integer> carryCountJson = new LinkedHashMap<>();
            entry.getValue().forEach((number, count) -> carryCountJson.put(String.valueOf(number), count));
            row.setCarryCountJson(carryCountJson);

            List<DltNumberCarryStatDO.CarryItem> carrySortedJson = entry.getValue().entrySet().stream()
                    .map(item -> new DltNumberCarryStatDO.CarryItem(item.getKey(), item.getValue()))
                    .sorted(Comparator.comparing(DltNumberCarryStatDO.CarryItem::getCount).reversed()
                            .thenComparing(DltNumberCarryStatDO.CarryItem::getNumber))
                    .toList();
            row.setCarrySortedJson(carrySortedJson);
            insertList.add(row);
        }
    }

    private int[] getRedNumbers(DltDrawNumberDO numberDO) {
        return new int[]{numberDO.getRed1(), numberDO.getRed2(), numberDO.getRed3(),
                numberDO.getRed4(), numberDO.getRed5()};
    }

    private int[] getBlueNumbers(DltDrawNumberDO numberDO) {
        return new int[]{numberDO.getBlue1(), numberDO.getBlue2()};
    }

}
