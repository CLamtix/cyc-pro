package cn.iocoder.yudao.module.booking.app.service.payment;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.app.controller.payment.vo.AppPaymentPrepayRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.PaymentDO;
import cn.iocoder.yudao.module.booking.dal.mysql.order.OrderMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.order.PaymentMapper;
import cn.iocoder.yudao.module.booking.enums.OrderStatusEnum;
import cn.iocoder.yudao.module.booking.enums.PaymentChannelEnum;
import cn.iocoder.yudao.module.booking.enums.PaymentStatusEnum;
import cn.iocoder.yudao.module.booking.framework.config.BookingWxPayProperties;
import cn.iocoder.yudao.module.booking.service.order.OrderService;
import cn.iocoder.yudao.module.booking.app.service.payment.wx.WxPayClient;
import cn.iocoder.yudao.module.booking.app.service.payment.wx.WxPayJsapiPrepayReq;
import cn.iocoder.yudao.module.booking.app.service.payment.wx.WxPayJsapiPrepayResp;
import cn.iocoder.yudao.module.booking.app.service.payment.wx.WxPayNotifyResult;
import cn.iocoder.yudao.module.system.api.social.SocialUserApi;
import cn.iocoder.yudao.module.system.api.social.dto.SocialUserRespDTO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.system.enums.social.SocialTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_NOT_OWNER;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_STATUS_NOT_ALLOWED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ORDER_TIMEOUT_CLOSED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.PAYMENT_AMOUNT_MISMATCH;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.PAYMENT_CREATE_FAILED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.PAYMENT_STATUS_ABNORMAL;

/**
 * 支付服务实现
 */
@Service
@Validated
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    @Resource
    private OrderMapper orderMapper;
    @Resource
    private PaymentMapper paymentMapper;
    @Resource
    private OrderService orderService;
    @Resource
    private WxPayClient wxPayClient;
    @Resource
    private BookingWxPayProperties wxPayProperties;
    @Resource
    private SocialUserApi socialUserApi;
    @Resource
    private MerchantService merchantService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppPaymentPrepayRespVO prepay(Long orderId) {
        OrderDO order = TenantUtils.executeIgnore(() -> orderMapper.selectById(orderId));
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null || !Objects.equals(userId, order.getUserId())) {
            throw exception(ORDER_NOT_OWNER);
        }
        if (order.getPayExpireAt() != null && order.getPayExpireAt().isBefore(LocalDateTime.now())) {
            orderService.closeTimeout(order.getId());
            throw exception(ORDER_TIMEOUT_CLOSED);
        }
        if (!OrderStatusEnum.CREATED.getStatus().equals(order.getStatus())) {
            throw exception(ORDER_STATUS_NOT_ALLOWED);
        }
        AppPaymentPrepayRespVO[] holder = new AppPaymentPrepayRespVO[1];
        TenantUtils.execute(order.getTenantId(), () -> holder[0] = doPrepay(order, userId));
        return holder[0];
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlePaySuccess(WxPayNotifyResult notify) {
        PaymentDO payment = TenantUtils.executeIgnore(() -> paymentMapper.selectByPayNo(notify.getPayNo()));
        if (payment == null) {
            throw exception(PAYMENT_STATUS_ABNORMAL);
        }
        if (PaymentStatusEnum.SUCCESS.getStatus().equals(payment.getStatus())) {
            return;
        }
        if (!PaymentStatusEnum.INIT.getStatus().equals(payment.getStatus())) {
            throw exception(PAYMENT_STATUS_ABNORMAL);
        }
        if (notify.getAmountFen() != null && notify.getAmountFen() > 0
                && !Objects.equals(notify.getAmountFen(), payment.getAmountFen())) {
            throw exception(PAYMENT_AMOUNT_MISMATCH);
        }
        TenantUtils.execute(payment.getTenantId(), () -> {
            PaymentDO update = new PaymentDO();
            update.setId(payment.getId());
            update.setStatus(PaymentStatusEnum.SUCCESS.getStatus());
            update.setTransactionId(notify.getTransactionId());
            update.setNotifyRaw(StrUtil.sub(notify.getRawBody(), 0, 4000));
            update.setPaidAt(LocalDateTime.now());
            paymentMapper.updateById(update);
            orderService.confirmPaid(payment.getOrderId());
        });
    }

    /**
     * 租户上下文内发起预支付
     *
     * @param order  订单
     * @param userId 用户
     * @return 调起参数
     */
    private AppPaymentPrepayRespVO doPrepay(OrderDO order, Long userId) {
        PaymentDO payment = paymentMapper.selectByOrderId(order.getId());
        if (payment == null) {
            payment = new PaymentDO();
            payment.setOrderId(order.getId());
            payment.setOrderNo(order.getOrderNo());
            payment.setMerchantId(order.getMerchantId());
            payment.setShopId(order.getShopId());
            payment.setPayNo("P" + order.getOrderNo());
            payment.setChannel(PaymentChannelEnum.WECHAT.getChannel());
            payment.setAmountFen(order.getPayAmountFen());
            payment.setStatus(PaymentStatusEnum.INIT.getStatus());
            paymentMapper.insert(payment);
        } else if (PaymentStatusEnum.SUCCESS.getStatus().equals(payment.getStatus())) {
            throw exception(ORDER_STATUS_NOT_ALLOWED);
        } else if (PaymentStatusEnum.CLOSED.getStatus().equals(payment.getStatus())) {
            throw exception(ORDER_TIMEOUT_CLOSED);
        }
        String openid = resolveOpenid(userId);
        MerchantDO merchant = order.getMerchantId() != null
                ? merchantService.getRequired(order.getMerchantId())
                : merchantService.getByTenantId(order.getTenantId());
        String mchId = merchant != null && StrUtil.isNotBlank(merchant.getWxMchId())
                ? merchant.getWxMchId() : wxPayProperties.getMchId();
        WxPayJsapiPrepayReq req = new WxPayJsapiPrepayReq();
        req.setAppId(wxPayProperties.getAppId());
        req.setMchId(mchId);
        req.setDescription("房间预约-" + order.getOrderNo());
        req.setPayNo(payment.getPayNo());
        req.setAmountFen(order.getPayAmountFen());
        req.setOpenid(openid);
        req.setNotifyUrl(wxPayProperties.getNotifyUrl());
        WxPayJsapiPrepayResp wxResp = wxPayClient.jsapiPrepay(req);
        PaymentDO update = new PaymentDO();
        update.setId(payment.getId());
        update.setPrepayId(wxResp.getPrepayId());
        paymentMapper.updateById(update);
        AppPaymentPrepayRespVO respVO = new AppPaymentPrepayRespVO();
        respVO.setTimeStamp(wxResp.getTimeStamp());
        respVO.setNonceStr(wxResp.getNonceStr());
        respVO.setPackageValue(wxResp.getPackageValue());
        respVO.setSignType(wxResp.getSignType());
        respVO.setPaySign(wxResp.getPaySign());
        respVO.setMock(wxPayProperties.isMock());
        return respVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void mockConfirm(Long orderId) {
        // 1. 仅 mock 开关打开时可用
        if (!wxPayProperties.isMock()) {
            throw exception(PAYMENT_CREATE_FAILED);
        }
        OrderDO order = TenantUtils.executeIgnore(() -> orderMapper.selectById(orderId));
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null || !Objects.equals(userId, order.getUserId())) {
            throw exception(ORDER_NOT_OWNER);
        }
        if (order.getPayExpireAt() != null && order.getPayExpireAt().isBefore(LocalDateTime.now())) {
            orderService.closeTimeout(order.getId());
            throw exception(ORDER_TIMEOUT_CLOSED);
        }
        if (!OrderStatusEnum.CREATED.getStatus().equals(order.getStatus())) {
            throw exception(ORDER_STATUS_NOT_ALLOWED);
        }
        // 2. 租户上下文内写支付单并模拟回调
        TenantUtils.execute(order.getTenantId(), () -> doMockConfirm(order));
    }

    /**
     * mock 确认：保证有 INIT 支付单后走与微信回调相同的成功路径
     *
     * @param order 订单
     */
    private void doMockConfirm(OrderDO order) {
        // 1. 没有支付单则补一条 INIT
        PaymentDO payment = paymentMapper.selectByOrderId(order.getId());
        if (payment == null) {
            payment = new PaymentDO();
            payment.setOrderId(order.getId());
            payment.setOrderNo(order.getOrderNo());
            payment.setMerchantId(order.getMerchantId());
            payment.setShopId(order.getShopId());
            payment.setPayNo("P" + order.getOrderNo());
            payment.setChannel(PaymentChannelEnum.WECHAT.getChannel());
            payment.setAmountFen(order.getPayAmountFen());
            payment.setStatus(PaymentStatusEnum.INIT.getStatus());
            paymentMapper.insert(payment);
        }
        if (PaymentStatusEnum.SUCCESS.getStatus().equals(payment.getStatus())) {
            // 2. 已成功则幂等返回
            return;
        }
        // 3. 模拟微信支付成功回调
        WxPayNotifyResult notify = new WxPayNotifyResult();
        notify.setPayNo(payment.getPayNo());
        notify.setTransactionId("mock_" + payment.getPayNo());
        notify.setAmountFen(payment.getAmountFen());
        notify.setSuccess(true);
        notify.setRawBody("{\"mock\":true}");
        handlePaySuccess(notify);
    }

    /**
     * 取微信 openid；mock 模式允许占位
     *
     * @param userId 用户编号
     * @return openid
     */
    private String resolveOpenid(Long userId) {
        SocialUserRespDTO socialUser = socialUserApi.getSocialUserByUserId(
                UserTypeEnum.MEMBER.getValue(), userId, SocialTypeEnum.WECHAT_MINI_PROGRAM.getType());
        if (socialUser != null && StrUtil.isNotBlank(socialUser.getOpenid())) {
            return socialUser.getOpenid();
        }
        if (wxPayProperties.isMock()) {
            return "mock-openid";
        }
        throw exception(PAYMENT_CREATE_FAILED);
    }

}
