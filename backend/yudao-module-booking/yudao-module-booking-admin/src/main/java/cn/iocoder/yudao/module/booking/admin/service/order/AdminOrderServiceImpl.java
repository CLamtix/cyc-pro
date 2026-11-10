package cn.iocoder.yudao.module.booking.admin.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantOrderPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantOrderRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsOrderPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsOrderRespVO;
import cn.iocoder.yudao.module.booking.admin.dal.mysql.order.AdminOrderMapper;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.booking.enums.OrderPowerStatusEnum;
import cn.iocoder.yudao.module.booking.enums.OrderStatusEnum;
import cn.iocoder.yudao.module.booking.framework.scope.StaffScopeService;
import cn.iocoder.yudao.module.booking.service.iot.IotService;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.service.order.OrderService;
import cn.iocoder.yudao.module.booking.service.room.RoomLockService;
import cn.iocoder.yudao.module.booking.util.BookingDateTimes;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
import cn.iocoder.yudao.module.system.dal.mysql.tenant.TenantMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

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
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_STATUS_NOT_ALLOWED;

/**
 * 管理端订单：商家查询、代开闸，运营只读巡检
 */
@Service
@Validated
@Slf4j
public class AdminOrderServiceImpl implements AdminOrderService {

    @Resource
    private AdminOrderMapper adminOrderMapper;
    @Resource
    private OrderService orderService;
    @Resource
    private StaffScopeService staffScopeService;
    @Resource
    private RoomLockService roomLockService;
    @Resource
    private IotService iotService;
    @Resource
    private MerchantService merchantService;
    @Resource
    private TenantMapper tenantMapper;

    @Override
    public PageResult<MerchantOrderRespVO> getMerchantOrderPage(MerchantOrderPageReqVO reqVO) {
        Long[] filter = staffScopeService.applyFilter(reqVO.getMerchantId(), reqVO.getShopId());
        PageResult<OrderDO> page = adminOrderMapper.selectMerchantPage(reqVO, filter[0], filter[1],
                reqVO.getStatus(), reqVO.getRoomId(), reqVO.getOrderNo());
        return new PageResult<>(toMerchantList(page.getList()), page.getTotal());
    }

    @Override
    public MerchantOrderRespVO getMerchantOrder(Long id) {
        OrderDO order = orderService.getRequired(id);
        staffScopeService.assertShopAccessible(order.getMerchantId(), order.getShopId());
        return toMerchantResp(order, orderService.loadRoomName(order.getRoomId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void merchantPowerOn(Long orderId, String reason) {
        OrderDO order = orderService.getRequired(orderId);
        staffScopeService.assertShopAccessible(order.getMerchantId(), order.getShopId());
        log.info("[merchantPowerOn][orderId={} reason={}]", orderId, reason);
        roomLockService.execute(order.getRoomId(), () -> orderService.startUse(orderId, true));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void merchantPowerOff(Long orderId, String reason) {
        OrderDO order = orderService.getRequired(orderId);
        staffScopeService.assertShopAccessible(order.getMerchantId(), order.getShopId());
        log.info("[merchantPowerOff][orderId={} reason={}]", orderId, reason);
        roomLockService.execute(order.getRoomId(), () -> {
            OrderDO latest = adminOrderMapper.selectById(orderId);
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
    public PageResult<OpsOrderRespVO> getOpsOrderPage(OpsOrderPageReqVO reqVO) {
        PageResult<OrderDO> page = TenantUtils.executeIgnore(() -> adminOrderMapper.selectOpsPage(reqVO,
                reqVO.getTenantId(), reqVO.getStatus(), reqVO.getOrderNo()));
        return new PageResult<>(toOpsList(page.getList()), page.getTotal());
    }

    @Override
    public OpsOrderRespVO getOpsOrder(Long id) {
        OrderDO order = TenantUtils.executeIgnore(() -> adminOrderMapper.selectById(id));
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        return toOpsResp(order, orderService.loadRoomName(order.getRoomId()), loadTenant(order.getTenantId()),
                merchantService.getByTenantId(order.getTenantId()));
    }

    private List<MerchantOrderRespVO> toMerchantList(List<OrderDO> orders) {
        if (CollUtil.isEmpty(orders)) {
            return Collections.emptyList();
        }
        Map<Long, String> names = orderService.loadRoomNames(orders);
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

    private List<OpsOrderRespVO> toOpsList(List<OrderDO> orders) {
        if (CollUtil.isEmpty(orders)) {
            return Collections.emptyList();
        }
        Map<Long, String> roomNames = orderService.loadRoomNames(orders);
        Map<Long, TenantDO> tenantMap = loadTenantMap(orders);
        Map<Long, MerchantDO> merchantMap = loadMerchantMap(orders);
        List<OpsOrderRespVO> list = new ArrayList<>(orders.size());
        for (OrderDO order : orders) {
            list.add(toOpsResp(order, roomNames.get(order.getRoomId()), tenantMap.get(order.getTenantId()),
                    merchantMap.get(order.getTenantId())));
        }
        return list;
    }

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

    private TenantDO loadTenant(Long tenantId) {
        if (tenantId == null) {
            return null;
        }
        return TenantUtils.executeIgnore(() -> tenantMapper.selectById(tenantId));
    }

    private String maskMobile(String mobile) {
        if (StrUtil.isBlank(mobile)) {
            return null;
        }
        return DesensitizedUtil.mobilePhone(mobile);
    }

}
