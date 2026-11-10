package cn.iocoder.yudao.module.booking.service.point;

import cn.iocoder.yudao.module.booking.dal.dataobject.member.PointLedgerDO;

/**
 * 积分流水：唯一入口改余额，(merchant_id, biz_type, biz_id) 幂等
 */
public interface PointLedgerService {

    /**
     * 记账并更新可用余额。已存在相同业务键则直接返回原流水
     *
     * @param merchantId   商户编号
     * @param tenantId     租户编号
     * @param userId       C 端用户编号
     * @param changeAmount 变动（正加负减）
     * @param bizType      业务类型
     * @param bizId        业务单号
     * @param remark       备注
     * @return 流水
     */
    PointLedgerDO record(Long merchantId, Long tenantId, Long userId, int changeAmount,
                         String bizType, String bizId, String remark);

    /**
     * 按业务键查询流水
     *
     * @param merchantId 商户编号
     * @param bizType    业务类型
     * @param bizId      业务单号
     * @return 流水，无则 null
     */
    PointLedgerDO getByBiz(Long merchantId, String bizType, String bizId);

}
