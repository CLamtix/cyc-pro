package cn.iocoder.yudao.module.booking.app.dal.mysql.room;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 小程序房间查询
 */
@Mapper
public interface AppRoomMapper extends RoomMapper {

    /**
     * C 端上架房间分页
     *
     * @param pageParam 分页
     * @param shopId    店铺编号
     * @param status    状态
     * @return 分页结果
     */
    default PageResult<RoomDO> selectAppPage(PageParam pageParam, Long shopId, String status) {
        return selectPage(pageParam, new LambdaQueryWrapperX<RoomDO>()
                .eq(RoomDO::getShopId, shopId)
                .eq(RoomDO::getStatus, status)
                .orderByAsc(RoomDO::getSortNo)
                .orderByDesc(RoomDO::getId));
    }

}
