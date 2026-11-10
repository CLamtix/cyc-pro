package cn.iocoder.yudao.module.booking.app.service.iot;

/**
 * 设备回调：回执验签与心跳
 */
public interface AppIotService {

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

}
