package cn.iocoder.yudao.module.lottery.service.dlt;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.*;
import cn.iocoder.yudao.module.lottery.dal.dataobject.dlt.DltDrawDO;
import cn.iocoder.yudao.module.lottery.dal.dataobject.dlt.DltDrawNumberDO;
import cn.iocoder.yudao.module.lottery.dal.dataobject.dlt.DltPrizeLevelDO;
import cn.iocoder.yudao.module.lottery.dal.mysql.dlt.DltDrawMapper;
import cn.iocoder.yudao.module.lottery.dal.mysql.dlt.DltDrawNumberMapper;
import cn.iocoder.yudao.module.lottery.dal.mysql.dlt.DltPrizeLevelMapper;
import cn.iocoder.yudao.module.lottery.enums.dlt.DltNumberSortTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.validation.annotation.Validated;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.lottery.enums.ErrorCodeConstants.DLT_DRAW_NOT_EXISTS;

/**
 * 大乐透开奖 Service，负责分页查询、详情组装与体彩 JSON 批量导入。
 */
@Slf4j
@Service
@Validated
public class DltDrawServiceImpl implements DltDrawService {

    /** 主表每批事务处理的期数，平衡吞吐与长事务风险 */
    private static final int BATCH_SIZE = 100;
    /** 号码/奖级子表单次 insertBatch 条数上限 */
    private static final int CHILD_INSERT_BATCH_SIZE = 500;

    @Resource
    private DltDrawMapper dltDrawMapper;
    @Resource
    private DltDrawNumberMapper dltDrawNumberMapper;
    @Resource
    private DltPrizeLevelMapper dltPrizeLevelMapper;
    @Resource
    private TransactionTemplate transactionTemplate;

    @Override
    public PageResult<DltDrawRespVO> getDltDrawPage(DltDrawPageReqVO pageReqVO) {
        PageResult<DltDrawDO> pageResult = dltDrawMapper.selectPage(pageReqVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return PageResult.empty(pageResult.getTotal());
        }
        List<Long> drawIds = pageResult.getList().stream().map(DltDrawDO::getId).toList();
        // 列表页只展示自然排序号码，避免 N+1 再查 draw_order
        Map<Long, DltDrawNumberDO> numberMap = dltDrawNumberMapper
                .selectListByDrawIdsAndSortType(drawIds, DltNumberSortTypeEnum.NATURAL_SORT.getType())
                .stream()
                .collect(Collectors.toMap(DltDrawNumberDO::getDrawId, item -> item, (a, b) -> a));

        List<DltDrawRespVO> list = pageResult.getList().stream().map(draw -> {
            DltDrawRespVO respVO = BeanUtils.toBean(draw, DltDrawRespVO.class);
            DltDrawNumberDO numberDO = numberMap.get(draw.getId());
            if (numberDO != null) {
                respVO.setNaturalSortNumbers(BeanUtils.toBean(numberDO, DltDrawNumberRespVO.class));
            }
            return respVO;
        }).toList();
        return new PageResult<>(list, pageResult.getTotal());
    }

    @Override
    public DltDrawRespVO getDltDraw(Long id) {
        DltDrawDO draw = validateDltDrawExists(id);
        DltDrawRespVO respVO = BeanUtils.toBean(draw, DltDrawRespVO.class);
        List<DltDrawNumberDO> numberList = dltDrawNumberMapper.selectListByDrawId(id);
        for (DltDrawNumberDO numberDO : numberList) {
            DltDrawNumberRespVO numberRespVO = BeanUtils.toBean(numberDO, DltDrawNumberRespVO.class);
            if (DltNumberSortTypeEnum.NATURAL_SORT.getType().equals(numberDO.getSortType())) {
                respVO.setNaturalSortNumbers(numberRespVO);
            } else if (DltNumberSortTypeEnum.DRAW_ORDER.getType().equals(numberDO.getSortType())) {
                respVO.setDrawOrderNumbers(numberRespVO);
            }
        }
        List<DltPrizeLevelDO> prizeLevelList = dltPrizeLevelMapper.selectListByDrawId(id);
        respVO.setPrizeLevelList(BeanUtils.toBean(prizeLevelList, DltPrizeLevelRespVO.class));
        return respVO;
    }

    @Override
    public DltDrawImportRespVO importFromJson(DltDrawImportReqVO reqVO) {
        long startTime = System.currentTimeMillis();
        File file = FileUtil.file(reqVO.getFilePath());
        if (!file.exists()) {
            throw new IllegalArgumentException("JSON 文件不存在：" + reqVO.getFilePath());
        }

        Long tenantId = TenantContextHolder.getTenantId();
        log.info("[importDlt] 开始导入，file={}, size={} bytes, tenantId={}",
                file.getAbsolutePath(), file.length(), tenantId);

        long readStart = System.currentTimeMillis();
        JSONArray jsonArray = JSONUtil.parseArray(FileUtil.readUtf8String(file));
        log.info("[importDlt] JSON 解析完成，records={}, cost={}ms",
                jsonArray.size(), System.currentTimeMillis() - readStart);

        DltDrawImportRespVO respVO = DltDrawImportRespVO.builder()
                .totalCount(jsonArray.size())
                .createCount(0)
                .updateCount(0)
                .failureCount(0)
                .failureDrawNums(new LinkedHashMap<>())
                .build();

        List<JSONObject> allItems = new ArrayList<>(jsonArray.size());
        for (Object item : jsonArray) {
            allItems.add((JSONObject) item);
        }
        List<List<JSONObject>> batches = CollUtil.split(allItems, BATCH_SIZE);
        log.info("[importDlt] 分批处理，batchSize={}, batchCount={}", BATCH_SIZE, batches.size());

        for (int i = 0; i < batches.size(); i++) {
            List<JSONObject> batch = batches.get(i);
            int batchNo = i + 1;
            long batchStart = System.currentTimeMillis();
            try {
                transactionTemplate.executeWithoutResult(status -> importBatch(batch, respVO));
                log.info("[importDlt] 第 {}/{} 批完成，size={}, create={}, update={}, fail={}, cost={}ms",
                        batchNo, batches.size(), batch.size(),
                        respVO.getCreateCount(), respVO.getUpdateCount(), respVO.getFailureCount(),
                        System.currentTimeMillis() - batchStart);
            } catch (Exception ex) {
                log.error("[importDlt] 第 {}/{} 批事务失败，size={}", batchNo, batches.size(), batch.size(), ex);
                for (JSONObject jsonObject : batch) {
                    addFailure(respVO, jsonObject.getStr("lotteryDrawNum"), "批次事务失败：" + ex.getMessage());
                }
            }
        }

        respVO.setDurationMs(System.currentTimeMillis() - startTime);
        log.info("[importDlt] 导入结束，total={}, create={}, update={}, fail={}, duration={}ms",
                respVO.getTotalCount(), respVO.getCreateCount(), respVO.getUpdateCount(),
                respVO.getFailureCount(), respVO.getDurationMs());
        if (CollUtil.isNotEmpty(respVO.getFailureDrawNums())) {
            log.warn("[importDlt] 失败明细（前 10 条）: {}",
                    respVO.getFailureDrawNums().entrySet().stream().limit(10).toList());
        }
        return respVO;
    }

    private void importBatch(List<JSONObject> batch, DltDrawImportRespVO respVO) {
        List<String> lotteryDrawNums = batch.stream()
                .map(item -> item.getStr("lotteryDrawNum"))
                .filter(StrUtil::isNotBlank)
                .distinct()
                .toList();
        Map<String, DltDrawDO> existMap = dltDrawMapper.selectListByLotteryDrawNums(lotteryDrawNums).stream()
                .collect(Collectors.toMap(DltDrawDO::getLotteryDrawNum, item -> item, (a, b) -> a));

        List<DltDrawDO> insertList = new ArrayList<>();
        List<DltDrawDO> updateList = new ArrayList<>();
        Map<String, DltDrawDO> successDrawMap = new LinkedHashMap<>();

        for (JSONObject jsonObject : batch) {
            String lotteryDrawNum = jsonObject.getStr("lotteryDrawNum");
            try {
                DltDrawDO draw = buildDrawDO(jsonObject);
                DltDrawDO existDraw = existMap.get(lotteryDrawNum);
                if (existDraw != null) {
                    draw.setId(existDraw.getId());
                    updateList.add(draw);
                } else {
                    insertList.add(draw);
                }
                successDrawMap.put(lotteryDrawNum, draw);
            } catch (Exception ex) {
                log.error("[importDlt] 主表解析失败，lotteryDrawNum={}", lotteryDrawNum, ex);
                addFailure(respVO, lotteryDrawNum, ex.getMessage());
            }
        }

        if (CollUtil.isNotEmpty(updateList)) {
            dltDrawMapper.updateBatch(updateList);
            List<Long> updateDrawIds = updateList.stream().map(DltDrawDO::getId).toList();
            // 更新主表后全量替换子表，保证与最新 JSON 一致
            dltDrawNumberMapper.deleteByDrawIds(updateDrawIds);
            dltPrizeLevelMapper.deleteByDrawIds(updateDrawIds);
            respVO.setUpdateCount(respVO.getUpdateCount() + updateList.size());
        }

        if (CollUtil.isNotEmpty(insertList)) {
            dltDrawMapper.insertBatch(insertList, BATCH_SIZE);
            refreshDrawIds(insertList);
            respVO.setCreateCount(respVO.getCreateCount() + insertList.size());
        }

        List<DltDrawNumberDO> numberList = new ArrayList<>();
        List<DltPrizeLevelDO> prizeLevelList = new ArrayList<>();
        for (JSONObject jsonObject : batch) {
            String lotteryDrawNum = jsonObject.getStr("lotteryDrawNum");
            DltDrawDO draw = successDrawMap.get(lotteryDrawNum);
            if (draw == null || draw.getId() == null) {
                continue;
            }
            try {
                buildDrawNumbers(numberList, draw.getId(), jsonObject);
                buildPrizeLevels(prizeLevelList, draw.getId(), jsonObject);
            } catch (Exception ex) {
                log.error("[importDlt] 子表解析失败，lotteryDrawNum={}, drawId={}",
                        lotteryDrawNum, draw.getId(), ex);
                addFailure(respVO, lotteryDrawNum, ex.getMessage());
            }
        }

        if (CollUtil.isNotEmpty(numberList)) {
            dltDrawNumberMapper.insertBatch(numberList, CHILD_INSERT_BATCH_SIZE);
        }
        if (CollUtil.isNotEmpty(prizeLevelList)) {
            dltPrizeLevelMapper.insertBatch(prizeLevelList, CHILD_INSERT_BATCH_SIZE);
        }
    }

    /**
     * insertBatch 批量写入后不一定回填主键，需按期号反查以关联子表
     */
    private void refreshDrawIds(List<DltDrawDO> insertList) {
        List<String> lotteryDrawNums = insertList.stream().map(DltDrawDO::getLotteryDrawNum).toList();
        Map<String, Long> idMap = dltDrawMapper.selectListByLotteryDrawNums(lotteryDrawNums).stream()
                .collect(Collectors.toMap(DltDrawDO::getLotteryDrawNum, DltDrawDO::getId, (a, b) -> a));
        for (DltDrawDO draw : insertList) {
            Long drawId = idMap.get(draw.getLotteryDrawNum());
            if (drawId == null) {
                throw new IllegalStateException("导入后未找到期号对应主键：" + draw.getLotteryDrawNum());
            }
            draw.setId(drawId);
        }
    }

    private DltDrawDO buildDrawDO(JSONObject jsonObject) {
        DltDrawDO draw = new DltDrawDO();
        draw.setLotteryDrawNum(jsonObject.getStr("lotteryDrawNum"));
        draw.setLotteryDrawTime(LocalDate.parse(jsonObject.getStr("lotteryDrawTime")));
        draw.setLotteryDrawStatus(jsonObject.getInt("lotteryDrawStatus"));
        draw.setLotteryGameName(jsonObject.getStr("lotteryGameName"));
        draw.setLotteryGameNum(jsonObject.getStr("lotteryGameNum"));
        draw.setTotalSaleAmount(parseDecimal(jsonObject.getStr("totalSaleAmount")));
        draw.setPoolBalance(parseDecimal(jsonObject.getStr("poolBalance")));
        draw.setPoolBalanceAfterdraw(parseDecimal(jsonObject.getStr("poolBalanceAfterdraw")));
        draw.setDrawPdfUrl(jsonObject.getStr("drawPdfUrl"));
        return draw;
    }

    private void buildDrawNumbers(List<DltDrawNumberDO> numberList, Long drawId, JSONObject jsonObject) {
        appendDrawNumber(numberList, drawId, DltNumberSortTypeEnum.NATURAL_SORT.getType(),
                jsonObject.getStr("lotteryDrawResult"));
        appendDrawNumber(numberList, drawId, DltNumberSortTypeEnum.DRAW_ORDER.getType(),
                jsonObject.getStr("lotteryUnsortDrawresult"));
    }

    private void appendDrawNumber(List<DltDrawNumberDO> numberList, Long drawId, String sortType, String numberStr) {
        if (StrUtil.isBlank(numberStr)) {
            return;
        }
        String[] parts = numberStr.trim().split("\\s+");
        if (parts.length < 7) {
            throw new IllegalArgumentException("号码格式不正确：" + numberStr);
        }
        DltDrawNumberDO numberDO = new DltDrawNumberDO();
        numberDO.setDrawId(drawId);
        numberDO.setSortType(sortType);
        numberDO.setRed1(Integer.parseInt(parts[0]));
        numberDO.setRed2(Integer.parseInt(parts[1]));
        numberDO.setRed3(Integer.parseInt(parts[2]));
        numberDO.setRed4(Integer.parseInt(parts[3]));
        numberDO.setRed5(Integer.parseInt(parts[4]));
        numberDO.setBlue1(Integer.parseInt(parts[5]));
        numberDO.setBlue2(Integer.parseInt(parts[6]));
        numberList.add(numberDO);
    }

    private void buildPrizeLevels(List<DltPrizeLevelDO> prizeLevelList, Long drawId, JSONObject jsonObject) {
        JSONArray prizeLevels = jsonObject.getJSONArray("prizeLevelList");
        if (CollUtil.isEmpty(prizeLevels)) {
            return;
        }
        for (Object prizeItem : prizeLevels) {
            JSONObject prizeJson = (JSONObject) prizeItem;
            DltPrizeLevelDO prizeLevel = new DltPrizeLevelDO();
            prizeLevel.setDrawId(drawId);
            prizeLevel.setPrizeLevel(prizeJson.getStr("prizeLevel"));
            prizeLevel.setSort(prizeJson.getInt("sort"));
            prizeLevel.setGroupCode(prizeJson.getStr("group"));
            prizeLevel.setAwardType(prizeJson.getInt("awardType"));
            prizeLevel.setStakeCount(parseLong(prizeJson.getStr("stakeCount")));
            // 追加奖未开出时 stakeAmountFormat 为 "-1"，stakeAmount 为 "---"
            prizeLevel.setStakeAmount(parseDecimal(prizeJson.getStr("stakeAmountFormat")));
            if (prizeLevel.getStakeAmount() == null) {
                prizeLevel.setStakeAmount(parseDecimal(prizeJson.getStr("stakeAmount")));
            }
            prizeLevel.setStakeAmountFormat(prizeJson.getStr("stakeAmountFormat"));
            prizeLevel.setTotalPrizeAmount(parseDecimal(prizeJson.getStr("totalPrizeamount")));
            prizeLevel.setLotteryCondition(prizeJson.getStr("lotteryCondition"));
            prizeLevelList.add(prizeLevel);
        }
    }

    private void addFailure(DltDrawImportRespVO respVO, String lotteryDrawNum, String reason) {
        String key = StrUtil.blankToDefault(lotteryDrawNum, "未知期号");
        if (!respVO.getFailureDrawNums().containsKey(key)) {
            respVO.setFailureCount(respVO.getFailureCount() + 1);
        }
        respVO.getFailureDrawNums().put(key, reason);
    }

    /** 体彩 API 用 "---" / "-1" 表示无数据，需转为 null 再入库 */
    private BigDecimal parseDecimal(String value) {
        if (StrUtil.isBlank(value) || "---".equals(value) || "-1".equals(value)) {
            return null;
        }
        String normalized = value.replace(",", "");
        try {
            return new BigDecimal(normalized);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Long parseLong(String value) {
        if (StrUtil.isBlank(value) || "---".equals(value)) {
            return null;
        }
        String normalized = value.replace(",", "");
        try {
            return Long.parseLong(normalized);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private DltDrawDO validateDltDrawExists(Long id) {
        DltDrawDO draw = dltDrawMapper.selectById(id);
        if (draw == null) {
            throw exception(DLT_DRAW_NOT_EXISTS);
        }
        return draw;
    }

}
