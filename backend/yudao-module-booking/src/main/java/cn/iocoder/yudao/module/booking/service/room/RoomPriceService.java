package cn.iocoder.yudao.module.booking.service.room;

import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantRoomPriceRuleSaveReqVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomPriceRuleDO;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 房间价格规则：全量替换、起价、按时段匹配
 */
public interface RoomPriceService {

    /**
     * 全量替换房间价格规则
     *
     * @param roomId 房间编号
     * @param rules  规则列表，空则清空
     */
    void replaceRules(Long roomId, List<MerchantRoomPriceRuleSaveReqVO> rules);

    /**
     * 查询房间全部规则
     *
     * @param roomId 房间编号
     * @return 规则
     */
    List<RoomPriceRuleDO> listByRoomId(Long roomId);

    /**
     * 查询启用中的规则
     *
     * @param roomIds 房间编号集合
     * @return 规则
     */
    List<RoomPriceRuleDO> listEnableByRoomIds(Collection<Long> roomIds);

    /**
     * 房间起价：启用规则中最低 priceFen
     *
     * @param roomIds 房间编号集合
     * @return roomId → 起价分
     */
    Map<Long, Integer> buildStartingPriceMap(Collection<Long> roomIds);

    /**
     * 按优先级匹配时段规则
     *
     * @param rules   启用规则
     * @param startAt 时段开始
     * @param endAt   时段结束
     * @return 命中规则，无匹配返回 null
     */
    RoomPriceRuleDO matchRule(List<RoomPriceRuleDO> rules, LocalDateTime startAt, LocalDateTime endAt);

    /**
     * 按优先级匹配时段价格（分）
     *
     * @param rules   启用规则
     * @param startAt 时段开始
     * @param endAt   时段结束
     * @return 价格分，无匹配返回 0
     */
    int matchPriceFen(List<RoomPriceRuleDO> rules, LocalDateTime startAt, LocalDateTime endAt);

    /**
     * 从启用的 HOURLY/SLOT 规则取时段粒度（分钟），默认 60
     *
     * @param rules 启用规则
     * @return 分钟
     */
    int resolveSlotMinutes(List<RoomPriceRuleDO> rules);

}
