package cn.iocoder.yudao.module.booking.app.service.point;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.app.controller.point.vo.AppPointAccountRespVO;
import cn.iocoder.yudao.module.booking.app.controller.point.vo.AppPointLedgerPageReqVO;
import cn.iocoder.yudao.module.booking.app.controller.point.vo.AppPointLedgerRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.PointAccountDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.PointLedgerDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.mysql.member.PointLedgerMapper;
import cn.iocoder.yudao.module.booking.framework.config.BookingPointProperties;
import cn.iocoder.yudao.module.booking.service.point.PointService;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.TENANT_NOT_EXISTS;

/**
 * 小程序积分：余额与流水分页
 */
@Service
@Validated
public class AppPointServiceImpl implements AppPointService {

    @Resource
    private PointService pointService;
    @Resource
    private PointLedgerMapper pointLedgerMapper;
    @Resource
    private BookingTenantService bookingTenantService;
    @Resource
    private BookingPointProperties bookingPointProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppPointAccountRespVO getMe(String entryCode) {
        MerchantDO merchant = requireMerchantByEntry(entryCode);
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        AppPointAccountRespVO[] holder = new AppPointAccountRespVO[1];
        TenantUtils.execute(merchant.getTenantId(), () -> {
            PointAccountDO account = pointService.ensureAccount(merchant.getId(), merchant.getTenantId(), userId);
            holder[0] = toAccountResp(account);
        });
        return holder[0];
    }

    @Override
    public PageResult<AppPointLedgerRespVO> getLedgerPage(AppPointLedgerPageReqVO reqVO) {
        String entryCode = StrUtil.blankToDefault(reqVO.getShopCode(), reqVO.getTenantCode());
        MerchantDO merchant = requireMerchantByEntry(entryCode);
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        PageResult<AppPointLedgerRespVO>[] holder = new PageResult[1];
        TenantUtils.execute(merchant.getTenantId(), () -> {
            pointService.ensureAccount(merchant.getId(), merchant.getTenantId(), userId);
            PageResult<PointLedgerDO> page = pointLedgerMapper.selectPageByUserId(
                    reqVO, merchant.getId(), userId);
            List<AppPointLedgerRespVO> list = page.getList() == null ? Collections.emptyList()
                    : page.getList().stream().map(this::toLedgerResp).collect(Collectors.toList());
            holder[0] = new PageResult<>(list, page.getTotal());
        });
        return holder[0];
    }

    private AppPointAccountRespVO toAccountResp(PointAccountDO account) {
        AppPointAccountRespVO respVO = new AppPointAccountRespVO();
        respVO.setBalance(account.getBalance() == null ? 0 : account.getBalance());
        respVO.setFrozen(account.getFrozen() == null ? 0 : account.getFrozen());
        respVO.setFenPerPoint(Math.max(1, bookingPointProperties.getFenPerPoint()));
        respVO.setMaxDeductBp(bookingPointProperties.getMaxDeductBp() <= 0
                ? 10000 : bookingPointProperties.getMaxDeductBp());
        return respVO;
    }

    private AppPointLedgerRespVO toLedgerResp(PointLedgerDO ledger) {
        return BeanUtils.toBean(ledger, AppPointLedgerRespVO.class);
    }

    private MerchantDO requireMerchantByEntry(String entryCode) {
        if (StrUtil.isBlank(entryCode)) {
            throw exception(TENANT_NOT_EXISTS);
        }
        MerchantDO merchant = bookingTenantService.getByTenantCode(entryCode);
        if (merchant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        return merchant;
    }

}
