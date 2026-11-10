package cn.iocoder.yudao.module.booking.app.service.room;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.app.controller.room.vo.AppRoomPageReqVO;
import cn.iocoder.yudao.module.booking.app.controller.room.vo.AppRoomRespVO;

import java.util.List;

/**
 * 小程序房间列表与详情
 */
public interface AppRoomService {

    /**
     * 上架房间列表
     *
     * @param entryCode shopCode，兼容旧 tenantCode
     * @return 列表
     */
    List<AppRoomRespVO> getAppRoomList(String entryCode);

    /**
     * 上架房间分页
     *
     * @param reqVO 店铺码与分页
     * @return 分页
     */
    PageResult<AppRoomRespVO> getAppRoomPage(AppRoomPageReqVO reqVO);

    /**
     * 上架房间详情
     *
     * @param id 房间编号
     * @return 详情
     */
    AppRoomRespVO getAppRoom(Long id);

}
