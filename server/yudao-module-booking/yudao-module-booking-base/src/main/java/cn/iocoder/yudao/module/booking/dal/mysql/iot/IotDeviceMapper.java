package cn.iocoder.yudao.module.booking.dal.mysql.iot;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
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

}
