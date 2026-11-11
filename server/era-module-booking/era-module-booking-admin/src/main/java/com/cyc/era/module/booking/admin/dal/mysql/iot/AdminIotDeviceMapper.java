package com.cyc.era.module.booking.admin.dal.mysql.iot;

import com.cyc.era.framework.common.pojo.PageResult;
import com.cyc.era.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.cyc.era.module.booking.admin.controller.merchant.vo.MerchantDevicePageReqVO;
import com.cyc.era.module.booking.dal.dataobject.iot.IotDeviceDO;
import com.cyc.era.module.booking.dal.mysql.iot.IotDeviceMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理端设备查询
 */
@Mapper
public interface AdminIotDeviceMapper extends IotDeviceMapper {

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
