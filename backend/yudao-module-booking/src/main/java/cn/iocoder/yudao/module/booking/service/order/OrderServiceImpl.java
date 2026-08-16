package cn.iocoder.yudao.module.booking.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantOrderPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantOrderRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsOrderPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsOrderRespVO;
import cn.iocoder.yudao.module.booking.controller.app.order.vo.AppOrderCancelReqVO;
import cn.iocoder.yudao.module.booking.controller.app.order.vo.AppOrderCreateReqVO;
import cn.iocoder.yudao.module.booking.controller.app.order.vo.AppOrderCreateRespVO;
import cn.iocoder.yudao.module.booking.controller.app.order.vo.AppOrderPageReqVO;
import cn.iocoder.yudao.module.booking.controller.app.order.vo.AppOrderRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.PaymentDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomBusyDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.order.OrderMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.order.PaymentMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomBusyMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomMapper;
import cn.iocoder.yudao.module.booking.dal.redis.RedisKeyConstants;
import cn.iocoder.yudao.module.booking.enums.OrderPayStatusEnum;
import cn.iocoder.yudao.module.booking.enums.OrderPowerStatusEnum;
import cn.iocoder.yudao.module.booking.enums.OrderStatusEnum;
import cn.iocoder.yudao.module.booking.enums.PaymentStatusEnum;
import cn.iocoder.yudao.module.booking.enums.RoomBusyStatusEnum;
import cn.iocoder.yudao.module.booking.enums.RoomStatusEnum;
import cn.iocoder.yudao.module.booking.event.OrderCancelledEvent;
import cn.iocoder.yudao.module.booking.event.OrderEndedEvent;
import cn.iocoder.yudao.module.booking.event.OrderPaidEvent;
import cn.iocoder.yudao.module.booking.event.OrderStartedEvent;
import cn.iocoder.yudao.module.booking.framework.config.BookingOrderProperties;
import cn.iocoder.yudao.module.booking.framework.scope.StaffScopeService;
import cn.iocoder.yudao.module.booking.service.idempotent.IdempotentService;
import cn.iocoder.yudao.module.booking.service.iot.IotService;
import cn.iocoder.yudao.module.booking.service.member.BookingMemberService;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.service.point.PointService;
import cn.iocoder.yudao.module.booking.service.room.RoomLockService;
import cn.iocoder.yudao.module.booking.service.shop.ShopService;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import cn.iocoder.yudao.module.booking.util.BookingDateTimes;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
import cn.iocoder.yudao.module.system.dal.mysql.tenant.TenantMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_NOT_OWNER;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_POWER_ON_TOO_EARLY;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_STATUS_NOT_ALLOWED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_USAGE_ENDED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ROOM_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ROOM_NOT_ON_SALE;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.SLOT_NOT_AVAILABLE;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.TENANT_NOT_EXISTS;

/**
 * 订单服务：创建、取消、超时关单、开闸/关闸
 */
@Service
@Validated
@Slf4j
public class OrderServiceImpl implements OrderService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.BASIC_ISO_DATE;
    private static final int IDEMPOTENT_HOURS = 24;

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
    private OrderPriceCalculator orderPriceCalculator;
    @Resource
    private BookingTenantService bookingTenantService;
    @Resource
    private MerchantService merchantService;
    @Resource
    private ShopService shopService;
    @Resource
    private TenantMapper tenantMapper;
    @Resource
    private BookingOrderProperties bookingOrderProperties;
    @Resource
    private IdempotentService idempotentService;
    @Resource
    private IotService iotService;
    @Resource
    private BookingMemberService bookingMemberService;
    @Resource
    private PointService pointService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private ApplicationEventPublisher eventPublisher;
    @Resource
    private StaffScopeService staffScopeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppOrderCreateRespVO create(AppOrderCreateReqVO reqVO, String idempotencyKey) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        String cacheKey = buildIdemKey(userId, idempotencyKey);
        AppOrderCreateRespVO cached = idempotentService.getIfPresent(cacheKey, AppOrderCreateRespVO.class);
        if (cached != null) {
            return cached;
        }
        // 1. 入口码 → 店铺并校验可对外
        String entryCode = StrUtil.blankToDefault(reqVO.getShopCode(), reqVO.getTenantCode());
        ShopDO shop = bookingTenantService.resolveShopByEntryCode(entryCode);
        if (shop == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        shopService.validateShopAvailable(shop);
        MerchantDO merchant = merchantService.getRequired(shop.getMerchantId());
        LocalDateTime startAt = BookingDateTimes.parse(reqVO.getStartAt());
        LocalDateTime endAt = BookingDateTimes.parse(reqVO.getEndAt());
        if (startAt == null || endAt == null || !endAt.isAfter(startAt) || !startAt.isAfter(LocalDateTime.now())) {
            throw exception(SLOT_NOT_AVAILABLE);
        }
        AppOrderCreateRespVO[] holder = new AppOrderCreateRespVO[1];
        TenantUtils.execute(shop.getTenantId(), () ->
                holder[0] = roomLockService.execute(reqVO.getRoomId(),
                        () -> doCreateLocked(reqVO, merchant, shop, userId, startAt, endAt)));
        idempotentService.save(cacheKey, holder[0], IDEMPOTENT_HOURS);
        return holder[0];
    }

    @Override
    @TenantIgnore
    public AppOrderRespVO getAppOrder(Long id) {
        OrderDO order = orderMapper.selectById(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        assertOwner(order);
        return toAppResp(order, loadRoomName(order.getRoomId()));
    }

    @Override
    @TenantIgnore
    public PageResult<AppOrderRespVO> getAppOrderPage(AppOrderPageReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        Long tenantId = null;
        String entryCode = StrUtil.blankToDefault(reqVO.getShopCode(), reqVO.getTenantCode());
        if (StrUtil.isNotBlank(entryCode)) {
            ShopDO shop = bookingTenantService.resolveShopByEntryCode(entryCode);
            if (shop != null) {
                tenantId = shop.getTenantId();
            }
        }
        PageResult<OrderDO> page = orderMapper.selectPageByUser(reqVO, userId, tenantId, reqVO.getStatus());
        return new PageResult<>(toAppList(page.getList()), page.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(AppOrderCancelReqVO reqVO) {
        OrderDO order = TenantUtils.executeIgnore(() -> orderMapper.selectById(reqVO.getId()));
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        assertOwner(order);
        TenantUtils.execute(order.getTenantId(), () ->
                releaseCreated(order.getId(), OrderStatusEnum.CANCELLED.getStatus(),
                        StrUtil.blankToDefault(reqVO.getReason(), "USER_CANCEL")));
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
        TenantUtils.execute(order.getTenantId(), () -> doConfirmPaid(orderId));
    }

    @Override
    public PageResult<MerchantOrderRespVO> getMerchantOrderPage(MerchantOrderPageReqVO reqVO) {
        Long[] filter = staffScopeService.applyFilter(reqVO.getMerchantId(), reqVO.getShopId());
        PageResult<OrderDO> page = orderMapper.selectMerchantPage(reqVO, filter[0], filter[1],
                reqVO.getStatus(), reqVO.getRoomId(), reqVO.getOrderNo());
        return new PageResult<>(toMerchantList(page.getList()), page.getTotal());
    }

    @Override
    public MerchantOrderRespVO getMerchantOrder(Long id) {
        OrderDO order = getRequired(id);
        staffScopeService.assertShopAccessible(order.getMerchantId(), order.getShopId());
        return toMerchantResp(order, loadRoomName(order.getRoomId()));
    }

    @Override
    public PageResult<OpsOrderRespVO> getOpsOrderPage(OpsOrderPageReqVO reqVO) {
        // 1. 忽略租户隔离查订单
        PageResult<OrderDO> page = TenantUtils.executeIgnore(() -> orderMapper.selectOpsPage(reqVO,
                reqVO.getTenantId(), reqVO.getStatus(), reqVO.getOrderNo()));
        return new PageResult<>(toOpsList(page.getList()), page.getTotal());
    }

    @Override
    public OpsOrderRespVO getOpsOrder(Long id) {
        // 1. 跨租户加载
        OrderDO order = TenantUtils.executeIgnore(() -> orderMapper.selectById(id));
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        return toOpsResp(order, loadRoomName(order.getRoomId()), loadTenant(order.getTenantId()),
                merchantService.getByTenantId(order.getTenantId()));
    }

    @Override
    public OrderDO getRequired(Long id) {
        OrderDO order = orderMapper.selectById(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void start(Long orderId) {
        OrderDO order = loadAcrossTenant(orderId);
        assertOwner(order);
        TenantUtils.execute(order.getTenantId(), () ->
                roomLockService.execute(order.getRoomId(), () -> doStart(orderId, true)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finish(Long orderId) {
        OrderDO order = loadAcrossTenant(orderId);
        assertOwner(order);
        TenantUtils.execute(order.getTenantId(), () ->
                roomLockService.execute(order.getRoomId(), () -> {
                    OrderDO latest = orderMapper.selectById(orderId);
                    if (latest == null) {
                        throw exception(ORDER_NOT_EXISTS);
                    }
                    if (!OrderStatusEnum.IN_USE.getStatus().equals(latest.getStatus())) {
                        throw exception(ORDER_STATUS_NOT_ALLOWED);
                    }
                    doFinish(orderId);
                }));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void merchantPowerOn(Long orderId, String reason) {
        OrderDO order = getRequired(orderId);
        staffScopeService.assertShopAccessible(order.getMerchantId(), order.getShopId());
        log.info("[merchantPowerOn][orderId={} reason={}]", orderId, reason);
        roomLockService.execute(order.getRoomId(), () -> doStart(orderId, true));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void merchantPowerOff(Long orderId, String reason) {
        OrderDO order = getRequired(orderId);
        staffScopeService.assertShopAccessible(order.getMerchantId(), order.getShopId());
        log.info("[merchantPowerOff][orderId={} reason={}]", orderId, reason);
        roomLockService.execute(order.getRoomId(), () -> {
            OrderDO latest = orderMapper.selectById(orderId);
            if (latest == null) {
                throw exception(ORDER_NOT_EXISTS);
            }
            if (!OrderStatusEnum.IN_USE.getStatus().equals(latest.getStatus())
                    && !OrderPowerStatusEnum.ON.getStatus().equals(latest.getPowerStatus())) {
                throw exception(ORDER_STATUS_NOT_ALLOWED);
            }
            iotService.powerOff(latest);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoPowerOn(Long orderId) {
        OrderDO order = loadAcrossTenant(orderId);
        TenantUtils.execute(order.getTenantId(), () ->
                roomLockService.execute(order.getRoomId(), () -> doStart(orderId, false)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoComplete(Long orderId) {
        OrderDO order = loadAcrossTenant(orderId);
        TenantUtils.execute(order.getTenantId(), () ->
                roomLockService.execute(order.getRoomId(), () -> doFinish(orderId)));
    }

    /**
     * 开闸：校验时段与状态，PAID → IN_USE，写指令
     *
     * @param orderId     订单
     * @param checkWindow 是否校验 [startAt, endAt]
     */
    private void doStart(Long orderId, boolean checkWindow) {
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

    /**
     * 关闸并完成订单
     *
     * @param orderId 订单
     */
    private void doFinish(Long orderId) {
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

    /**
     * 跨租户加载订单
     *
     * @param orderId 订单编号
     * @return 订单
     */
    private OrderDO loadAcrossTenant(Long orderId) {
        OrderDO order = TenantUtils.executeIgnore(() -> orderMapper.selectById(orderId));
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        return order;
    }

    /**
     * 持锁创建：冲突检测 + 算价 + 写单 + HOLD
     *
     * @param reqVO    请求
     * @param merchant 商户
     * @param shop     店铺
     * @param userId   用户
     * @param startAt  开始
     * @param endAt    结束
     * @return 创建结果
     */
    private AppOrderCreateRespVO doCreateLocked(AppOrderCreateReqVO reqVO, MerchantDO merchant, ShopDO shop,
                                                Long userId, LocalDateTime startAt, LocalDateTime endAt) {
        // 2. Redis 锁 room:{roomId}（调用方已加锁）
        RoomDO room = roomMapper.selectById(reqVO.getRoomId());
        if (room == null || !Objects.equals(room.getShopId(), shop.getId())) {
            throw exception(ROOM_NOT_EXISTS);
        }
        if (!RoomStatusEnum.ON_SHELF.getStatus().equals(room.getStatus())) {
            throw exception(ROOM_NOT_ON_SALE);
        }
        // 3. 冲突检测 + 算价
        if (CollUtil.isNotEmpty(roomBusyMapper.selectOverlap(room.getId(), startAt, endAt))) {
            throw exception(SLOT_NOT_AVAILABLE);
        }
        // 3.1 静默开会员（按商户）+ 会员折扣算价
        String entryCode = StrUtil.blankToDefault(reqVO.getShopCode(), reqVO.getTenantCode());
        bookingMemberService.ensureMember(entryCode, userId);
        OrderPriceCalculator.PriceResult price = orderPriceCalculator.calculate(
                room.getId(), startAt, endAt, userId, merchant.getId());
        // 3.2 积分抵扣预览（按商户账户）
        PointService.DeductPreview deduct = pointService.previewDeduct(
                merchant.getId(), userId, price.getPayAmountFen(), reqVO.getPointDeduct());
        price.setPointDeductFen(deduct.getDeductFen());
        price.setPayAmountFen(price.getPayAmountFen() - deduct.getDeductFen());
        LocalDateTime payExpireAt = LocalDateTime.now().plusMinutes(bookingOrderProperties.getPayExpireMinutes());
        // 4. 写 order(CREATED) 与 pay_expire_at
        OrderDO order = new OrderDO();
        order.setOrderNo(nextOrderNo());
        order.setMerchantId(merchant.getId());
        order.setShopId(shop.getId());
        order.setUserId(userId);
        order.setRoomId(room.getId());
        order.setStartAt(startAt);
        order.setEndAt(endAt);
        order.setAmountFen(price.getAmountFen());
        order.setDiscountFen(price.getDiscountFen());
        order.setPointDeductFen(price.getPointDeductFen());
        order.setPayAmountFen(price.getPayAmountFen());
        order.setDepositFen(price.getDepositFen());
        order.setStatus(OrderStatusEnum.CREATED.getStatus());
        order.setPayStatus(OrderPayStatusEnum.UNPAID.getStatus());
        order.setPowerStatus(OrderPowerStatusEnum.UNKNOWN.getStatus());
        order.setContactMobile(reqVO.getContactMobile());
        order.setRemark(reqVO.getRemark());
        order.setPayExpireAt(payExpireAt);
        orderMapper.insert(order);
        // 5. 写 busy(HOLD)
        RoomBusyDO busy = new RoomBusyDO();
        busy.setRoomId(room.getId());
        busy.setStartAt(startAt);
        busy.setEndAt(endAt);
        busy.setOrderId(order.getId());
        busy.setStatus(RoomBusyStatusEnum.HOLD.getStatus());
        roomBusyMapper.insert(busy);
        // 6. 预扣积分
        if (deduct.getPoints() > 0) {
            pointService.freezeOnCreate(merchant.getId(), userId, order.getId(), deduct.getPoints());
        }
        if (price.getPayAmountFen() <= 0) {
            doConfirmPaid(order.getId());
        }
        OrderDO saved = orderMapper.selectById(order.getId());
        return toCreateResp(saved);
    }

    /**
     * CREATED → PAID，busy CONFIRMED
     *
     * @param orderId 订单编号
     */
    private void doConfirmPaid(Long orderId) {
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
        // 确认预扣积分
        pointService.confirmDeduct(order.getId());
        eventPublisher.publishEvent(new OrderPaidEvent(this, order.getId(), order.getTenantId(), order.getUserId()));
    }

    /**
     * 关闭仍为 CREATED 的订单并释库存
     *
     * @param orderId 订单编号
     * @param status  CANCELLED / CLOSED
     * @param reason  原因
     */
    private void releaseCreated(Long orderId, String status, String reason) {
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

    /**
     * 生成业务单号 RB+yyyyMMdd+6 位序号
     *
     * @return 单号
     */
    private String nextOrderNo() {
        String day = LocalDate.now(BookingDateTimes.SHANGHAI).format(DAY);
        String key = String.format(RedisKeyConstants.ORDER_NO_SEQ, day);
        Long seq = stringRedisTemplate.opsForValue().increment(key);
        if (seq != null && seq == 1L) {
            stringRedisTemplate.expire(key, Duration.ofDays(2));
        }
        long value = seq != null ? seq : 1L;
        return "RB" + day + String.format("%06d", value % 1_000_000);
    }

    /**
     * 组装幂等键
     *
     * @param userId 用户
     * @param raw    Header
     * @return 键，无 Header 则 null
     */
    private String buildIdemKey(Long userId, String raw) {
        if (StrUtil.isBlank(raw)) {
            return null;
        }
        return "order:create:" + userId + ":" + raw.trim();
    }

    /**
     * 校验当前用户为订单所有者
     *
     * @param order 订单
     */
    private void assertOwner(OrderDO order) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null || !Objects.equals(userId, order.getUserId())) {
            throw exception(ORDER_NOT_OWNER);
        }
    }

    /**
     * 房间名称
     *
     * @param roomId 房间编号
     * @return 名称
     */
    private String loadRoomName(Long roomId) {
        RoomDO room = TenantUtils.executeIgnore(() -> roomMapper.selectById(roomId));
        return room != null ? room.getName() : null;
    }

    /**
     * 批量房间名
     *
     * @param orders 订单
     * @return roomId → name
     */
    private Map<Long, String> loadRoomNameMap(List<OrderDO> orders) {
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

    private AppOrderCreateRespVO toCreateResp(OrderDO order) {
        AppOrderCreateRespVO respVO = new AppOrderCreateRespVO();
        respVO.setOrderId(order.getId());
        respVO.setOrderNo(order.getOrderNo());
        respVO.setAmountFen(order.getAmountFen());
        respVO.setDiscountFen(order.getDiscountFen());
        respVO.setPointDeductFen(order.getPointDeductFen());
        respVO.setPayAmountFen(order.getPayAmountFen());
        respVO.setStatus(order.getStatus());
        respVO.setPayExpireAt(BookingDateTimes.format(order.getPayExpireAt()));
        return respVO;
    }

    private List<AppOrderRespVO> toAppList(List<OrderDO> orders) {
        if (CollUtil.isEmpty(orders)) {
            return Collections.emptyList();
        }
        Map<Long, String> names = loadRoomNameMap(orders);
        List<AppOrderRespVO> list = new ArrayList<>(orders.size());
        for (OrderDO order : orders) {
            list.add(toAppResp(order, names.get(order.getRoomId())));
        }
        return list;
    }

    private AppOrderRespVO toAppResp(OrderDO order, String roomName) {
        AppOrderRespVO respVO = new AppOrderRespVO();
        respVO.setOrderId(order.getId());
        respVO.setOrderNo(order.getOrderNo());
        respVO.setRoomId(order.getRoomId());
        respVO.setRoomName(roomName);
        respVO.setStartAt(BookingDateTimes.format(order.getStartAt()));
        respVO.setEndAt(BookingDateTimes.format(order.getEndAt()));
        respVO.setAmountFen(order.getAmountFen());
        respVO.setDiscountFen(order.getDiscountFen());
        respVO.setPointDeductFen(order.getPointDeductFen());
        respVO.setPayAmountFen(order.getPayAmountFen());
        respVO.setDepositFen(order.getDepositFen());
        respVO.setStatus(order.getStatus());
        respVO.setPayStatus(order.getPayStatus());
        respVO.setPowerStatus(order.getPowerStatus());
        respVO.setContactMobile(order.getContactMobile());
        respVO.setRemark(order.getRemark());
        respVO.setPayExpireAt(BookingDateTimes.format(order.getPayExpireAt()));
        respVO.setPaidAt(BookingDateTimes.format(order.getPaidAt()));
        respVO.setCancelAt(BookingDateTimes.format(order.getCancelAt()));
        respVO.setCreateTime(BookingDateTimes.format(order.getCreateTime()));
        return respVO;
    }

    private List<MerchantOrderRespVO> toMerchantList(List<OrderDO> orders) {
        if (CollUtil.isEmpty(orders)) {
            return Collections.emptyList();
        }
        Map<Long, String> names = loadRoomNameMap(orders);
        List<MerchantOrderRespVO> list = new ArrayList<>(orders.size());
        for (OrderDO order : orders) {
            list.add(toMerchantResp(order, names.get(order.getRoomId())));
        }
        return list;
    }

    private MerchantOrderRespVO toMerchantResp(OrderDO order, String roomName) {
        MerchantOrderRespVO respVO = new MerchantOrderRespVO();
        respVO.setId(order.getId());
        respVO.setOrderNo(order.getOrderNo());
        respVO.setUserId(order.getUserId());
        respVO.setRoomId(order.getRoomId());
        respVO.setRoomName(roomName);
        respVO.setStartAt(BookingDateTimes.format(order.getStartAt()));
        respVO.setEndAt(BookingDateTimes.format(order.getEndAt()));
        respVO.setAmountFen(order.getAmountFen());
        respVO.setDiscountFen(order.getDiscountFen());
        respVO.setPointDeductFen(order.getPointDeductFen());
        respVO.setPayAmountFen(order.getPayAmountFen());
        respVO.setDepositFen(order.getDepositFen());
        respVO.setStatus(order.getStatus());
        respVO.setPayStatus(order.getPayStatus());
        respVO.setPowerStatus(order.getPowerStatus());
        respVO.setContactMobile(order.getContactMobile());
        respVO.setRemark(order.getRemark());
        respVO.setPayExpireAt(BookingDateTimes.format(order.getPayExpireAt()));
        respVO.setPaidAt(BookingDateTimes.format(order.getPaidAt()));
        respVO.setCancelAt(BookingDateTimes.format(order.getCancelAt()));
        respVO.setCancelReason(order.getCancelReason());
        respVO.setCreateTime(BookingDateTimes.format(order.getCreateTime()));
        return respVO;
    }

    /**
     * 运营巡检列表
     *
     * @param orders 订单
     * @return VO 列表
     */
    private List<OpsOrderRespVO> toOpsList(List<OrderDO> orders) {
        if (CollUtil.isEmpty(orders)) {
            return Collections.emptyList();
        }
        Map<Long, String> roomNames = loadRoomNameMap(orders);
        Map<Long, TenantDO> tenantMap = loadTenantMap(orders);
        Map<Long, MerchantDO> merchantMap = loadMerchantMap(orders);
        List<OpsOrderRespVO> list = new ArrayList<>(orders.size());
        for (OrderDO order : orders) {
            list.add(toOpsResp(order, roomNames.get(order.getRoomId()), tenantMap.get(order.getTenantId()),
                    merchantMap.get(order.getTenantId())));
        }
        return list;
    }

    /**
     * 运营巡检单条（手机脱敏）
     *
     * @param order    订单
     * @param roomName 房间名
     * @param tenant   租户
     * @param merchant 商家
     * @return VO
     */
    private OpsOrderRespVO toOpsResp(OrderDO order, String roomName, TenantDO tenant, MerchantDO merchant) {
        OpsOrderRespVO respVO = new OpsOrderRespVO();
        respVO.setId(order.getId());
        respVO.setOrderNo(order.getOrderNo());
        respVO.setTenantId(order.getTenantId());
        if (tenant != null) {
            respVO.setTenantName(tenant.getName());
        }
        if (merchant != null) {
            respVO.setTenantCode(merchant.getTenantCode());
        }
        respVO.setRoomName(roomName);
        respVO.setStartAt(BookingDateTimes.format(order.getStartAt()));
        respVO.setEndAt(BookingDateTimes.format(order.getEndAt()));
        respVO.setPayAmountFen(order.getPayAmountFen());
        respVO.setStatus(order.getStatus());
        respVO.setPayStatus(order.getPayStatus());
        respVO.setPowerStatus(order.getPowerStatus());
        respVO.setMobileMasked(maskMobile(order.getContactMobile()));
        respVO.setCreateTime(BookingDateTimes.format(order.getCreateTime()));
        return respVO;
    }

    /**
     * 批量加载租户
     *
     * @param orders 订单
     * @return tenantId → 租户
     */
    private Map<Long, TenantDO> loadTenantMap(List<OrderDO> orders) {
        if (CollUtil.isEmpty(orders)) {
            return Collections.emptyMap();
        }
        Set<Long> ids = orders.stream().map(OrderDO::getTenantId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        List<TenantDO> tenants = TenantUtils.executeIgnore(() -> tenantMapper.selectList(TenantDO::getId, ids));
        Map<Long, TenantDO> map = new HashMap<>();
        if (CollUtil.isEmpty(tenants)) {
            return map;
        }
        for (TenantDO tenant : tenants) {
            map.put(tenant.getId(), tenant);
        }
        return map;
    }

    /**
     * 批量加载商家
     *
     * @param orders 订单
     * @return tenantId → 商家
     */
    private Map<Long, MerchantDO> loadMerchantMap(List<OrderDO> orders) {
        if (CollUtil.isEmpty(orders)) {
            return Collections.emptyMap();
        }
        Set<Long> ids = orders.stream().map(OrderDO::getTenantId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        List<MerchantDO> merchants = merchantService.listByTenantIds(ids);
        Map<Long, MerchantDO> map = new HashMap<>();
        if (CollUtil.isEmpty(merchants)) {
            return map;
        }
        for (MerchantDO merchant : merchants) {
            map.put(merchant.getTenantId(), merchant);
        }
        return map;
    }

    /**
     * 按编号加载租户
     *
     * @param tenantId 租户编号
     * @return 租户，可空
     */
    private TenantDO loadTenant(Long tenantId) {
        if (tenantId == null) {
            return null;
        }
        return TenantUtils.executeIgnore(() -> tenantMapper.selectById(tenantId));
    }

    /**
     * 手机号脱敏
     *
     * @param mobile 明文
     * @return 脱敏
     */
    private String maskMobile(String mobile) {
        if (StrUtil.isBlank(mobile)) {
            return null;
        }
        return DesensitizedUtil.mobilePhone(mobile);
    }

}
