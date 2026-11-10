package cn.iocoder.yudao.module.booking.admin.dal.mysql.room;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantRoomPageReqVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理端房间查询
 */
@Mapper
public interface AdminRoomMapper extends RoomMapper {

    /**
     * 管理端房间分页
     *
     * @param reqVO 查询条件
     * @return 分页结果
     */
    default PageResult<RoomDO> selectPage(MerchantRoomPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<RoomDO>()
                .eqIfPresent(RoomDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(RoomDO::getShopId, reqVO.getShopId())
                .likeIfPresent(RoomDO::getName, reqVO.getName())
                .eqIfPresent(RoomDO::getStatus, reqVO.getStatus())
                .orderByAsc(RoomDO::getSortNo)
                .orderByDesc(RoomDO::getId));
    }

}
