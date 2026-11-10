package cn.iocoder.yudao.module.booking.app.service.point;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.app.controller.point.vo.AppPointAccountRespVO;
import cn.iocoder.yudao.module.booking.app.controller.point.vo.AppPointLedgerPageReqVO;
import cn.iocoder.yudao.module.booking.app.controller.point.vo.AppPointLedgerRespVO;

/**
 * 小程序积分：余额与流水分页
 */
public interface AppPointService {

    /**
     * 当前用户积分余额
     *
     * @param entryCode shopCode 或兼容旧 tenantCode
     * @return 账户
     */
    AppPointAccountRespVO getMe(String entryCode);

    /**
     * 当前用户积分流水分页
     *
     * @param reqVO 查询（含 tenantCode / shopCode）
     * @return 分页
     */
    PageResult<AppPointLedgerRespVO> getLedgerPage(AppPointLedgerPageReqVO reqVO);

}
