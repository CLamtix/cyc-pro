package cn.iocoder.yudao.module.booking.service.tenant;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantOpenRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantRespVO;
import cn.iocoder.yudao.module.booking.controller.app.tenant.vo.AppTenantHomeRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomPriceRuleDO;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomPriceRuleMapper;
import cn.iocoder.yudao.module.booking.enums.BookingStatusEnum;
import cn.iocoder.yudao.module.booking.enums.RoomStatusEnum;
import cn.iocoder.yudao.module.booking.service.room.RoomTagUtils;
import cn.iocoder.yudao.module.booking.service.tenant.event.TenantOpenedEvent;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
import cn.iocoder.yudao.module.system.dal.mysql.tenant.TenantMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.*;

/**
 * 预约业务租户服务实现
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
    private RoomMapper roomMapper;
    @Resource
    private RoomPriceRuleMapper roomPriceRuleMapper;
    @Resource
    private ApplicationEventPublisher eventPublisher;

    @Override
    public MerchantTenantRespVO getProfile() {
        // 1. 取当前租户
        TenantDO tenant = getRequiredCurrentTenant();
        MerchantTenantRespVO respVO = BeanUtils.toBean(tenant, MerchantTenantRespVO.class);
        // 2. 已有 tenantCode 时附带小程序主页路径，供门店码展示
        fillMiniProgramPath(respVO, tenant.getTenantCode());
        return respVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(MerchantTenantUpdateProfileReqVO reqVO) {
        // 1. 校验当前租户存在
        TenantDO tenant = getRequiredCurrentTenant();
        // 2. 仅更新资料扩展字段
        TenantDO update = new TenantDO();
        update.setId(tenant.getId());
        update.setName(reqVO.getName());
        update.setShortName(reqVO.getShortName());
        update.setLogoUrl(reqVO.getLogoUrl());
        update.setCategory(reqVO.getCategory());
        update.setAddress(reqVO.getAddress());
        update.setLatitude(reqVO.getLatitude());
        update.setLongitude(reqVO.getLongitude());
        update.setWxMchId(reqVO.getWxMchId());
        update.setConfigJson(reqVO.getConfigJson());
        update.setContactName(reqVO.getContactName());
        update.setContactMobile(reqVO.getContactMobile());
        tenantMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MerchantTenantOpenRespVO open() {
        // 1. 校验当前租户
        TenantDO tenant = getRequiredCurrentTenant();
        if (BookingStatusEnum.OPEN.getStatus().equals(tenant.getBookingStatus())) {
            throw exception(TENANT_ALREADY_OPEN);
        }
        // 2. 开业条件：至少 1 个上架房间 + 支付商户号
        List<String> missing = new ArrayList<>();
        Long onShelfCount = roomMapper.selectCountByTenantIdAndStatus(tenant.getId(),
                RoomStatusEnum.ON_SHELF.getStatus());
        if (onShelfCount == null || onShelfCount <= 0) {
            missing.add("至少上架 1 个房间");
        }
        if (StrUtil.isBlank(tenant.getWxMchId())) {
            missing.add("配置微信支付商户号");
        }
        if (CollUtil.isNotEmpty(missing)) {
            throw exception(TENANT_OPEN_CONDITION_NOT_MET, String.join("；", missing));
        }
        // 3. 生成或复用 tenant_code
        String tenantCode = tenant.getTenantCode();
        if (StrUtil.isBlank(tenantCode)) {
            tenantCode = generateUniqueTenantCode();
        }
        LocalDateTime openedAt = LocalDateTime.now();
        // 4. 更新开业状态
        TenantDO update = new TenantDO();
        update.setId(tenant.getId());
        update.setTenantCode(tenantCode);
        update.setBookingStatus(BookingStatusEnum.OPEN.getStatus());
        update.setOpenedAt(openedAt);
        tenantMapper.updateById(update);
        // 5. 发布开业事件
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
        // 1. 校验当前租户
        TenantDO tenant = getRequiredCurrentTenant();
        if (!BookingStatusEnum.OPEN.getStatus().equals(tenant.getBookingStatus())) {
            throw exception(TENANT_NOT_OPEN);
        }
        // 2. 歇业
        TenantDO update = new TenantDO();
        update.setId(tenant.getId());
        update.setBookingStatus(BookingStatusEnum.CLOSED.getStatus());
        tenantMapper.updateById(update);
    }

    @Override
    public AppTenantHomeRespVO getHome(String tenantCode) {
        // 1. 按 code 查租户（忽略租户隔离）
        TenantDO tenant = getByTenantCode(tenantCode);
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        // 2. 已歇业：返回主页歇业态（不抛错，C 端展示歇业 UI）
        if (BookingStatusEnum.CLOSED.getStatus().equals(tenant.getBookingStatus())) {
            AppTenantHomeRespVO closed = new AppTenantHomeRespVO();
            closed.setTenant(buildTenantInfo(tenant));
            closed.setHome(parseHomeConfig(tenant.getConfigJson()));
            closed.setRooms(Collections.emptyList());
            return closed;
        }
        // 3. 未开业明确报错
        validateOpen(tenant);
        // 4. 聚合主页配置与上架房间摘要
        AppTenantHomeRespVO respVO = new AppTenantHomeRespVO();
        respVO.setTenant(buildTenantInfo(tenant));
        respVO.setHome(parseHomeConfig(tenant.getConfigJson()));
        respVO.setRooms(buildRoomSummaries(tenant.getId()));
        return respVO;
    }

    @Override
    public TenantDO getByTenantCode(String tenantCode) {
        if (StrUtil.isBlank(tenantCode)) {
            return null;
        }
        return TenantUtils.executeIgnore(() -> tenantMapper.selectByTenantCode(tenantCode));
    }

    @Override
    public void validateOpen(TenantDO tenant) {
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        String status = tenant.getBookingStatus();
        if (BookingStatusEnum.CLOSED.getStatus().equals(status)) {
            throw exception(TENANT_CLOSED);
        }
        if (!BookingStatusEnum.OPEN.getStatus().equals(status)) {
            throw exception(TENANT_NOT_OPEN);
        }
    }

    @Override
    public PageResult<OpsTenantRespVO> getOpsBookingPage(OpsTenantPageReqVO reqVO) {
        // 1. 跨租户查询 system_tenant（排除系统套餐租户）
        PageResult<TenantDO> page = TenantUtils.executeIgnore(() -> tenantMapper.selectPage(reqVO,
                new LambdaQueryWrapperX<TenantDO>()
                        .likeIfPresent(TenantDO::getName, reqVO.getName())
                        .likeIfPresent(TenantDO::getTenantCode, reqVO.getTenantCode())
                        .eqIfPresent(TenantDO::getBookingStatus, reqVO.getBookingStatus())
                        .ne(TenantDO::getPackageId, TenantDO.PACKAGE_ID_SYSTEM)
                        .orderByDesc(TenantDO::getId)));
        // 2. 转 VO，并补小程序主页路径
        PageResult<OpsTenantRespVO> result = BeanUtils.toBean(page, OpsTenantRespVO.class);
        if (result.getList() != null) {
            for (OpsTenantRespVO item : result.getList()) {
                fillMiniProgramPath(item, item.getTenantCode());
            }
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forceClose(Long tenantId) {
        // 1. 加载目标租户
        TenantDO tenant = TenantUtils.executeIgnore(() -> tenantMapper.selectById(tenantId));
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        // 2. 系统租户不可歇业
        if (TenantDO.PACKAGE_ID_SYSTEM.equals(tenant.getPackageId())) {
            throw exception(TENANT_FORCE_CLOSE_NOT_ALLOWED);
        }
        // 3. 仅已开业可强制歇业
        if (!BookingStatusEnum.OPEN.getStatus().equals(tenant.getBookingStatus())) {
            throw exception(TENANT_NOT_OPEN);
        }
        // 4. 更新为 CLOSED
        TenantDO update = new TenantDO();
        update.setId(tenant.getId());
        update.setBookingStatus(BookingStatusEnum.CLOSED.getStatus());
        TenantUtils.executeIgnore(() -> tenantMapper.updateById(update));
        log.info("[forceClose][tenantId={}] 运营强制歇业", tenantId);
    }

    /**
     * 获取当前登录上下文对应的租户
     *
     * @return 租户
     */
    private TenantDO getRequiredCurrentTenant() {
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        TenantDO tenant = tenantMapper.selectById(tenantId);
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        return tenant;
    }

    /**
     * 生成唯一短 code
     *
     * @return tenant_code
     */
    private String generateUniqueTenantCode() {
        for (int i = 0; i < 20; i++) {
            String code = RandomUtil.randomString("abcdefghijklmnopqrstuvwxyz0123456789", TENANT_CODE_LENGTH);
            TenantDO exists = TenantUtils.executeIgnore(() -> tenantMapper.selectByTenantCode(code));
            if (exists == null) {
                return code;
            }
        }
        throw exception(TENANT_OPEN_CONDITION_NOT_MET, "生成企业 code 失败，请重试");
    }

    /**
     * 构建企业信息块
     *
     * @param tenant 租户
     * @return TenantInfo
     */
    private AppTenantHomeRespVO.TenantInfo buildTenantInfo(TenantDO tenant) {
        AppTenantHomeRespVO.TenantInfo info = new AppTenantHomeRespVO.TenantInfo();
        info.setCode(tenant.getTenantCode());
        info.setName(StrUtil.blankToDefault(tenant.getShortName(), tenant.getName()));
        info.setLogoUrl(tenant.getLogoUrl());
        info.setStatus(tenant.getBookingStatus());
        info.setAddress(tenant.getAddress());
        info.setLatitude(tenant.getLatitude());
        info.setLongitude(tenant.getLongitude());
        info.setContactMobile(tenant.getContactMobile());
        return info;
    }

    /**
     * 按 tenantCode 写入小程序主页路径
     *
     * @param target     带 setter 的 VO
     * @param tenantCode 企业 code
     */
    private void fillMiniProgramPath(MerchantTenantRespVO target, String tenantCode) {
        if (target != null && StrUtil.isNotBlank(tenantCode)) {
            target.setMiniProgramPath(MINI_PROGRAM_PATH_PREFIX + tenantCode);
        }
    }

    /**
     * 按 tenantCode 写入小程序主页路径
     *
     * @param target     带 setter 的 VO
     * @param tenantCode 企业 code
     */
    private void fillMiniProgramPath(OpsTenantRespVO target, String tenantCode) {
        if (target != null && StrUtil.isNotBlank(tenantCode)) {
            target.setMiniProgramPath(MINI_PROGRAM_PATH_PREFIX + tenantCode);
        }
    }

    /**
     * 解析 config_json 为主页配置
     *
     * @param configJson JSON 字符串
     * @return HomeConfig
     */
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

    /**
     * 构建上架房间摘要（含起价）
     *
     * @param tenantId 租户编号
     * @return 房间摘要列表
     */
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

    /**
     * 房间起价：取启用规则中最低 priceFen
     *
     * @param roomIds 房间编号
     * @return roomId -> 起价分
     */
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

}
