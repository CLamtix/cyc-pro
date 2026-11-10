package cn.iocoder.yudao.module.booking.app.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderCancelReqVO;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderCreateReqVO;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderCreateRespVO;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderPageReqVO;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderRespVO;

/**
 * 小程序订单：下单、本人查询、取消、开闸
 */
public interface AppOrderService {

    /**
     * 创建预约订单
     *
     * @param reqVO          下单请求
     * @param idempotencyKey Idempotency-Key，可空
     * @return 订单号与支付截止时间
     */
    AppOrderCreateRespVO create(AppOrderCreateReqVO reqVO, String idempotencyKey);

    /**
     * C 端订单详情（本人）
     *
     * @param id 订单编号
     * @return 详情
     */
    AppOrderRespVO getOrder(Long id);

    /**
     * C 端我的订单分页
     *
     * @param reqVO 查询
     * @return 分页
     */
    PageResult<AppOrderRespVO> getOrderPage(AppOrderPageReqVO reqVO);

    /**
     * 取消 CREATED 订单并释放库存
     *
     * @param reqVO 取消请求
     */
    void cancel(AppOrderCancelReqVO reqVO);

    /**
     * 开始使用 / 开闸（本人、PAID、有效时段）
     *
     * @param orderId 订单编号
     */
    void start(Long orderId);

    /**
     * 提前结束 / 关闸
     *
     * @param orderId 订单编号
     */
    void finish(Long orderId);

}
