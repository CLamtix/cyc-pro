package cn.iocoder.yudao.module.booking.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.PaymentDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.mysql.order.OrderMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.order.PaymentMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomBusyMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomMapper;
import cn.iocoder.yudao.module.booking.enums.OrderPayStatusEnum;
import cn.iocoder.yudao.module.booking.enums.OrderPowerStatusEnum;
import cn.iocoder.yudao.module.booking.enums.OrderStatusEnum;
import cn.iocoder.yudao.module.booking.enums.PaymentStatusEnum;
import cn.iocoder.yudao.module.booking.enums.RoomBusyStatusEnum;
import cn.iocoder.yudao.module.booking.event.OrderCancelledEvent;
import cn.iocoder.yudao.module.booking.event.OrderEndedEvent;
import cn.iocoder.yudao.module.booking.event.OrderPaidEvent;
import cn.iocoder.yudao.module.booking.event.OrderStartedEvent;
import cn.iocoder.yudao.module.booking.service.iot.IotService;
import cn.iocoder.yudao.module.booking.service.point.PointService;
import cn.iocoder.yudao.module.booking.service.room.RoomLockService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_POWER_ON_TOO_EARLY;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_STATUS_NOT_ALLOWED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_USAGE_ENDED;

/**
 * 订单状态机：支付确认、超时关单、开闸关闸
 */
@Service
@Validated
@Slf4j
public class OrderServiceImpl implements OrderService {

    @Resource
    private OrderMapper orderMapper;
    @Resource
    private PaymentMapper paymentMapper;
    @Resource
    private RoomMapper roomMapper;
    @Resource
    private RoomBusyMapper roomBusyMapper;
    @Resource
    private RoomLockService roomLockService;
    @Resource
    private IotService iotService;
    @Resource
    private PointService pointService;
    @Resource
    private ApplicationEventPublisher eventPublisher;

    @Override
    public OrderDO getRequired(Long id) {
        OrderDO order = orderMapper.selectById(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        return order;
    }

    @Override
    public OrderDO loadAcrossTenant(Long orderId) {
        OrderDO order = TenantUtils.executeIgnore(() -> orderMapper.selectById(orderId));
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeTimeout(Long id) {
        OrderDO order = TenantUtils.executeIgnore(() -> orderMapper.selectById(id));
        if (order == null) {
            return;
        }
        TenantUtils.execute(order.getTenantId(), () ->
                releaseCreated(id, OrderStatusEnum.CLOSED.getStatus(), "TIMEOUT"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmPaid(Long orderId) {
        OrderDO order = orderMapper.selectById(orderId);
        if (order == null) {
            order = TenantUtils.executeIgnore(() -> orderMapper.selectById(orderId));
        }
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        TenantUtils.execute(order.getTenantId(), () -> confirmPaidCurrent(orderId));
    }

    @Override
    public void confirmPaidCurrent(Long orderId) {
        OrderDO order = orderMapper.selectById(orderId);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        if (OrderStatusEnum.PAID.getStatus().equals(order.getStatus())) {
            return;
        }
        if (!OrderStatusEnum.CREATED.getStatus().equals(order.getStatus())) {
            throw exception(ORDER_STATUS_NOT_ALLOWED);
        }
        OrderDO update = new OrderDO();
        update.setId(order.getId());
        update.setStatus(OrderStatusEnum.PAID.getStatus());
        update.setPayStatus(OrderPayStatusEnum.PAID.getStatus());
        update.setPaidAt(LocalDateTime.now());
        orderMapper.updateById(update);
        roomBusyMapper.updateStatusByOrderId(order.getId(), RoomBusyStatusEnum.CONFIRMED.getStatus());
        pointService.confirmDeduct(order.getId());
        eventPublisher.publishEvent(new OrderPaidEvent(this, order.getId(), order.getTenantId(), order.getUserId()));
    }

    @Override
    public void releaseCreated(Long orderId, String status, String reason) {
        OrderDO order = orderMapper.selectById(orderId);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        if (!OrderStatusEnum.CREATED.getStatus().equals(order.getStatus())) {
            if (OrderStatusEnum.CANCELLED.getStatus().equals(order.getStatus())
                    || OrderStatusEnum.CLOSED.getStatus().equals(order.getStatus())) {
                return;
            }
            throw exception(ORDER_STATUS_NOT_ALLOWED);
        }
        roomLockService.execute(order.getRoomId(), () -> {
            OrderDO latest = orderMapper.selectById(orderId);
            if (latest == null || !OrderStatusEnum.CREATED.getStatus().equals(latest.getStatus())) {
                return;
            }
            OrderDO update = new OrderDO();
            update.setId(orderId);
            update.setStatus(status);
            update.setCancelAt(LocalDateTime.now());
            update.setCancelReason(reason);
            orderMapper.updateById(update);
            roomBusyMapper.updateStatusByOrderId(orderId, RoomBusyStatusEnum.RELEASED.getStatus());
            pointService.rollbackDeduct(orderId);
            PaymentDO payment = paymentMapper.selectByOrderId(orderId);
            if (payment != null && PaymentStatusEnum.INIT.getStatus().equals(payment.getStatus())) {
                PaymentDO payUpdate = new PaymentDO();
                payUpdate.setId(payment.getId());
                payUpdate.setStatus(PaymentStatusEnum.CLOSED.getStatus());
                paymentMapper.updateById(payUpdate);
            }
            eventPublisher.publishEvent(new OrderCancelledEvent(this, orderId, latest.getTenantId(), status));
        });
    }

    @Override
    public void startUse(Long orderId, boolean checkWindow) {
        // 1. 加载最新订单
        OrderDO order = orderMapper.selectById(orderId);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        // 2. 校验可使用时段
        if (checkWindow) {
            assertPowerWindow(order);
        }
        // 3. 仅 PAID / IN_USE 可开闸
        if (!OrderStatusEnum.PAID.getStatus().equals(order.getStatus())
                && !OrderStatusEnum.IN_USE.getStatus().equals(order.getStatus())) {
            throw exception(ORDER_STATUS_NOT_ALLOWED);
        }
        boolean firstStart = OrderStatusEnum.PAID.getStatus().equals(order.getStatus());
        if (firstStart) {
            OrderDO update = new OrderDO();
            update.setId(orderId);
            update.setStatus(OrderStatusEnum.IN_USE.getStatus());
            update.setStartUseAt(LocalDateTime.now());
            orderMapper.updateById(update);
            order.setStatus(OrderStatusEnum.IN_USE.getStatus());
        }
        // 4. 写 command 并异步 SENT
        iotService.powerOn(order);
        if (firstStart) {
            eventPublisher.publishEvent(new OrderStartedEvent(this, order.getId(), order.getTenantId(), order.getUserId()));
        }
    }

    @Override
    public void finishUse(Long orderId) {
        // 1. 加载最新订单
        OrderDO order = orderMapper.selectById(orderId);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        if (OrderStatusEnum.COMPLETED.getStatus().equals(order.getStatus())) {
            return;
        }
        if (!OrderStatusEnum.PAID.getStatus().equals(order.getStatus())
                && !OrderStatusEnum.IN_USE.getStatus().equals(order.getStatus())) {
            throw exception(ORDER_STATUS_NOT_ALLOWED);
        }
        // 2. 关闸
        iotService.powerOff(order);
        // 3. 完成并释库存
        OrderDO update = new OrderDO();
        update.setId(orderId);
        update.setStatus(OrderStatusEnum.COMPLETED.getStatus());
        update.setEndUseAt(LocalDateTime.now());
        if (!OrderPowerStatusEnum.ON.getStatus().equals(order.getPowerStatus())) {
            update.setPowerStatus(OrderPowerStatusEnum.OFF.getStatus());
        }
        orderMapper.updateById(update);
        roomBusyMapper.updateStatusByOrderId(orderId, RoomBusyStatusEnum.RELEASED.getStatus());
        eventPublisher.publishEvent(new OrderEndedEvent(this, order.getId(), order.getTenantId(), order.getUserId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoPowerOn(Long orderId) {
        OrderDO order = loadAcrossTenant(orderId);
        TenantUtils.execute(order.getTenantId(), () ->
                roomLockService.execute(order.getRoomId(), () -> startUse(orderId, false)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoComplete(Long orderId) {
        OrderDO order = loadAcrossTenant(orderId);
        TenantUtils.execute(order.getTenantId(), () ->
                roomLockService.execute(order.getRoomId(), () -> finishUse(orderId)));
    }

    @Override
    public String loadRoomName(Long roomId) {
        RoomDO room = TenantUtils.executeIgnore(() -> roomMapper.selectById(roomId));
        return room != null ? room.getName() : null;
    }

    @Override
    public Map<Long, String> loadRoomNames(List<OrderDO> orders) {
        if (CollUtil.isEmpty(orders)) {
            return Collections.emptyMap();
        }
        Set<Long> roomIds = orders.stream().map(OrderDO::getRoomId).collect(Collectors.toSet());
        List<RoomDO> rooms = TenantUtils.executeIgnore(() -> roomMapper.selectList(RoomDO::getId, roomIds));
        Map<Long, String> map = new HashMap<>();
        if (CollUtil.isEmpty(rooms)) {
            return map;
        }
        for (RoomDO room : rooms) {
            map.put(room.getId(), room.getName());
        }
        return map;
    }

    /**
     * 仅有效时段可通电：now &lt; startAt → 22005；now &gt; endAt → 22006
     *
     * @param order 订单
     */
    private void assertPowerWindow(OrderDO order) {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(order.getStartAt())) {
            throw exception(ORDER_POWER_ON_TOO_EARLY);
        }
        if (now.isAfter(order.getEndAt())) {
            throw exception(ORDER_USAGE_ENDED);
        }
    }

}
