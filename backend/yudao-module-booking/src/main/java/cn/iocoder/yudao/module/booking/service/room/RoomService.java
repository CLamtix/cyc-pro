package cn.iocoder.yudao.module.booking.service.room;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.*;
import cn.iocoder.yudao.module.booking.controller.app.room.vo.AppRoomPageReqVO;
import cn.iocoder.yudao.module.booking.controller.app.room.vo.AppRoomRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;

import java.util.List;

/**
 * 房间服务：merchant CRUD、C 端列表与详情
 */
public interface RoomService {

    /**
     * 创建房间（默认草稿），可同时写入图片与价格规则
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
     * 管理端房间详情（含图片、规则）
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

    /**
     * C 端上架房间列表
     *
     * @param entryCode shopCode，兼容旧 tenantCode
     * @return 列表
     */
    List<AppRoomRespVO> getAppRoomList(String entryCode);

    /**
     * C 端上架房间分页
     *
     * @param reqVO 店铺码与分页
     * @return 分页
     */
    PageResult<AppRoomRespVO> getAppRoomPage(AppRoomPageReqVO reqVO);

    /**
     * C 端上架房间详情
     *
     * @param id 房间编号
     * @return 详情
     */
    AppRoomRespVO getAppRoom(Long id);

    /**
     * 校验房间存在（当前租户）
     *
     * @param id 房间编号
     * @return 房间
     */
    RoomDO validateRoomExists(Long id);

}
