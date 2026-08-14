package cn.iocoder.yudao.module.booking.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantOrderPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantOrderRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsOrderPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsOrderRespVO;
import cn.iocoder.yudao.module.booking.controller.app.order.vo.AppOrderCancelReqVO;
import cn.iocoder.yudao.module.booking.controller.app.order.vo.AppOrderCreateReqVO;
import cn.iocoder.yudao.module.booking.controller.app.order.vo.AppOrderCreateRespVO;
import cn.iocoder.yudao.module.booking.controller.app.order.vo.AppOrderPageReqVO;
import cn.iocoder.yudao.module.booking.controller.app.order.vo.AppOrderRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;

/**
 * 订单服务：创建、取消、超时关单、开闸/关闸
 */
public interface OrderService {

    /**
     * 创建预约订单
     *
     * @param reqVO           下单请求
     * @param idempotencyKey  Idempotency-Key，可空
     * @return 订单号与支付截止时间
     */
    AppOrderCreateRespVO create(AppOrderCreateReqVO reqVO, String idempotencyKey);

    /**
     * C 端订单详情（本人）
     *
     * @param id 订单编号
     * @return 详情
     */
    AppOrderRespVO getAppOrder(Long id);

    /**
     * C 端我的订单分页
     *
     * @param reqVO 查询
     * @return 分页
     */
    PageResult<AppOrderRespVO> getAppOrderPage(AppOrderPageReqVO reqVO);

    /**
     * 取消 CREATED 订单并释放库存
     *
     * @param reqVO 取消请求
     */
    void cancel(AppOrderCancelReqVO reqVO);

    /**
     * 超时关单：仍为 CREATED 则 CLOSED 并释库存
     *
     * @param id 订单编号
     */
    void closeTimeout(Long id);

    /**
     * 支付成功：CREATED → PAID，busy CONFIRMED
     *
     * @param orderId 订单编号
     */
    void confirmPaid(Long orderId);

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

    /**
     * 按编号加载订单（当前租户上下文）
     *
     * @param id 订单编号
     * @return 订单
     */
    OrderDO getRequired(Long id);

    /**
     * C 端开始使用 / 开闸（本人、PAID、有效时段）
     *
     * @param orderId 订单编号
     */
    void start(Long orderId);

    /**
     * C 端提前结束 / 关闸
     *
     * @param orderId 订单编号
     */
    void finish(Long orderId);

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
     * 定时自动开闸：PAID 且已到 startAt
     *
     * @param orderId 订单编号
     */
    void autoPowerOn(Long orderId);

    /**
     * 定时自动完成：已过 endAt 的 PAID / IN_USE
     *
     * @param orderId 订单编号
     */
    void autoComplete(Long orderId);

}
