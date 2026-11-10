package cn.iocoder.yudao.module.booking.service.iot;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.IotCommandDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.IotDeviceDO;
import cn.iocoder.yudao.module.booking.framework.config.BookingIotProperties;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 设备网关：mock 直接成功；否则 HTTP POST 到配置地址
 */
@Component
@Slf4j
public class DeviceGatewayImpl implements DeviceGateway {

    @Resource
    private BookingIotProperties iotProperties;

    @Override
    public DeviceSendResult send(IotCommandDO command, IotDeviceDO device) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("requestId", command.getRequestId());
        payload.put("deviceSn", device.getDeviceSn());
        payload.put("command", command.getCommand());
        payload.put("orderId", command.getOrderId());
        payload.put("roomId", command.getRoomId());
        String json = JsonUtils.toJsonString(payload);
        if (iotProperties.isMock()) {
            log.info("[send][mock requestId={} deviceSn={} command={}]",
                    command.getRequestId(), device.getDeviceSn(), command.getCommand());
            return DeviceSendResult.ok("MOCK_OK");
        }
        if (StrUtil.isBlank(iotProperties.getHttpBaseUrl())) {
            log.error("[send][httpBaseUrl 未配置 requestId={}]", command.getRequestId());
            return DeviceSendResult.fail("HTTP_BASE_URL_EMPTY");
        }
        String url = StrUtil.removeSuffix(iotProperties.getHttpBaseUrl(), "/") + "/command";
        try {
            HttpResponse response = HttpRequest.post(url)
                    .body(json)
                    .timeout(5000)
                    .execute();
            String body = response.body();
            if (response.isOk()) {
                return DeviceSendResult.ok(body);
            }
            log.warn("[send][HTTP 失败 status={} body={} requestId={}]",
                    response.getStatus(), body, command.getRequestId());
            return DeviceSendResult.fail(body);
        } catch (Exception ex) {
            log.error("[send][HTTP 异常 requestId={}]", command.getRequestId(), ex);
            return DeviceSendResult.fail(ex.getMessage());
        }
    }

}
