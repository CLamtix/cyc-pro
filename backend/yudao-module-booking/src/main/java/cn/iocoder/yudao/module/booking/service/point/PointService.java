package cn.iocoder.yudao.module.booking.service.point;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantPointAdjustReqVO;
import cn.iocoder.yudao.module.booking.controller.app.point.vo.AppPointAccountRespVO;
import cn.iocoder.yudao.module.booking.controller.app.point.vo.AppPointLedgerPageReqVO;
import cn.iocoder.yudao.module.booking.controller.app.point.vo.AppPointLedgerRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.PointAccountDO;
import lombok.Data;

/**
 * 积分账户：预览抵扣、下单冻结、支付确认、关单回滚、消费赠送、人工调账（按商户隔离）
 */
public interface PointService {

    /**
     * 确保积分账户存在
     *
     * @param merchantId 商户编号
     * @param tenantId   租户编号
     * @param userId     C 端用户编号
     * @return 账户
     */
    PointAccountDO ensureAccount(Long merchantId, Long tenantId, Long userId);

    /**
     * 当前用户积分余额
     *
     * @param entryCode shopCode 或兼容旧 tenantCode
     * @return 账户
     */
    AppPointAccountRespVO getMe(String entryCode);

    /**
     * 当前用户积分流水分页
     *
     * @param reqVO 查询（含 tenantCode / shopCode）
     * @return 分页
     */
    PageResult<AppPointLedgerRespVO> getLedgerPage(AppPointLedgerPageReqVO reqVO);

    /**
     * 预览积分抵扣：校验余额与上限，返回实际扣减
     *
     * @param merchantId      商户编号
     * @param userId          C 端用户编号
     * @param payableFen      折后应付（分）
     * @param requestedPoints 用户申请抵扣积分，空或 0 表示不抵扣
     * @return 预览结果
     */
    DeductPreview previewDeduct(Long merchantId, Long userId, int payableFen, Integer requestedPoints);

    /**
     * 下单预扣：减可用、加冻结，写 DEDUCT 流水
     *
     * @param merchantId 商户编号
     * @param userId     C 端用户编号
     * @param orderId    订单编号
     * @param points     积分
     */
    void freezeOnCreate(Long merchantId, Long userId, Long orderId, int points);

    /**
     * 支付成功确认扣减：释放冻结（流水已在预扣时写入）
     *
     * @param orderId 订单编号
     */
    void confirmDeduct(Long orderId);

    /**
     * 关单/取消回滚预扣
     *
     * @param orderId 订单编号
     */
    void rollbackDeduct(Long orderId);

    /**
     * 按实付赠送积分，biz_id=订单号幂等
     *
     * @param orderId 订单编号
     */
    void rewardByOrder(Long orderId);

    /**
     * 商家人工调账，写 ADJUST 流水
     *
     * @param reqVO 调账请求
     */
    void adjust(MerchantPointAdjustReqVO reqVO);

    /**
     * 积分抵扣预览结果
     */
    @Data
    class DeductPreview {
        /** 实际抵扣积分 */
        private int points;
        /** 抵扣金额（分） */
        private int deductFen;
    }

}
