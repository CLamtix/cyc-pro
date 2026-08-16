package cn.iocoder.yudao.module.booking.service.tenant;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantOpenRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsMerchantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantRespVO;
import cn.iocoder.yudao.module.booking.controller.app.tenant.vo.AppTenantHomeRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomPriceRuleDO;
import cn.iocoder.yudao.module.booking.dal.mysql.merchant.MerchantMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomPriceRuleMapper;
import cn.iocoder.yudao.module.booking.enums.BookingStatusEnum;
import cn.iocoder.yudao.module.booking.enums.RoomStatusEnum;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.service.room.RoomTagUtils;
import cn.iocoder.yudao.module.booking.service.tenant.event.TenantOpenedEvent;
import cn.iocoder.yudao.module.booking.util.BookingFileHelper;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
import cn.iocoder.yudao.module.system.dal.mysql.tenant.TenantMapper;
import cn.iocoder.yudao.module.system.enums.tenant.TenantTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.*;

/**
 * 预约业务租户/商家服务实现
 */
@Service
@Validated
@Slf4j
public class BookingTenantServiceImpl implements BookingTenantService {

    private static final String MINI_PROGRAM_PATH_PREFIX = "pages/tenant/home?code=";
    private static final int TENANT_CODE_LENGTH = 8;

    @Resource
    private TenantMapper tenantMapper;
    @Resource
    private MerchantMapper merchantMapper;
    @Resource
    private MerchantService merchantService;
    @Resource
    private RoomMapper roomMapper;
    @Resource
    private RoomPriceRuleMapper roomPriceRuleMapper;
    @Resource
    private ApplicationEventPublisher eventPublisher;
    @Resource
    private BookingFileHelper bookingFileHelper;

    @Override
    public MerchantTenantRespVO getProfile() {
        TenantDO tenant = getRequiredCurrentTenant();
        assertNormalTenant(tenant);
        MerchantDO merchant = merchantService.getRequiredByTenantId(tenant.getId());
        return toMerchantResp(tenant, merchant);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(MerchantTenantUpdateProfileReqVO reqVO) {
        TenantDO tenant = getRequiredCurrentTenant();
        assertNormalTenant(tenant);
        MerchantDO merchant = merchantService.getRequiredByTenantId(tenant.getId());
        applyMerchantProfile(merchant, reqVO.getShortName(), reqVO.getLogoUrl(), reqVO.getCategory(),
                reqVO.getAddress(), reqVO.getLatitude(), reqVO.getLongitude(), reqVO.getWxMchId(),
                reqVO.getConfigJson());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MerchantTenantOpenRespVO open() {
        TenantDO tenant = getRequiredCurrentTenant();
        assertNormalTenant(tenant);
        MerchantDO merchant = merchantService.getRequiredByTenantId(tenant.getId());
        if (BookingStatusEnum.OPEN.getStatus().equals(merchant.getBookingStatus())) {
            throw exception(TENANT_ALREADY_OPEN);
        }
        List<String> missing = new ArrayList<>();
        Long onShelfCount = roomMapper.selectCountByTenantIdAndStatus(tenant.getId(),
                RoomStatusEnum.ON_SHELF.getStatus());
        if (onShelfCount == null || onShelfCount <= 0) {
            missing.add("至少上架 1 个房间");
        }
        if (StrUtil.isBlank(merchant.getWxMchId())) {
            missing.add("配置微信支付商户号");
        }
        if (CollUtil.isNotEmpty(missing)) {
            throw exception(TENANT_OPEN_CONDITION_NOT_MET, String.join("；", missing));
        }
        String tenantCode = merchant.getTenantCode();
        if (StrUtil.isBlank(tenantCode)) {
            tenantCode = generateUniqueTenantCode();
        }
        LocalDateTime openedAt = LocalDateTime.now();
        MerchantDO update = new MerchantDO();
        update.setId(merchant.getId());
        update.setTenantCode(tenantCode);
        update.setBookingStatus(BookingStatusEnum.OPEN.getStatus());
        update.setOpenedAt(openedAt);
        merchantMapper.updateById(update);
        eventPublisher.publishEvent(new TenantOpenedEvent(this, tenant.getId(), tenantCode));

        MerchantTenantOpenRespVO respVO = new MerchantTenantOpenRespVO();
        respVO.setTenantCode(tenantCode);
        respVO.setMiniProgramPath(MINI_PROGRAM_PATH_PREFIX + tenantCode);
        respVO.setOpenedAt(openedAt);
        return respVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close() {
        TenantDO tenant = getRequiredCurrentTenant();
        assertNormalTenant(tenant);
        MerchantDO merchant = merchantService.getRequiredByTenantId(tenant.getId());
        if (!BookingStatusEnum.OPEN.getStatus().equals(merchant.getBookingStatus())) {
            throw exception(TENANT_NOT_OPEN);
        }
        MerchantDO update = new MerchantDO();
        update.setId(merchant.getId());
        update.setBookingStatus(BookingStatusEnum.CLOSED.getStatus());
        merchantMapper.updateById(update);
    }

    @Override
    public AppTenantHomeRespVO getHome(String tenantCode) {
        MerchantDO merchant = getByTenantCode(tenantCode);
        if (merchant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        TenantDO tenant = TenantUtils.executeIgnore(() -> tenantMapper.selectById(merchant.getTenantId()));
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        if (BookingStatusEnum.CLOSED.getStatus().equals(merchant.getBookingStatus())) {
            AppTenantHomeRespVO closed = new AppTenantHomeRespVO();
            closed.setTenant(buildTenantInfo(tenant, merchant));
            closed.setHome(parseHomeConfig(merchant.getConfigJson()));
            closed.setRooms(Collections.emptyList());
            return closed;
        }
        validateOpen(merchant);
        AppTenantHomeRespVO respVO = new AppTenantHomeRespVO();
        respVO.setTenant(buildTenantInfo(tenant, merchant));
        respVO.setHome(parseHomeConfig(merchant.getConfigJson()));
        respVO.setRooms(buildRoomSummaries(merchant.getTenantId()));
        return respVO;
    }

    @Override
    public MerchantDO getByTenantCode(String tenantCode) {
        return merchantService.getByTenantCode(tenantCode);
    }

    @Override
    public void validateOpen(MerchantDO merchant) {
        if (merchant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        String status = merchant.getBookingStatus();
        if (BookingStatusEnum.CLOSED.getStatus().equals(status)) {
            throw exception(TENANT_CLOSED);
        }
        if (!BookingStatusEnum.OPEN.getStatus().equals(status)) {
            throw exception(TENANT_NOT_OPEN);
        }
    }

    @Override
    public PageResult<OpsTenantRespVO> getOpsBookingPage(OpsTenantPageReqVO reqVO) {
        // 先按租户名筛出候选 tenantId，再查商家分页
        Map<Long, TenantDO> tenantMap;
        if (StrUtil.isNotBlank(reqVO.getName())) {
            List<TenantDO> tenants = TenantUtils.executeIgnore(() -> tenantMapper.selectList(
                    new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<TenantDO>()
                            .like(TenantDO::getName, reqVO.getName())
                            .ne(TenantDO::getTenantType, TenantTypeEnum.SYSTEM.getType())));
            if (CollUtil.isEmpty(tenants)) {
                return PageResult.empty();
            }
            tenantMap = tenants.stream().collect(Collectors.toMap(TenantDO::getId, Function.identity()));
        } else {
            tenantMap = null;
        }

        PageResult<MerchantDO> page = TenantUtils.executeIgnore(() -> {
            cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<MerchantDO> wrapper =
                    new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<MerchantDO>()
                            .likeIfPresent(MerchantDO::getTenantCode, reqVO.getTenantCode())
                            .eqIfPresent(MerchantDO::getBookingStatus, reqVO.getBookingStatus())
                            .orderByDesc(MerchantDO::getId);
            if (tenantMap != null) {
                wrapper.in(MerchantDO::getTenantId, tenantMap.keySet());
            }
            return merchantMapper.selectPage(reqVO, wrapper);
        });

        List<OpsTenantRespVO> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(page.getList())) {
            Set<Long> tenantIds = page.getList().stream().map(MerchantDO::getTenantId).collect(Collectors.toSet());
            Map<Long, TenantDO> map = loadTenantMap(tenantIds);
            for (MerchantDO merchant : page.getList()) {
                TenantDO tenant = map.get(merchant.getTenantId());
                if (tenant != null && isSystemTenant(tenant)) {
                    continue;
                }
                OpsTenantRespVO item = new OpsTenantRespVO();
                item.setId(merchant.getTenantId());
                if (tenant != null) {
                    item.setName(tenant.getName());
                    item.setContactName(tenant.getContactName());
                    item.setContactMobile(tenant.getContactMobile());
                    item.setStatus(tenant.getStatus());
                }
                item.setTenantCode(merchant.getTenantCode());
                item.setBookingStatus(merchant.getBookingStatus());
                item.setOpenedAt(merchant.getOpenedAt());
                item.setCategory(merchant.getCategory());
                item.setAddress(merchant.getAddress());
                fillMiniProgramPath(item, merchant.getTenantCode());
                list.add(item);
            }
        }
        return new PageResult<>(list, page.getTotal());
    }

    @Override
    public MerchantTenantRespVO getOpsProfile(Long tenantId) {
        TenantDO tenant = requireNormalTenant(tenantId);
        MerchantDO merchant = merchantService.getRequiredByTenantId(tenantId);
        return toMerchantResp(tenant, merchant);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOpsProfile(OpsMerchantUpdateProfileReqVO reqVO) {
        TenantDO tenant = requireNormalTenant(reqVO.getTenantId());
        MerchantDO merchant = merchantService.getRequiredByTenantId(tenant.getId());
        applyMerchantProfile(merchant, reqVO.getShortName(), reqVO.getLogoUrl(), reqVO.getCategory(),
                reqVO.getAddress(), reqVO.getLatitude(), reqVO.getLongitude(), reqVO.getWxMchId(),
                reqVO.getConfigJson());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forceClose(Long tenantId) {
        TenantDO tenant = requireNormalTenant(tenantId);
        MerchantDO merchant = merchantService.getRequiredByTenantId(tenant.getId());
        if (!BookingStatusEnum.OPEN.getStatus().equals(merchant.getBookingStatus())) {
            throw exception(TENANT_NOT_OPEN);
        }
        MerchantDO update = new MerchantDO();
        update.setId(merchant.getId());
        update.setBookingStatus(BookingStatusEnum.CLOSED.getStatus());
        TenantUtils.executeIgnore(() -> merchantMapper.updateById(update));
        log.info("[forceClose][tenantId={}] 运营强制歇业", tenantId);
    }

    private void applyMerchantProfile(MerchantDO merchant, String shortName, String logoUrl, String category,
                                      String address, java.math.BigDecimal latitude, java.math.BigDecimal longitude,
                                      String wxMchId, String configJson) {
        String promotedLogo = bookingFileHelper.promoteUrl(logoUrl, merchant.getTenantId(), merchant.getTenantCode());
        String promotedConfig = bookingFileHelper.promoteConfigJson(configJson, merchant.getTenantId(),
                merchant.getTenantCode());
        MerchantDO update = new MerchantDO();
        update.setId(merchant.getId());
        update.setShortName(shortName);
        update.setLogoUrl(promotedLogo);
        update.setCategory(category);
        update.setAddress(address);
        update.setLatitude(latitude);
        update.setLongitude(longitude);
        update.setWxMchId(wxMchId);
        update.setConfigJson(promotedConfig);
        TenantUtils.executeIgnore(() -> merchantMapper.updateById(update));
    }

    private MerchantTenantRespVO toMerchantResp(TenantDO tenant, MerchantDO merchant) {
        MerchantTenantRespVO respVO = BeanUtils.toBean(merchant, MerchantTenantRespVO.class);
        respVO.setId(tenant.getId());
        respVO.setName(tenant.getName());
        respVO.setContactName(tenant.getContactName());
        respVO.setContactMobile(tenant.getContactMobile());
        fillMiniProgramPath(respVO, merchant.getTenantCode());
        return respVO;
    }

    private TenantDO getRequiredCurrentTenant() {
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        TenantDO tenant = tenantMapper.selectById(tenantId);
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        return tenant;
    }

    private TenantDO requireNormalTenant(Long tenantId) {
        TenantDO tenant = TenantUtils.executeIgnore(() -> tenantMapper.selectById(tenantId));
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        assertNormalTenant(tenant);
        return tenant;
    }

    private void assertNormalTenant(TenantDO tenant) {
        if (isSystemTenant(tenant)) {
            throw exception(MERCHANT_SYSTEM_TENANT_NOT_ALLOWED);
        }
    }

    private boolean isSystemTenant(TenantDO tenant) {
        if (tenant == null) {
            return false;
        }
        if (tenant.getTenantType() != null) {
            return Objects.equals(tenant.getTenantType(), TenantTypeEnum.SYSTEM.getType());
        }
        return Objects.equals(tenant.getPackageId(), TenantDO.PACKAGE_ID_SYSTEM);
    }

    private String generateUniqueTenantCode() {
        for (int i = 0; i < 20; i++) {
            String code = RandomUtil.randomString("abcdefghijklmnopqrstuvwxyz0123456789", TENANT_CODE_LENGTH);
            MerchantDO exists = merchantService.getByTenantCode(code);
            if (exists == null) {
                return code;
            }
        }
        throw exception(TENANT_OPEN_CONDITION_NOT_MET, "生成企业 code 失败，请重试");
    }

    private AppTenantHomeRespVO.TenantInfo buildTenantInfo(TenantDO tenant, MerchantDO merchant) {
        AppTenantHomeRespVO.TenantInfo info = new AppTenantHomeRespVO.TenantInfo();
        info.setCode(merchant.getTenantCode());
        info.setName(StrUtil.blankToDefault(merchant.getShortName(), tenant.getName()));
        info.setLogoUrl(merchant.getLogoUrl());
        info.setStatus(merchant.getBookingStatus());
        info.setAddress(merchant.getAddress());
        info.setLatitude(merchant.getLatitude());
        info.setLongitude(merchant.getLongitude());
        info.setContactMobile(tenant.getContactMobile());
        return info;
    }

    private void fillMiniProgramPath(MerchantTenantRespVO target, String tenantCode) {
        if (target != null && StrUtil.isNotBlank(tenantCode)) {
            target.setMiniProgramPath(MINI_PROGRAM_PATH_PREFIX + tenantCode);
        }
    }

    private void fillMiniProgramPath(OpsTenantRespVO target, String tenantCode) {
        if (target != null && StrUtil.isNotBlank(tenantCode)) {
            target.setMiniProgramPath(MINI_PROGRAM_PATH_PREFIX + tenantCode);
        }
    }

    private AppTenantHomeRespVO.HomeConfig parseHomeConfig(String configJson) {
        AppTenantHomeRespVO.HomeConfig home = new AppTenantHomeRespVO.HomeConfig();
        home.setBanners(Collections.emptyList());
        home.setCsEnabled(false);
        if (StrUtil.isBlank(configJson)) {
            return home;
        }
        AppTenantHomeRespVO.HomeConfig parsed = JsonUtils.parseObject(configJson, AppTenantHomeRespVO.HomeConfig.class);
        if (parsed == null) {
            return home;
        }
        if (parsed.getBanners() == null) {
            parsed.setBanners(Collections.emptyList());
        }
        if (parsed.getCsEnabled() == null) {
            parsed.setCsEnabled(false);
        }
        return parsed;
    }

    private List<AppTenantHomeRespVO.RoomSummary> buildRoomSummaries(Long tenantId) {
        return TenantUtils.execute(tenantId, () -> {
            List<RoomDO> rooms = roomMapper.selectListByTenantIdAndStatus(tenantId,
                    RoomStatusEnum.ON_SHELF.getStatus());
            if (CollUtil.isEmpty(rooms)) {
                return Collections.emptyList();
            }
            Set<Long> roomIds = rooms.stream().map(RoomDO::getId).collect(Collectors.toSet());
            Map<Long, Integer> startingPriceMap = buildStartingPriceMap(roomIds);
            List<AppTenantHomeRespVO.RoomSummary> list = new ArrayList<>(rooms.size());
            for (RoomDO room : rooms) {
                AppTenantHomeRespVO.RoomSummary summary = new AppTenantHomeRespVO.RoomSummary();
                summary.setId(room.getId());
                summary.setName(room.getName());
                summary.setCoverUrl(room.getCoverUrl());
                summary.setCapacity(room.getCapacity());
                summary.setStartingPriceFen(startingPriceMap.getOrDefault(room.getId(), 0));
                summary.setTags(RoomTagUtils.parseTags(room.getTags()));
                list.add(summary);
            }
            return list;
        });
    }

    private Map<Long, Integer> buildStartingPriceMap(Set<Long> roomIds) {
        if (CollUtil.isEmpty(roomIds)) {
            return Collections.emptyMap();
        }
        List<RoomPriceRuleDO> rules = roomPriceRuleMapper.selectEnableListByRoomIds(roomIds);
        Map<Long, Integer> map = new HashMap<>();
        for (RoomPriceRuleDO rule : rules) {
            if (rule.getPriceFen() == null) {
                continue;
            }
            map.merge(rule.getRoomId(), rule.getPriceFen(), Math::min);
        }
        return map;
    }

    private Map<Long, TenantDO> loadTenantMap(Collection<Long> tenantIds) {
        if (CollUtil.isEmpty(tenantIds)) {
            return Collections.emptyMap();
        }
        List<TenantDO> tenants = TenantUtils.executeIgnore(() -> tenantMapper.selectList(TenantDO::getId, tenantIds));
        if (CollUtil.isEmpty(tenants)) {
            return Collections.emptyMap();
        }
        return tenants.stream().collect(Collectors.toMap(TenantDO::getId, Function.identity()));
    }

}
