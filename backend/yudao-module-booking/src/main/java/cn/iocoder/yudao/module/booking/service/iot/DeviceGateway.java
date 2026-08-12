package cn.iocoder.yudao.module.booking.service.iot;

import cn.iocoder.yudao.module.booking.dal.dataobject.iot.IotCommandDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.IotDeviceDO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 设备网关：下发开闸/关闸/查询指令（HTTP 或 Mock）
 */
public interface DeviceGateway {

    /**
     * 下发指令
     *
     * @param command 指令
     * @param device  设备
     * @return 下发结果
     */
    DeviceSendResult send(IotCommandDO command, IotDeviceDO device);

    /**
     * 网关下发结果
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    class DeviceSendResult {

        /** 是否下发成功 */
        private boolean success;
        /** 网关响应原文 */
        private String responsePayload;

        /**
         * 成功结果
         *
         * @param payload 响应
         * @return 结果
         */
        public static DeviceSendResult ok(String payload) {
            return new DeviceSendResult(true, payload);
        }

        /**
         * 失败结果
         *
         * @param payload 响应
         * @return 结果
         */
        public static DeviceSendResult fail(String payload) {
            return new DeviceSendResult(false, payload);
        }

    }

}
