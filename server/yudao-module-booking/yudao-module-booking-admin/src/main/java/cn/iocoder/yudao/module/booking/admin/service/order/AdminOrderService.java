package cn.iocoder.yudao.module.booking.admin.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantOrderPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantOrderRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsOrderPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsOrderRespVO;

/**
 * 管理端订单：商家查询、代开闸，运营只读巡检
 */
public interface AdminOrderService {

    /**
     * 管理端订单分页（当前租户）
     *
     * @param reqVO 查询
     * @return 分页
     */
    PageResult<MerchantOrderRespVO> getMerchantOrderPage(MerchantOrderPageReqVO reqVO);

    /**
     * 管理端订单详情
     *
     * @param id 订单编号
     * @return 详情
     */
    MerchantOrderRespVO getMerchantOrder(Long id);

    /**
     * 商家代客开闸
     *
     * @param orderId 订单编号
     * @param reason  原因
     */
    void merchantPowerOn(Long orderId, String reason);

    /**
     * 商家强制关闸（不结束订单）
     *
     * @param orderId 订单编号
     * @param reason  原因
     */
    void merchantPowerOff(Long orderId, String reason);

    /**
     * 运营端跨租户订单分页（只读、手机脱敏）
     *
     * @param reqVO 查询
     * @return 分页
     */
    PageResult<OpsOrderRespVO> getOpsOrderPage(OpsOrderPageReqVO reqVO);

    /**
     * 运营端跨租户订单详情（只读、手机脱敏）
     *
     * @param id 订单编号
     * @return 详情
     */
    OpsOrderRespVO getOpsOrder(Long id);

}
