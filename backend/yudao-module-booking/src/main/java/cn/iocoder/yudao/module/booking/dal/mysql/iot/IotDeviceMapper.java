package cn.iocoder.yudao.module.booking.dal.mysql.iot;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantDevicePageReqVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.IotDeviceDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 物联网设备 Mapper
 */
@Mapper
public interface IotDeviceMapper extends BaseMapperX<IotDeviceDO> {

    /**
     * 按序列号查询（需在 TenantIgnore 下调用以覆盖全局 UK）
     *
     * @param deviceSn 序列号
     * @return 设备
     */
    default IotDeviceDO selectByDeviceSn(String deviceSn) {
        return selectOne(IotDeviceDO::getDeviceSn, deviceSn);
    }

    /**
     * 管理端设备分页
     *
     * @param reqVO 查询
     * @return 分页
     */
    default PageResult<IotDeviceDO> selectPage(MerchantDevicePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<IotDeviceDO>()
                .likeIfPresent(IotDeviceDO::getDeviceSn, reqVO.getDeviceSn())
                .likeIfPresent(IotDeviceDO::getDeviceName, reqVO.getDeviceName())
                .eqIfPresent(IotDeviceDO::getOnlineStatus, reqVO.getOnlineStatus())
                .eqIfPresent(IotDeviceDO::getStatus, reqVO.getStatus())
                .orderByDesc(IotDeviceDO::getId));
    }

}
