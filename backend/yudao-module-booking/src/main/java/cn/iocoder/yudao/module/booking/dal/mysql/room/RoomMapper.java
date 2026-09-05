package cn.iocoder.yudao.module.booking.dal.mysql.room;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantRoomPageReqVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 房间 Mapper
 */
@Mapper
public interface RoomMapper extends BaseMapperX<RoomDO> {

    /**
     * 按租户与状态统计房间数
     *
     * @param tenantId 租户编号
     * @param status   状态
     * @return 数量
     */
    default Long selectCountByTenantIdAndStatus(Long tenantId, String status) {
        return selectCount(new LambdaQueryWrapperX<RoomDO>()
                .eq(RoomDO::getTenantId, tenantId)
                .eq(RoomDO::getStatus, status));
    }

    /**
     * 按店铺与状态统计房间数
     *
     * @param shopId 店铺编号
     * @param status 状态
     * @return 数量
     */
    default Long selectCountByShopIdAndStatus(Long shopId, String status) {
        return selectCount(new LambdaQueryWrapperX<RoomDO>()
                .eq(RoomDO::getShopId, shopId)
                .eq(RoomDO::getStatus, status));
    }

    /**
     * 查询租户下指定状态的房间列表（按排序）
     *
     * @param tenantId 租户编号
     * @param status   状态
     * @return 房间列表
     */
    default List<RoomDO> selectListByTenantIdAndStatus(Long tenantId, String status) {
        return selectList(new LambdaQueryWrapperX<RoomDO>()
                .eq(RoomDO::getTenantId, tenantId)
                .eq(RoomDO::getStatus, status)
                .orderByAsc(RoomDO::getSortNo)
                .orderByDesc(RoomDO::getId));
    }

    /**
     * 查询店铺下指定状态的房间列表（按排序）
     *
     * @param shopId 店铺编号
     * @param status 状态
     * @return 房间列表
     */
    default List<RoomDO> selectListByShopIdAndStatus(Long shopId, String status) {
        return selectList(new LambdaQueryWrapperX<RoomDO>()
                .eq(RoomDO::getShopId, shopId)
                .eq(RoomDO::getStatus, status)
                .orderByAsc(RoomDO::getSortNo)
                .orderByDesc(RoomDO::getId));
    }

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
