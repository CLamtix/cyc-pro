package cn.iocoder.yudao.module.booking.app.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderCancelReqVO;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderCreateReqVO;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderCreateRespVO;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderPageReqVO;
import cn.iocoder.yudao.module.booking.app.controller.order.vo.AppOrderRespVO;
import cn.iocoder.yudao.module.booking.app.dal.mysql.order.AppOrderMapper;
import cn.iocoder.yudao.module.booking.app.service.idempotent.IdempotentService;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomBusyDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomBusyMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomMapper;
import cn.iocoder.yudao.module.booking.dal.redis.RedisKeyConstants;
import cn.iocoder.yudao.module.booking.enums.OrderPayStatusEnum;
import cn.iocoder.yudao.module.booking.enums.OrderPowerStatusEnum;
import cn.iocoder.yudao.module.booking.enums.OrderStatusEnum;
import cn.iocoder.yudao.module.booking.enums.RoomBusyStatusEnum;
import cn.iocoder.yudao.module.booking.enums.RoomStatusEnum;
import cn.iocoder.yudao.module.booking.framework.config.BookingOrderProperties;
import cn.iocoder.yudao.module.booking.service.member.BookingMemberService;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.service.order.OrderPriceCalculator;
import cn.iocoder.yudao.module.booking.service.order.OrderService;
import cn.iocoder.yudao.module.booking.service.point.PointService;
import cn.iocoder.yudao.module.booking.service.room.RoomLockService;
import cn.iocoder.yudao.module.booking.service.shop.ShopService;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import cn.iocoder.yudao.module.booking.util.BookingDateTimes;
import jakarta.annotation.Resource;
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
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_NOT_OWNER;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_STATUS_NOT_ALLOWED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ROOM_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ROOM_NOT_ON_SALE;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.SLOT_NOT_AVAILABLE;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.TENANT_NOT_EXISTS;

/**
 * 小程序订单：下单、本人查询、取消、开闸
 */
@Service
@Validated
public class AppOrderServiceImpl implements AppOrderService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.BASIC_ISO_DATE;
    private static final int IDEMPOTENT_HOURS = 24;

    @Resource
    private AppOrderMapper appOrderMapper;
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
    private BookingOrderProperties bookingOrderProperties;
    @Resource
    private IdempotentService idempotentService;
    @Resource
    private BookingMemberService bookingMemberService;
    @Resource
    private PointService pointService;
    @Resource
    private OrderService orderService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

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
    public AppOrderRespVO getOrder(Long id) {
        OrderDO order = appOrderMapper.selectById(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        assertOwner(order);
        return toAppResp(order, orderService.loadRoomName(order.getRoomId()));
    }

    @Override
    @TenantIgnore
    public PageResult<AppOrderRespVO> getOrderPage(AppOrderPageReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        Long tenantId = null;
        String entryCode = StrUtil.blankToDefault(reqVO.getShopCode(), reqVO.getTenantCode());
        if (StrUtil.isNotBlank(entryCode)) {
            ShopDO shop = bookingTenantService.resolveShopByEntryCode(entryCode);
            if (shop != null) {
                tenantId = shop.getTenantId();
            }
        }
        PageResult<OrderDO> page = appOrderMapper.selectPageByUser(reqVO, userId, tenantId, reqVO.getStatus());
        return new PageResult<>(toAppList(page.getList()), page.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(AppOrderCancelReqVO reqVO) {
        OrderDO order = TenantUtils.executeIgnore(() -> appOrderMapper.selectById(reqVO.getId()));
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        assertOwner(order);
        TenantUtils.execute(order.getTenantId(), () ->
                orderService.releaseCreated(order.getId(), OrderStatusEnum.CANCELLED.getStatus(),
                        StrUtil.blankToDefault(reqVO.getReason(), "USER_CANCEL")));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void start(Long orderId) {
        OrderDO order = orderService.loadAcrossTenant(orderId);
        assertOwner(order);
        TenantUtils.execute(order.getTenantId(), () ->
                roomLockService.execute(order.getRoomId(), () -> orderService.startUse(orderId, true)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finish(Long orderId) {
        OrderDO order = orderService.loadAcrossTenant(orderId);
        assertOwner(order);
        TenantUtils.execute(order.getTenantId(), () ->
                roomLockService.execute(order.getRoomId(), () -> {
                    OrderDO latest = appOrderMapper.selectById(orderId);
                    if (latest == null) {
                        throw exception(ORDER_NOT_EXISTS);
                    }
                    if (!OrderStatusEnum.IN_USE.getStatus().equals(latest.getStatus())) {
                        throw exception(ORDER_STATUS_NOT_ALLOWED);
                    }
                    orderService.finishUse(orderId);
                }));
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
        appOrderMapper.insert(order);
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
            orderService.confirmPaidCurrent(order.getId());
        }
        OrderDO saved = appOrderMapper.selectById(order.getId());
        return toCreateResp(saved);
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
        Map<Long, String> names = orderService.loadRoomNames(orders);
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

}
