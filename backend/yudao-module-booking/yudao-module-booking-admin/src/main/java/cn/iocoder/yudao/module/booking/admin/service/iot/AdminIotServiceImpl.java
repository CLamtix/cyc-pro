package cn.iocoder.yudao.module.booking.admin.service.iot;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantDeviceCommandReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantDeviceCommandRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantDeviceCreateReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantDevicePageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantDeviceRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantIotCommandPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantIotCommandRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantRoomBindDeviceReqVO;
import cn.iocoder.yudao.module.booking.admin.dal.mysql.iot.AdminIotCommandMapper;
import cn.iocoder.yudao.module.booking.admin.dal.mysql.iot.AdminIotDeviceMapper;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.IotCommandDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.IotDeviceDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.RoomDeviceDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.iot.RoomDeviceMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomMapper;
import cn.iocoder.yudao.module.booking.enums.IotBindTypeEnum;
import cn.iocoder.yudao.module.booking.enums.IotCommandEnum;
import cn.iocoder.yudao.module.booking.enums.IotCommandStatusEnum;
import cn.iocoder.yudao.module.booking.enums.IotDeviceStatusEnum;
import cn.iocoder.yudao.module.booking.enums.IotGatewayTypeEnum;
import cn.iocoder.yudao.module.booking.enums.IotOnlineStatusEnum;
import cn.iocoder.yudao.module.booking.framework.iot.IotCommandExecutor;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.service.shop.ShopService;
import cn.iocoder.yudao.module.booking.util.BookingDateTimes;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.invalidParamException;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.IOT_DEVICE_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ROOM_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.SHOP_NOT_EXISTS;

/**
 * 管理端设备服务实现
 */
@Service
@Validated
@Slf4j
public class AdminIotServiceImpl implements AdminIotService {

    @Resource
    private AdminIotDeviceMapper iotDeviceMapper;
    @Resource
    private RoomDeviceMapper roomDeviceMapper;
    @Resource
    private AdminIotCommandMapper iotCommandMapper;
    @Resource
    private RoomMapper roomMapper;
    @Resource
    private IotCommandExecutor iotCommandExecutor;
    @Resource
    private ShopService shopService;
    @Resource
    private MerchantService merchantService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDevice(MerchantDeviceCreateReqVO reqVO) {
        // 1. 全局 SN 查重
        IotDeviceDO existing = TenantUtils.executeIgnore(() -> iotDeviceMapper.selectByDeviceSn(reqVO.getDeviceSn()));
        if (existing != null) {
            Long tenantId = TenantContextHolder.getTenantId();
            if (Objects.equals(existing.getTenantId(), tenantId)) {
                return existing.getId();
            }
            throw invalidParamException("设备序列号已存在");
        }
        // 2. 归属店铺：显式 shopId 或当前租户首商户首店
        ShopDO shop = resolveDeviceShop(reqVO.getShopId());
        // 3. 写入设备，默认在线便于 mock 开闸
        IotDeviceDO device = new IotDeviceDO();
        device.setMerchantId(shop.getMerchantId());
        device.setShopId(shop.getId());
        device.setDeviceSn(reqVO.getDeviceSn().trim());
        device.setDeviceName(reqVO.getDeviceName());
        device.setGatewayType(StrUtil.blankToDefault(reqVO.getGatewayType(), IotGatewayTypeEnum.HTTP.getType()));
        device.setOnlineStatus(IotOnlineStatusEnum.ONLINE.getStatus());
        device.setStatus(IotDeviceStatusEnum.ENABLE.getStatus());
        iotDeviceMapper.insert(device);
        return device.getId();
    }

    @Override
    public PageResult<MerchantDeviceRespVO> getDevicePage(MerchantDevicePageReqVO reqVO) {
        PageResult<IotDeviceDO> page = iotDeviceMapper.selectPage(reqVO);
        return new PageResult<>(toDeviceList(page.getList()), page.getTotal());
    }

    @Override
    public MerchantDeviceRespVO getDevice(Long id) {
        IotDeviceDO device = iotDeviceMapper.selectById(id);
        if (device == null) {
            throw exception(IOT_DEVICE_NOT_EXISTS);
        }
        return toDeviceResp(device, loadBoundRoomId(device.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindRoom(MerchantRoomBindDeviceReqVO reqVO) {
        // 1. 校验房间、设备属于当前租户
        RoomDO room = roomMapper.selectById(reqVO.getRoomId());
        if (room == null) {
            throw exception(ROOM_NOT_EXISTS);
        }
        IotDeviceDO device = iotDeviceMapper.selectById(reqVO.getDeviceId());
        if (device == null) {
            throw exception(IOT_DEVICE_NOT_EXISTS);
        }
        // 2. 已绑定同一对则幂等返回
        RoomDeviceDO same = roomDeviceMapper.selectByRoomAndDevice(reqVO.getRoomId(), reqVO.getDeviceId());
        if (same != null) {
            return;
        }
        // 3. 同房间已有电闸则替换
        RoomDeviceDO oldPower = roomDeviceMapper.selectPowerByRoomId(reqVO.getRoomId());
        if (oldPower != null) {
            roomDeviceMapper.deleteById(oldPower.getId());
        }
        RoomDeviceDO bind = new RoomDeviceDO();
        bind.setRoomId(reqVO.getRoomId());
        bind.setDeviceId(reqVO.getDeviceId());
        bind.setBindType(IotBindTypeEnum.POWER.getType());
        roomDeviceMapper.insert(bind);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MerchantDeviceCommandRespVO sendOpsCommand(MerchantDeviceCommandReqVO reqVO) {
        IotDeviceDO device = iotDeviceMapper.selectById(reqVO.getDeviceId());
        if (device == null) {
            throw exception(IOT_DEVICE_NOT_EXISTS);
        }
        IotCommandEnum commandEnum = parseCommand(reqVO.getCommand());
        List<RoomDeviceDO> binds = roomDeviceMapper.selectList(RoomDeviceDO::getDeviceId, device.getId());
        Long roomId = CollUtil.isNotEmpty(binds) ? binds.get(0).getRoomId() : null;
        IotCommandDO command = insertCommand(device.getId(), roomId, null, commandEnum.getCommand(), reqVO.getReason());
        dispatchAfterCommit(command.getId());
        MerchantDeviceCommandRespVO respVO = new MerchantDeviceCommandRespVO();
        respVO.setRequestId(command.getRequestId());
        respVO.setStatus(command.getStatus());
        return respVO;
    }

    @Override
    public PageResult<MerchantIotCommandRespVO> getCommandPage(MerchantIotCommandPageReqVO reqVO) {
        PageResult<IotCommandDO> page = iotCommandMapper.selectPage(reqVO);
        List<MerchantIotCommandRespVO> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(page.getList())) {
            for (IotCommandDO command : page.getList()) {
                list.add(toCommandResp(command));
            }
        }
        return new PageResult<>(list, page.getTotal());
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

    /**
     * 解析指令枚举
     *
     * @param command 指令
     * @return 枚举
     */
    private IotCommandEnum parseCommand(String command) {
        for (IotCommandEnum item : IotCommandEnum.values()) {
            if (item.getCommand().equals(command)) {
                return item;
            }
        }
        throw invalidParamException("不支持的指令");
    }

    /**
     * 解析设备归属店：显式 shopId 或当前租户首商户首店
     *
     * @param shopId 店铺编号，可空
     * @return 店铺
     */
    private ShopDO resolveDeviceShop(Long shopId) {
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        if (shopId != null) {
            ShopDO shop = shopService.getRequired(shopId);
            if (!Objects.equals(shop.getTenantId(), tenantId)) {
                throw exception(SHOP_NOT_EXISTS);
            }
            return shop;
        }
        var merchant = merchantService.getRequiredByTenantId(tenantId);
        ShopDO shop = shopService.getFirstByMerchantId(merchant.getId());
        if (shop == null) {
            throw exception(SHOP_NOT_EXISTS);
        }
        return shop;
    }

    /**
     * 设备绑定的房间（取第一条）
     *
     * @param deviceId 设备
     * @return 房间编号
     */
    private Long loadBoundRoomId(Long deviceId) {
        List<RoomDeviceDO> binds = roomDeviceMapper.selectList(RoomDeviceDO::getDeviceId, deviceId);
        return CollUtil.isNotEmpty(binds) ? binds.get(0).getRoomId() : null;
    }

    private List<MerchantDeviceRespVO> toDeviceList(List<IotDeviceDO> devices) {
        if (CollUtil.isEmpty(devices)) {
            return Collections.emptyList();
        }
        List<MerchantDeviceRespVO> list = new ArrayList<>(devices.size());
        for (IotDeviceDO device : devices) {
            list.add(toDeviceResp(device, loadBoundRoomId(device.getId())));
        }
        return list;
    }

    private MerchantDeviceRespVO toDeviceResp(IotDeviceDO device, Long roomId) {
        MerchantDeviceRespVO respVO = new MerchantDeviceRespVO();
        respVO.setId(device.getId());
        respVO.setDeviceSn(device.getDeviceSn());
        respVO.setDeviceName(device.getDeviceName());
        respVO.setGatewayType(device.getGatewayType());
        respVO.setOnlineStatus(device.getOnlineStatus());
        respVO.setLastHeartbeatAt(BookingDateTimes.format(device.getLastHeartbeatAt()));
        respVO.setStatus(device.getStatus());
        respVO.setRoomId(roomId);
        respVO.setCreateTime(BookingDateTimes.format(device.getCreateTime()));
        return respVO;
    }

    private MerchantIotCommandRespVO toCommandResp(IotCommandDO command) {
        MerchantIotCommandRespVO respVO = new MerchantIotCommandRespVO();
        respVO.setId(command.getId());
        respVO.setDeviceId(command.getDeviceId());
        respVO.setRoomId(command.getRoomId());
        respVO.setOrderId(command.getOrderId());
        respVO.setCommand(command.getCommand());
        respVO.setRequestId(command.getRequestId());
        respVO.setStatus(command.getStatus());
        respVO.setRetryCount(command.getRetryCount());
        respVO.setFinishedAt(BookingDateTimes.format(command.getFinishedAt()));
        respVO.setCreateTime(BookingDateTimes.format(command.getCreateTime()));
        return respVO;
    }

}
