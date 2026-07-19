package cn.iocoder.yudao.module.lottery.service.dlt;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltNumberCarryStatComputeRespVO;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltNumberCarryStatPageReqVO;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltNumberCarryStatRespVO;

import java.util.List;

/**
 * 大乐透号码带出统计 Service。
 */
public interface DltNumberCarryStatService {

    /**
     * 清空历史统计并基于全部开奖数据重新计算写入。
     */
    DltNumberCarryStatComputeRespVO computeAndSave();

    /**
     * 分页查询统计结果。
     */
    PageResult<DltNumberCarryStatRespVO> getCarryStatPage(DltNumberCarryStatPageReqVO pageReqVO);

    /**
     * 查询全部统计结果（走势图悬停使用）。
     */
    List<DltNumberCarryStatRespVO> getCarryStatList();

}
