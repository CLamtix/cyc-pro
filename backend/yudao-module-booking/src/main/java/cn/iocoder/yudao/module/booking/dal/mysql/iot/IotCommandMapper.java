package cn.iocoder.yudao.module.booking.dal.mysql.iot;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantIotCommandPageReqVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.IotCommandDO;
import cn.iocoder.yudao.module.booking.enums.IotCommandStatusEnum;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 物联网指令 Mapper
 */
@Mapper
public interface IotCommandMapper extends BaseMapperX<IotCommandDO> {

    /**
     * 按 requestId 查询（全局唯一，需 TenantIgnore）
     *
     * @param requestId 请求标识
     * @return 指令
     */
    default IotCommandDO selectByRequestId(String requestId) {
        return selectOne(IotCommandDO::getRequestId, requestId);
    }

    /**
     * 订单下指定类型且仍在途的指令（PENDING/SENT）
     *
     * @param orderId 订单
     * @param command 指令类型
     * @return 在途指令
     */
    default IotCommandDO selectInFlight(Long orderId, String command) {
        return selectOne(new LambdaQueryWrapperX<IotCommandDO>()
                .eq(IotCommandDO::getOrderId, orderId)
                .eq(IotCommandDO::getCommand, command)
                .in(IotCommandDO::getStatus, Arrays.asList(
                        IotCommandStatusEnum.PENDING.getStatus(),
                        IotCommandStatusEnum.SENT.getStatus()))
                .orderByDesc(IotCommandDO::getId)
                .last("LIMIT 1"));
    }

    /**
     * 可重试失败指令：ACK_FAIL / TIMEOUT 且未达重试上限
     *
     * @param maxRetry 最大重试次数
     * @param limit    条数
     * @return 指令列表
     */
    default List<IotCommandDO> selectRetryable(int maxRetry, int limit) {
        return selectList(new LambdaQueryWrapperX<IotCommandDO>()
                .in(IotCommandDO::getStatus, Arrays.asList(
                        IotCommandStatusEnum.ACK_FAIL.getStatus(),
                        IotCommandStatusEnum.TIMEOUT.getStatus()))
                .lt(IotCommandDO::getRetryCount, maxRetry)
                .orderByAsc(IotCommandDO::getId)
                .last("LIMIT " + limit));
    }

    /**
     * 已下发但超时未回执
     *
     * @param expireAt 过期时间（update_time 早于此）
     * @param limit    条数
     * @return 指令列表
     */
    default List<IotCommandDO> selectSentTimeout(LocalDateTime expireAt, int limit) {
        return selectList(new LambdaQueryWrapperX<IotCommandDO>()
                .eq(IotCommandDO::getStatus, IotCommandStatusEnum.SENT.getStatus())
                .lt(IotCommandDO::getUpdateTime, expireAt)
                .orderByAsc(IotCommandDO::getId)
                .last("LIMIT " + limit));
    }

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
