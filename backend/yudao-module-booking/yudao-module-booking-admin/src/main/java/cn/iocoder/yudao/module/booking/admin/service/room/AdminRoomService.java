package cn.iocoder.yudao.module.booking.admin.service.room;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantRoomCreateReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantRoomPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantRoomRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantRoomUpdateImagesReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantRoomUpdatePriceRulesReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantRoomUpdateReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantRoomUpdateStatusReqVO;

/**
 * 管理端房间维护
 */
public interface AdminRoomService {

    /**
     * 创建房间（默认草稿）
     *
     * @param reqVO 创建请求
     * @return 房间编号
     */
    Long createRoom(MerchantRoomCreateReqVO reqVO);

    /**
     * 更新房间基础信息
     *
     * @param reqVO 更新请求
     */
    void updateRoom(MerchantRoomUpdateReqVO reqVO);

    /**
     * 逻辑删除房间（须先下架且无占用）
     *
     * @param id 房间编号
     */
    void deleteRoom(Long id);

    /**
     * 上架 / 下架
     *
     * @param reqVO 状态请求
     */
    void updateStatus(MerchantRoomUpdateStatusReqVO reqVO);

    /**
     * 全量替换价格规则
     *
     * @param reqVO 规则请求
     */
    void updatePriceRules(MerchantRoomUpdatePriceRulesReqVO reqVO);

    /**
     * 全量替换相册
     *
     * @param reqVO 图片请求
     */
    void updateImages(MerchantRoomUpdateImagesReqVO reqVO);

    /**
     * 管理端房间详情
     *
     * @param id 房间编号
     * @return 详情
     */
    MerchantRoomRespVO getMerchantRoom(Long id);

    /**
     * 管理端房间分页
     *
     * @param reqVO 查询
     * @return 分页
     */
    PageResult<MerchantRoomRespVO> getMerchantRoomPage(MerchantRoomPageReqVO reqVO);

}
