package cn.iocoder.yudao.module.booking.admin.service.point;

import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantPointAdjustReqVO;

/**
 * 管理端积分：商家人工调账
 */
public interface AdminPointService {

    /**
     * 商家人工调账，写 ADJUST 流水
     *
     * @param reqVO 调账请求
     */
    void adjust(MerchantPointAdjustReqVO reqVO);

}
