package com.cyc.era.module.booking.admin.dal.mysql.iot;

import com.cyc.era.framework.common.pojo.PageResult;
import com.cyc.era.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.cyc.era.module.booking.admin.controller.merchant.vo.MerchantIotCommandPageReqVO;
import com.cyc.era.module.booking.dal.dataobject.iot.IotCommandDO;
import com.cyc.era.module.booking.dal.mysql.iot.IotCommandMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理端指令查询
 */
@Mapper
public interface AdminIotCommandMapper extends IotCommandMapper {

    /**
     * 管理端指令分页
     *
     * @param reqVO 查询
     * @return 分页
     */
    default PageResult<IotCommandDO> selectPage(MerchantIotCommandPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<IotCommandDO>()
                .eqIfPresent(IotCommandDO::getDeviceId, reqVO.getDeviceId())
                .eqIfPresent(IotCommandDO::getOrderId, reqVO.getOrderId())
                .eqIfPresent(IotCommandDO::getCommand, reqVO.getCommand())
                .eqIfPresent(IotCommandDO::getStatus, reqVO.getStatus())
                .orderByDesc(IotCommandDO::getId));
    }

}
