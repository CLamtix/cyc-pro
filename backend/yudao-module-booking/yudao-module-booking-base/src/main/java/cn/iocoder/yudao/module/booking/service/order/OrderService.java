package cn.iocoder.yudao.module.booking.service.order;

import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;

import java.util.List;
import java.util.Map;

/**
 * 订单状态机：支付确认、超时关单、开闸关闸。不依赖管理端或小程序 VO。
 */
public interface OrderService {

    /**
     * 按编号加载订单（当前租户上下文）
     *
     * @param id 订单编号
     * @return 订单
     */
    OrderDO getRequired(Long id);

    /**
     * 跨租户加载订单
     *
     * @param orderId 订单编号
     * @return 订单
     */
    OrderDO loadAcrossTenant(Long orderId);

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
     * 当前租户上下文内确认支付，供 0 元下单调用
     *
     * @param orderId 订单编号
     */
    void confirmPaidCurrent(Long orderId);

    /**
     * 关闭仍为 CREATED 的订单并释库存
     *
     * @param orderId 订单编号
     * @param status  CANCELLED / CLOSED
     * @param reason  原因
     */
    void releaseCreated(Long orderId, String status, String reason);

    /**
     * 开闸。调用方已处于订单租户，并已持有房间锁
     *
     * @param orderId     订单编号
     * @param checkWindow 是否校验 [startAt, endAt]
     */
    void startUse(Long orderId, boolean checkWindow);

    /**
     * 关闸并完成订单。调用方已处于订单租户，并已持有房间锁
     *
     * @param orderId 订单编号
     */
    void finishUse(Long orderId);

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

    /**
     * 房间名称
     *
     * @param roomId 房间编号
     * @return 名称，可空
     */
    String loadRoomName(Long roomId);

    /**
     * 批量房间名
     *
     * @param orders 订单
     * @return roomId → name
     */
    Map<Long, String> loadRoomNames(List<OrderDO> orders);

}
