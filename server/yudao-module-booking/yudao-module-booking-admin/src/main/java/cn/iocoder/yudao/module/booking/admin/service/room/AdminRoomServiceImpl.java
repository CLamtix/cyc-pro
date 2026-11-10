package cn.iocoder.yudao.module.booking.admin.service.room;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.*;
import cn.iocoder.yudao.module.booking.admin.dal.mysql.room.AdminRoomMapper;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomImageDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomPriceRuleDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomBusyMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomImageMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomPriceRuleMapper;
import cn.iocoder.yudao.module.booking.enums.PriceRuleDayTypeEnum;
import cn.iocoder.yudao.module.booking.enums.PriceRuleStatusEnum;
import cn.iocoder.yudao.module.booking.enums.PriceRuleTypeEnum;
import cn.iocoder.yudao.module.booking.enums.RoomStatusEnum;
import cn.iocoder.yudao.module.booking.framework.scope.StaffScopeService;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.service.room.RoomPriceService;
import cn.iocoder.yudao.module.booking.service.room.RoomPriceServiceImpl;
import cn.iocoder.yudao.module.booking.service.room.RoomService;
import cn.iocoder.yudao.module.booking.service.room.RoomTagUtils;
import cn.iocoder.yudao.module.booking.service.shop.ShopService;
import cn.iocoder.yudao.module.booking.util.BookingFileHelper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.*;

/**
 * 房间服务实现
 */
@Service
@Validated
@Slf4j
public class AdminRoomServiceImpl implements AdminRoomService {

    @Resource
    private AdminRoomMapper roomMapper;
    @Resource
    private RoomImageMapper roomImageMapper;
    @Resource
    private RoomBusyMapper roomBusyMapper;
    @Resource
    private RoomPriceRuleMapper roomPriceRuleMapper;
    @Resource
    private RoomPriceService roomPriceService;
    @Resource
    private RoomService roomService;
    @Resource
    private MerchantService merchantService;
    @Resource
    private ShopService shopService;
    @Resource
    private BookingFileHelper bookingFileHelper;
    @Resource
    private StaffScopeService staffScopeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRoom(MerchantRoomCreateReqVO reqVO) {
        // 1. 校验店铺归属当前租户 + StaffScope
        ShopDO shop = requireShopInCurrentTenant(reqVO.getShopId());
        staffScopeService.assertShopAccessible(shop.getMerchantId(), shop.getId());
        MerchantDO merchant = merchantService.getRequired(shop.getMerchantId());
        // 2. temp 图片落租户目录
        List<String> imageUrls = bookingFileHelper.promoteUrls(reqVO.getImageUrls(), merchant);
        String coverUrl = resolveCoverUrl(bookingFileHelper.promoteUrl(reqVO.getCoverUrl(), merchant), imageUrls);
        // 3. 写入房间，默认草稿
        RoomDO room = new RoomDO();
        room.setMerchantId(shop.getMerchantId());
        room.setShopId(shop.getId());
        room.setName(reqVO.getName());
        room.setDescription(reqVO.getDescription());
        room.setCoverUrl(coverUrl);
        room.setCapacity(reqVO.getCapacity());
        room.setTags(RoomTagUtils.formatTags(reqVO.getTags()));
        room.setAreaSqm(reqVO.getAreaSqm());
        room.setStatus(RoomStatusEnum.DRAFT.getStatus());
        room.setSortNo(reqVO.getSortNo() != null ? reqVO.getSortNo() : 0);
        roomMapper.insert(room);
        // 4. 写入相册
        replaceImages(room.getId(), imageUrls);
        // 5. 写入价格规则
        roomPriceRuleMapper.deleteByRoomId(room.getId());
        insertRules(room.getId(), reqVO.getPriceRules());
        return room.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRoom(MerchantRoomUpdateReqVO reqVO) {
        // 1. 校验存在 + 范围
        RoomDO room = roomService.validateRoomExists(reqVO.getId());
        staffScopeService.assertShopAccessible(room.getMerchantId(), room.getShopId());
        MerchantDO merchant = merchantService.getRequired(room.getMerchantId());
        // 2. temp 封面落租户目录
        String coverUrl = bookingFileHelper.promoteUrl(reqVO.getCoverUrl(), merchant);
        // 3. 更新基础字段
        RoomDO update = new RoomDO();
        update.setId(reqVO.getId());
        update.setName(reqVO.getName());
        update.setDescription(reqVO.getDescription());
        update.setCoverUrl(coverUrl);
        update.setCapacity(reqVO.getCapacity());
        update.setTags(RoomTagUtils.formatTags(reqVO.getTags()));
        update.setAreaSqm(reqVO.getAreaSqm());
        update.setSortNo(reqVO.getSortNo());
        roomMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRoom(Long id) {
        // 1. 校验存在 + 范围
        RoomDO room = roomService.validateRoomExists(id);
        staffScopeService.assertShopAccessible(room.getMerchantId(), room.getShopId());
        // 2. 上架中不可删
        if (RoomStatusEnum.ON_SHELF.getStatus().equals(room.getStatus())) {
            throw exception(ROOM_STATUS_NOT_ALLOWED, "请先下架再删除");
        }
        // 3. 存在未释放占用不可删
        if (roomAvailabilityHasActiveBusy(id)) {
            throw exception(ROOM_HAS_ACTIVE_BUSY);
        }
        // 4. 逻辑删除房间、图片、规则
        roomMapper.deleteById(id);
        roomImageMapper.deleteByRoomId(id);
        roomPriceRuleMapper.deleteByRoomId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(MerchantRoomUpdateStatusReqVO reqVO) {
        // 1. 校验房间 + 范围
        RoomDO room = roomService.validateRoomExists(reqVO.getId());
        staffScopeService.assertShopAccessible(room.getMerchantId(), room.getShopId());
        String target = reqVO.getStatus();
        // 2. 仅允许上架/下架
        if (!RoomStatusEnum.ON_SHELF.getStatus().equals(target)
                && !RoomStatusEnum.OFF_SHELF.getStatus().equals(target)) {
            throw exception(ROOM_STATUS_NOT_ALLOWED, "仅支持上架或下架");
        }
        if (target.equals(room.getStatus())) {
            return;
        }
        // 3. 上架须有启用价格规则
        if (RoomStatusEnum.ON_SHELF.getStatus().equals(target)) {
            List<RoomPriceRuleDO> rules = roomPriceService.listEnableByRoomIds(Collections.singleton(room.getId()));
            if (CollUtil.isEmpty(rules)) {
                throw exception(ROOM_PRICE_RULE_REQUIRED);
            }
        }
        // 4. 更新状态
        RoomDO update = new RoomDO();
        update.setId(room.getId());
        update.setStatus(target);
        roomMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePriceRules(MerchantRoomUpdatePriceRulesReqVO reqVO) {
        RoomDO room = roomService.validateRoomExists(reqVO.getId());
        staffScopeService.assertShopAccessible(room.getMerchantId(), room.getShopId());
        roomPriceRuleMapper.deleteByRoomId(reqVO.getId());
        insertRules(reqVO.getId(), reqVO.getPriceRules());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateImages(MerchantRoomUpdateImagesReqVO reqVO) {
        RoomDO room = roomService.validateRoomExists(reqVO.getId());
        staffScopeService.assertShopAccessible(room.getMerchantId(), room.getShopId());
        MerchantDO merchant = merchantService.getRequired(room.getMerchantId());
        List<String> imageUrls = bookingFileHelper.promoteUrls(reqVO.getImageUrls(), merchant);
        replaceImages(reqVO.getId(), imageUrls);
        // 封面为空时用相册第一张补齐
        if (StrUtil.isBlank(room.getCoverUrl()) && CollUtil.isNotEmpty(imageUrls)) {
            RoomDO update = new RoomDO();
            update.setId(room.getId());
            update.setCoverUrl(imageUrls.get(0));
            roomMapper.updateById(update);
        }
    }

    @Override
    public MerchantRoomRespVO getMerchantRoom(Long id) {
        RoomDO room = roomService.validateRoomExists(id);
        staffScopeService.assertShopAccessible(room.getMerchantId(), room.getShopId());
        Map<Long, Integer> priceMap = roomPriceService.buildStartingPriceMap(Collections.singleton(id));
        MerchantRoomRespVO respVO = toMerchantResp(room, priceMap.getOrDefault(id, 0));
        respVO.setImageUrls(listImageUrls(id));
        respVO.setPriceRules(toMerchantPriceRules(roomPriceService.listByRoomId(id)));
        return respVO;
    }

    @Override
    public PageResult<MerchantRoomRespVO> getMerchantRoomPage(MerchantRoomPageReqVO reqVO) {
        Long[] filter = staffScopeService.applyFilter(reqVO.getMerchantId(), reqVO.getShopId());
        reqVO.setMerchantId(filter[0]);
        reqVO.setShopId(filter[1]);
        PageResult<RoomDO> page = roomMapper.selectPage(reqVO);
        if (CollUtil.isEmpty(page.getList())) {
            return PageResult.empty(page.getTotal());
        }
        Set<Long> roomIds = page.getList().stream().map(RoomDO::getId).collect(Collectors.toSet());
        Map<Long, Integer> priceMap = roomPriceService.buildStartingPriceMap(roomIds);
        List<MerchantRoomRespVO> list = new ArrayList<>(page.getList().size());
        for (RoomDO room : page.getList()) {
            list.add(toMerchantResp(room, priceMap.getOrDefault(room.getId(), 0)));
        }
        return new PageResult<>(list, page.getTotal());
    }

    /**
     * 校验店铺属于当前登录租户
     *
     * @param shopId 店铺编号
     * @return 店铺
     */
    private ShopDO requireShopInCurrentTenant(Long shopId) {
        if (shopId == null) {
            throw exception(SHOP_NOT_EXISTS);
        }
        ShopDO shop = shopService.getRequired(shopId);
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        if (!Objects.equals(shop.getTenantId(), tenantId)) {
            throw exception(SHOP_NOT_EXISTS);
        }
        return shop;
    }

    /**
     * 是否存在未释放占用
     *
     * @param roomId 房间编号
     * @return true 存在
     */
    private boolean roomAvailabilityHasActiveBusy(Long roomId) {
        LocalDateTime from = LocalDateTime.now().minusYears(1);
        LocalDateTime to = LocalDateTime.now().plusYears(2);
        return CollUtil.isNotEmpty(roomBusyMapper.selectOverlap(roomId, from, to));
    }

    /**
     * 全量替换相册
     *
     * @param roomId    房间编号
     * @param imageUrls URL 列表
     */
    private void replaceImages(Long roomId, List<String> imageUrls) {
        roomImageMapper.deleteByRoomId(roomId);
        if (CollUtil.isEmpty(imageUrls)) {
            return;
        }
        int sort = 0;
        for (String url : imageUrls) {
            if (StrUtil.isBlank(url)) {
                continue;
            }
            RoomImageDO image = new RoomImageDO();
            image.setRoomId(roomId);
            image.setUrl(url.trim());
            image.setSortNo(sort++);
            roomImageMapper.insert(image);
        }
    }

    /**
     * 封面：显式 cover 优先，否则相册第一张
     *
     * @param coverUrl  封面
     * @param imageUrls 相册
     * @return 封面
     */
    private String resolveCoverUrl(String coverUrl, List<String> imageUrls) {
        if (StrUtil.isNotBlank(coverUrl)) {
            return coverUrl;
        }
        if (CollUtil.isNotEmpty(imageUrls)) {
            return imageUrls.get(0);
        }
        return null;
    }

    /**
     * 房间图片 URL 列表
     *
     * @param roomId 房间编号
     * @return URL
     */
    private List<String> listImageUrls(Long roomId) {
        List<RoomImageDO> images = roomImageMapper.selectListByRoomId(roomId);
        if (CollUtil.isEmpty(images)) {
            return Collections.emptyList();
        }
        return images.stream().map(RoomImageDO::getUrl).filter(StrUtil::isNotBlank).collect(Collectors.toList());
    }

    /**
     * 转管理端 VO
     *
     * @param room             房间
     * @param startingPriceFen 起价
     * @return VO
     */
    private MerchantRoomRespVO toMerchantResp(RoomDO room, Integer startingPriceFen) {
        MerchantRoomRespVO respVO = BeanUtils.toBean(room, MerchantRoomRespVO.class);
        respVO.setTags(RoomTagUtils.parseTags(room.getTags()));
        respVO.setStartingPriceFen(startingPriceFen != null ? startingPriceFen : 0);
        return respVO;
    }

    /**
     * 转管理端价格规则
     *
     * @param rules DO
     * @return VO
     */
    private List<MerchantRoomRespVO.PriceRule> toMerchantPriceRules(List<RoomPriceRuleDO> rules) {
        if (CollUtil.isEmpty(rules)) {
            return Collections.emptyList();
        }
        List<MerchantRoomRespVO.PriceRule> list = new ArrayList<>(rules.size());
        for (RoomPriceRuleDO rule : rules) {
            MerchantRoomRespVO.PriceRule item = new MerchantRoomRespVO.PriceRule();
            item.setId(rule.getId());
            item.setRuleType(rule.getRuleType());
            item.setDayType(rule.getDayType());
            item.setStartTime(RoomPriceServiceImpl.formatTime(rule.getStartTime()));
            item.setEndTime(RoomPriceServiceImpl.formatTime(rule.getEndTime()));
            item.setDurationMinutes(rule.getDurationMinutes());
            item.setPriceFen(rule.getPriceFen());
            item.setMemberPriceFen(rule.getMemberPriceFen());
            item.setDepositFen(rule.getDepositFen());
            item.setPriority(rule.getPriority());
            item.setStatus(rule.getStatus());
            list.add(item);
        }
        return list;
    }

    /**
     * 全量替换房间价格规则
     *
     * @param roomId 房间编号
     * @param rules  规则，空则只删除
     */
    private void insertRules(Long roomId, List<MerchantRoomPriceRuleSaveReqVO> rules) {
        if (CollUtil.isEmpty(rules)) {
            return;
        }
        int index = 0;
        for (MerchantRoomPriceRuleSaveReqVO item : rules) {
            RoomPriceRuleDO row = new RoomPriceRuleDO();
            row.setRoomId(roomId);
            row.setRuleType(StrUtil.blankToDefault(item.getRuleType(), PriceRuleTypeEnum.HOURLY.getType()));
            row.setDayType(StrUtil.blankToDefault(item.getDayType(), PriceRuleDayTypeEnum.ALL.getType()));
            row.setStartTime(RoomPriceServiceImpl.parseTime(item.getStartTime()));
            row.setEndTime(RoomPriceServiceImpl.parseTime(item.getEndTime()));
            row.setDurationMinutes(item.getDurationMinutes() != null ? item.getDurationMinutes() : 60);
            row.setPriceFen(item.getPriceFen() != null ? item.getPriceFen() : 0);
            row.setMemberPriceFen(item.getMemberPriceFen());
            row.setDepositFen(item.getDepositFen() != null ? item.getDepositFen() : 0);
            row.setPriority(item.getPriority() != null ? item.getPriority() : index);
            row.setStatus(StrUtil.blankToDefault(item.getStatus(), PriceRuleStatusEnum.ENABLE.getStatus()));
            roomPriceRuleMapper.insert(row);
            index++;
        }
    }

}
