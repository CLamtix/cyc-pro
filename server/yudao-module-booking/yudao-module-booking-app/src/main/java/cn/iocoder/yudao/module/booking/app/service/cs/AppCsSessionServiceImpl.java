package cn.iocoder.yudao.module.booking.app.service.cs;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.app.controller.cs.vo.AppCsSessionRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.cs.CsSessionDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.cs.CsSessionMapper;
import cn.iocoder.yudao.module.booking.enums.CsSessionStatusEnum;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.TENANT_NOT_EXISTS;

/**
 * 小程序客服会话服务实现
 */
@Service
@Validated
@Slf4j
public class AppCsSessionServiceImpl implements AppCsSessionService {

    @Resource
    private CsSessionMapper csSessionMapper;
    @Resource
    private BookingTenantService bookingTenantService;
    @Resource
    private MerchantService merchantService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppCsSessionRespVO createOrGet(String entryCode) {
        // 1. 解析店铺与当前用户
        ShopDO shop = bookingTenantService.resolveShopByEntryCode(entryCode);
        if (shop == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        MerchantDO merchant = merchantService.getRequired(shop.getMerchantId());
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        AppCsSessionRespVO[] holder = new AppCsSessionRespVO[1];
        TenantUtils.execute(shop.getTenantId(), () -> {
            // 2. 本店已有 OPEN 会话则复用
            CsSessionDO open = csSessionMapper.selectOpenByShopIdAndUserId(shop.getId(), userId);
            if (open != null) {
                holder[0] = BeanUtils.toBean(open, AppCsSessionRespVO.class);
                return;
            }
            // 3. 新建会话
            CsSessionDO session = new CsSessionDO();
            session.setMerchantId(merchant.getId());
            session.setShopId(shop.getId());
            session.setUserId(userId);
            session.setStatus(CsSessionStatusEnum.OPEN.getStatus());
            session.setLastMsgAt(LocalDateTime.now());
            csSessionMapper.insert(session);
            holder[0] = BeanUtils.toBean(session, AppCsSessionRespVO.class);
        });
        return holder[0];
    }

}
