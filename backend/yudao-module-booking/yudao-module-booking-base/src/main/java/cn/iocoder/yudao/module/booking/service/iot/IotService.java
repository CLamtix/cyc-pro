package cn.iocoder.yudao.module.booking.service.iot;

import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;

/**
 * 物联网基础能力：订单开闸、关闸与回执。设备维护和回调在各自模块。
 */
public interface IotService {

    /**
     * 订单开闸：写 PENDING 并异步下发
     *
     * @param order 订单
     */
    void powerOn(OrderDO order);

    /**
     * 订单关闸：无绑定设备则跳过
     *
     * @param order 订单
     */
    void powerOff(OrderDO order);

    /**
     * 回执更新 ACK_OK / ACK_FAIL，并同步订单电闸状态
     *
     * @param requestId 请求标识
     * @param ok        是否成功
     * @param payload   响应载荷
     */
    void onAck(String requestId, boolean ok, String payload);

}
