package cn.iocoder.yudao.module.lottery.service.dlt;

import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltTrendListReqVO;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltTrendRowRespVO;

import java.util.List;

/**
 * 大乐透走势图 Service。
 */
public interface DltTrendService {

    /**
     * 获取最近若干期走势图数据，按开奖时间升序返回。
     */
    List<DltTrendRowRespVO> getTrendList(DltTrendListReqVO reqVO);

}
