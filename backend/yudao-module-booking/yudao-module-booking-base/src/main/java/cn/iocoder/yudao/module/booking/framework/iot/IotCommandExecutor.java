package cn.iocoder.yudao.module.booking.framework.iot;

import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.IotCommandDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.IotDeviceDO;
import cn.iocoder.yudao.module.booking.dal.mysql.iot.IotCommandMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.iot.IotDeviceMapper;
import cn.iocoder.yudao.module.booking.enums.IotCommandStatusEnum;
import cn.iocoder.yudao.module.booking.framework.config.BookingIotProperties;
import cn.iocoder.yudao.module.booking.service.iot.DeviceGateway;
import cn.iocoder.yudao.module.booking.service.iot.IotService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 异步下发物联网指令：写库后调用 DeviceGateway，更新 SENT / ACK_FAIL
 */
@Component
@Slf4j
public class IotCommandExecutor {

    @Resource
    private IotCommandMapper iotCommandMapper;
    @Resource
    private IotDeviceMapper iotDeviceMapper;
    @Resource
    private DeviceGateway deviceGateway;
    @Resource
    private BookingIotProperties iotProperties;
    @Resource
    @Lazy
    private IotService iotService;

    /**
     * 异步下发
     *
     * @param commandId 指令编号
     */
    @Async
    public void executeAsync(Long commandId) {
        execute(commandId);
    }

    /**
     * 同步下发（Job 重试使用）
     *
     * @param commandId 指令编号
     */
    public void execute(Long commandId) {
        IotCommandDO command = TenantUtils.executeIgnore(() -> iotCommandMapper.selectById(commandId));
        if (command == null) {
            log.warn("[execute][指令不存在 commandId={}]", commandId);
            return;
        }
        TenantUtils.execute(command.getTenantId(), () -> doExecute(commandId));
    }

    /**
     * 在租户上下文中下发
     *
     * @param commandId 指令编号
     */
    private void doExecute(Long commandId) {
        // 1. 加载指令，终态直接跳过
        IotCommandDO command = iotCommandMapper.selectById(commandId);
        if (command == null) {
            return;
        }
        if (IotCommandStatusEnum.ACK_OK.getStatus().equals(command.getStatus())) {
            return;
        }
        // 2. 失败重试时累加 retry_count
        if (IotCommandStatusEnum.ACK_FAIL.getStatus().equals(command.getStatus())
                || IotCommandStatusEnum.TIMEOUT.getStatus().equals(command.getStatus())) {
            int next = (command.getRetryCount() == null ? 0 : command.getRetryCount()) + 1;
            if (next > iotProperties.getMaxRetry()) {
                log.warn("[execute][超过重试上限 commandId={} retry={}]", commandId, next);
                return;
            }
            IotCommandDO retryUpdate = new IotCommandDO();
            retryUpdate.setId(commandId);
            retryUpdate.setRetryCount(next);
            retryUpdate.setStatus(IotCommandStatusEnum.PENDING.getStatus());
            retryUpdate.setFinishedAt(null);
            iotCommandMapper.updateById(retryUpdate);
            command.setRetryCount(next);
            command.setStatus(IotCommandStatusEnum.PENDING.getStatus());
        }
        // 3. 加载设备并调用网关
        IotDeviceDO device = iotDeviceMapper.selectById(command.getDeviceId());
        if (device == null) {
            markFail(commandId, "DEVICE_NOT_EXISTS");
            return;
        }
        DeviceGateway.DeviceSendResult result = deviceGateway.send(command, device);
        if (!result.isSuccess()) {
            markFail(commandId, result.getResponsePayload());
            return;
        }
        // 4. 更新 SENT
        IotCommandDO sent = new IotCommandDO();
        sent.setId(commandId);
        sent.setStatus(IotCommandStatusEnum.SENT.getStatus());
        sent.setResponsePayload(result.getResponsePayload());
        iotCommandMapper.updateById(sent);
        log.info("[execute][已下发 commandId={} requestId={}]", commandId, command.getRequestId());
        // 5. mock 自动回执
        if (iotProperties.isMock() && iotProperties.isMockAutoAck()) {
            iotService.onAck(command.getRequestId(), true, "MOCK_ACK_OK");
        }
    }

    /**
     * 标记 ACK_FAIL
     *
     * @param commandId 指令
     * @param payload   原因
     */
    private void markFail(Long commandId, String payload) {
        IotCommandDO update = new IotCommandDO();
        update.setId(commandId);
        update.setStatus(IotCommandStatusEnum.ACK_FAIL.getStatus());
        update.setResponsePayload(payload);
        update.setFinishedAt(LocalDateTime.now());
        iotCommandMapper.updateById(update);
        log.warn("[execute][下发失败 commandId={} payload={}]", commandId, payload);
    }

}
