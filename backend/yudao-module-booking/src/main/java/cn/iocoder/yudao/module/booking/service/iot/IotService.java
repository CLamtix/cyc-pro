package cn.iocoder.yudao.module.booking.service.iot;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantDeviceCommandReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantDeviceCommandRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantDeviceCreateReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantDevicePageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantDeviceRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantIotCommandPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantIotCommandRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantRoomBindDeviceReqVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;

/**
 * 物联网服务：设备登记、房间绑定、开/关闸、回执与心跳
 */
public interface IotService {

    /**
     * 登记设备；同租户同 SN 幂等返回已有编号
     *
     * @param reqVO 登记请求
     * @return 设备编号
     */
    Long createDevice(MerchantDeviceCreateReqVO reqVO);

    /**
     * 设备分页
     *
     * @param reqVO 查询
     * @return 分页
     */
    PageResult<MerchantDeviceRespVO> getDevicePage(MerchantDevicePageReqVO reqVO);

    /**
     * 设备详情
     *
     * @param id 设备编号
     * @return 详情
     */
    MerchantDeviceRespVO getDevice(Long id);

    /**
     * 绑定电闸到房间（同房间 POWER 以新设备替换）
     *
     * @param reqVO 绑定请求
     */
    void bindRoom(MerchantRoomBindDeviceReqVO reqVO);

    /**
     * 运维指令
     *
     * @param reqVO 指令
     * @return requestId 与状态
     */
    MerchantDeviceCommandRespVO sendOpsCommand(MerchantDeviceCommandReqVO reqVO);

    /**
     * 指令记录分页
     *
     * @param reqVO 查询
     * @return 分页
     */
    PageResult<MerchantIotCommandRespVO> getCommandPage(MerchantIotCommandPageReqVO reqVO);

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
     * 设备回执（验签）
     *
     * @param signature Header X-IoT-Signature
     * @param body      原始 JSON
     */
    void handleCallback(String signature, String body);

    /**
     * 设备心跳（验签）
     *
     * @param signature Header X-IoT-Signature
     * @param body      原始 JSON
     */
    void handleHeartbeat(String signature, String body);

    /**
     * 回执更新 ACK_OK / ACK_FAIL，并同步订单电闸状态
     *
     * @param requestId 请求标识
     * @param ok        是否成功
     * @param payload   响应载荷
     */
    void onAck(String requestId, boolean ok, String payload);

}
