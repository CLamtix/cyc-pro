package cn.iocoder.yudao.module.lottery.service.dlt;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltDrawImportReqVO;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltDrawImportRespVO;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltDrawPageReqVO;
import cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo.DltDrawRespVO;

public interface DltDrawService {

    /**
     * 获得大乐透开奖分页
     */
    PageResult<DltDrawRespVO> getDltDrawPage(DltDrawPageReqVO pageReqVO);

    /**
     * 获得大乐透开奖详情
     */
    DltDrawRespVO getDltDraw(Long id);

    /**
     * 从服务端本地 JSON 文件批量导入，按期号幂等（已存在则更新）。
     * <p>
     * 文件路径为<strong>后端服务器</strong>可访问的绝对路径，非浏览器上传；
     * 导入按 100 期分批提交事务。
     */
    DltDrawImportRespVO importFromJson(DltDrawImportReqVO reqVO);

}
