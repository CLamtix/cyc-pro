package cn.iocoder.yudao.module.booking.admin.service.point;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantPointAdjustReqVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.enums.PointBizTypeEnum;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.service.point.PointLedgerService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.POINT_ADJUST_INVALID;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.TENANT_NOT_EXISTS;

/**
 * 管理端积分：商家人工调账
 */
@Service
@Validated
public class AdminPointServiceImpl implements AdminPointService {

    @Resource
    private PointLedgerService pointLedgerService;
    @Resource
    private MerchantService merchantService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjust(MerchantPointAdjustReqVO reqVO) {
        if (reqVO.getChangeAmount() == null || reqVO.getChangeAmount() == 0) {
            throw exception(POINT_ADJUST_INVALID);
        }
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        MerchantDO merchant = reqVO.getMerchantId() != null
                ? merchantService.getRequired(reqVO.getMerchantId())
                : merchantService.getRequiredByTenantId(tenantId);
        if (!tenantId.equals(merchant.getTenantId())) {
            throw exception(TENANT_NOT_EXISTS);
        }
        String bizId = IdUtil.getSnowflakeNextIdStr();
        String remark = StrUtil.blankToDefault(reqVO.getRemark(), "人工调账");
        pointLedgerService.record(merchant.getId(), tenantId, reqVO.getUserId(), reqVO.getChangeAmount(),
                PointBizTypeEnum.ADJUST.getType(), bizId, remark);
    }

}
