package cn.iocoder.yudao.module.booking.service.iot;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.IotCommandDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.IotDeviceDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.RoomDeviceDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.booking.dal.mysql.iot.IotCommandMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.iot.IotDeviceMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.iot.RoomDeviceMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.order.OrderMapper;
import cn.iocoder.yudao.module.booking.enums.IotCommandEnum;
import cn.iocoder.yudao.module.booking.enums.IotCommandStatusEnum;
import cn.iocoder.yudao.module.booking.enums.IotOnlineStatusEnum;
import cn.iocoder.yudao.module.booking.enums.OrderPowerStatusEnum;
import cn.iocoder.yudao.module.booking.framework.iot.IotCommandExecutor;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.IOT_DEVICE_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.IOT_DEVICE_OFFLINE;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.IOT_ROOM_NO_DEVICE;

/**
 * 物联网服务实现
 */
@Service
@Validated
@Slf4j
public class IotServiceImpl implements IotService {

    @Resource
    private IotDeviceMapper iotDeviceMapper;
    @Resource
    private RoomDeviceMapper roomDeviceMapper;
    @Resource
    private IotCommandMapper iotCommandMapper;
    @Resource
    private OrderMapper orderMapper;
    @Resource
    private IotCommandExecutor iotCommandExecutor;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void powerOn(OrderDO order) {
        // 1. 查房间电闸
        IotDeviceDO device = requirePowerDevice(order.getRoomId(), true);
        // 2. 已有在途开闸指令则不重复写
        IotCommandDO inFlight = iotCommandMapper.selectInFlight(order.getId(), IotCommandEnum.POWER_ON.getCommand());
        if (inFlight != null) {
            log.info("[powerOn][已有在途指令 orderId={} commandId={}]", order.getId(), inFlight.getId());
            return;
        }
        // 3. 写 PENDING 并异步下发
        IotCommandDO command = insertCommand(device.getId(), order.getRoomId(), order.getId(),
                IotCommandEnum.POWER_ON.getCommand(), null);
        dispatchAfterCommit(command.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void powerOff(OrderDO order) {
        RoomDeviceDO bind = roomDeviceMapper.selectPowerByRoomId(order.getRoomId());
        if (bind == null) {
            log.info("[powerOff][房间未绑定电闸，跳过 orderId={} roomId={}]", order.getId(), order.getRoomId());
            return;
        }
        IotDeviceDO device = iotDeviceMapper.selectById(bind.getDeviceId());
        if (device == null) {
            log.warn("[powerOff][设备不存在 deviceId={}]", bind.getDeviceId());
            return;
        }
        IotCommandDO inFlight = iotCommandMapper.selectInFlight(order.getId(), IotCommandEnum.POWER_OFF.getCommand());
        if (inFlight != null) {
            return;
        }
        IotCommandDO command = insertCommand(device.getId(), order.getRoomId(), order.getId(),
                IotCommandEnum.POWER_OFF.getCommand(), null);
        dispatchAfterCommit(command.getId());
    }

    @Override
    @TenantIgnore
    public void onAck(String requestId, boolean ok, String payload) {
        IotCommandDO command = iotCommandMapper.selectByRequestId(requestId);
        if (command == null) {
            log.warn("[onAck][未知 requestId={}]", requestId);
            return;
        }
        TenantUtils.execute(command.getTenantId(), () -> doAck(command.getId(), ok, payload));
    }

    /**
     * 在租户上下文中更新回执
     *
     * @param commandId 指令
     * @param ok        成功
     * @param payload   载荷
     */
    private void doAck(Long commandId, boolean ok, String payload) {
        IotCommandDO command = iotCommandMapper.selectById(commandId);
        if (command == null) {
            return;
        }
        if (IotCommandStatusEnum.ACK_OK.getStatus().equals(command.getStatus())) {
            return;
        }
        IotCommandDO update = new IotCommandDO();
        update.setId(commandId);
        update.setStatus(ok ? IotCommandStatusEnum.ACK_OK.getStatus() : IotCommandStatusEnum.ACK_FAIL.getStatus());
        update.setResponsePayload(payload);
        update.setFinishedAt(LocalDateTime.now());
        iotCommandMapper.updateById(update);
        if (!ok || command.getOrderId() == null) {
            return;
        }
        // 同步订单电闸状态
        OrderDO orderUpdate = new OrderDO();
        orderUpdate.setId(command.getOrderId());
        if (IotCommandEnum.POWER_ON.getCommand().equals(command.getCommand())) {
            orderUpdate.setPowerStatus(OrderPowerStatusEnum.ON.getStatus());
            orderMapper.updateById(orderUpdate);
        } else if (IotCommandEnum.POWER_OFF.getCommand().equals(command.getCommand())) {
            orderUpdate.setPowerStatus(OrderPowerStatusEnum.OFF.getStatus());
            orderMapper.updateById(orderUpdate);
        }
    }

    /**
     * 查找房间电闸；requireOnline 时离线抛 26002
     *
     * @param roomId        房间
     * @param requireOnline 是否要求在线
     * @return 设备
     */
    private IotDeviceDO requirePowerDevice(Long roomId, boolean requireOnline) {
        RoomDeviceDO bind = roomDeviceMapper.selectPowerByRoomId(roomId);
        if (bind == null) {
            throw exception(IOT_ROOM_NO_DEVICE);
        }
        IotDeviceDO device = iotDeviceMapper.selectById(bind.getDeviceId());
        if (device == null) {
            throw exception(IOT_DEVICE_NOT_EXISTS);
        }
        if (requireOnline && IotOnlineStatusEnum.OFFLINE.getStatus().equals(device.getOnlineStatus())) {
            throw exception(IOT_DEVICE_OFFLINE);
        }
        return device;
    }

    /**
     * 写入 PENDING 指令
     *
     * @param deviceId 设备
     * @param roomId   房间
     * @param orderId  订单，可空
     * @param command  指令
     * @param reason   原因，可空
     * @return 指令
     */
    private IotCommandDO insertCommand(Long deviceId, Long roomId, Long orderId, String command, String reason) {
        String requestId = IdUtil.fastSimpleUUID();
        Map<String, Object> payload = new HashMap<>();
        payload.put("requestId", requestId);
        payload.put("command", command);
        payload.put("orderId", orderId);
        payload.put("roomId", roomId);
        if (StrUtil.isNotBlank(reason)) {
            payload.put("reason", reason);
        }
        IotCommandDO row = new IotCommandDO();
        row.setDeviceId(deviceId);
        row.setRoomId(roomId);
        row.setOrderId(orderId);
        row.setCommand(command);
        row.setRequestId(requestId);
        row.setStatus(IotCommandStatusEnum.PENDING.getStatus());
        row.setRequestPayload(JsonUtils.toJsonString(payload));
        row.setRetryCount(0);
        iotCommandMapper.insert(row);
        return row;
    }

    /**
     * 事务提交后再异步下发，避免读到未提交行
     *
     * @param commandId 指令编号
     */
    private void dispatchAfterCommit(Long commandId) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    iotCommandExecutor.executeAsync(commandId);
                }
            });
        } else {
            iotCommandExecutor.executeAsync(commandId);
        }
    }

}
