package cn.iocoder.yudao.module.booking.service.sms;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.core.KeyValue;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantSmsLogPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantSmsLogRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.mysql.order.OrderMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomMapper;
import cn.iocoder.yudao.module.booking.framework.config.BookingSmsProperties;
import cn.iocoder.yudao.module.booking.framework.sms.BookingSmsExecutor;
import cn.iocoder.yudao.module.system.api.sms.dto.code.SmsCodeSendReqDTO;
import cn.iocoder.yudao.module.system.api.sms.dto.code.SmsCodeUseReqDTO;
import cn.iocoder.yudao.module.system.dal.dataobject.sms.SmsLogDO;
import cn.iocoder.yudao.module.system.dal.dataobject.sms.SmsTemplateDO;
import cn.iocoder.yudao.module.system.dal.mysql.sms.SmsLogMapper;
import cn.iocoder.yudao.module.system.enums.sms.SmsSceneEnum;
import cn.iocoder.yudao.module.system.enums.sms.SmsSendStatusEnum;
import cn.iocoder.yudao.module.system.mq.message.sms.SmsSendMessage;
import cn.iocoder.yudao.module.system.service.sms.SmsCodeService;
import cn.iocoder.yudao.module.system.service.sms.SmsTemplateService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.SMS_CODE_ERROR;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.SMS_CODE_EXPIRED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.SMS_SEND_FAILED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.SMS_SEND_TOO_FREQUENT;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.SMS_CODE_EXCEED_SEND_MAXIMUM_QUANTITY_PER_DAY;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.SMS_CODE_NOT_FOUND;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.SMS_CODE_SEND_TOO_FAST;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.SMS_CODE_USED;

/**
 * 预约短信：验证码走 system_sms_code，业务通知写 system_sms_log
 */
@Service
@Validated
@Slf4j
public class BookingSmsServiceImpl implements BookingSmsService {

    public static final String TEMPLATE_ORDER_PAID = "booking-order-paid";

    private static final String FREQ_KEY = "booking:sms:freq:%s:%s";
    private static final String RETRY_KEY = "booking:sms:retry:%s";
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int RETRY_BATCH = 50;

    @Resource
    private SmsCodeService smsCodeService;
    @Resource
    private BookingSmsExecutor bookingSmsExecutor;
    @Resource
    private BookingSmsProperties bookingSmsProperties;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private OrderMapper orderMapper;
    @Resource
    private RoomMapper roomMapper;
    @Resource
    private SmsLogMapper smsLogMapper;
    @Resource
    private SmsTemplateService smsTemplateService;

    @Override
    public void sendSmsCode(String mobile, String scene) {
        // 1. 映射场景
        Integer sceneCode = resolveScene(scene);
        // 2. 转发 SmsCodeService（写 system_sms_code + 频控）
        SmsCodeSendReqDTO reqDTO = new SmsCodeSendReqDTO();
        reqDTO.setMobile(mobile);
        reqDTO.setScene(sceneCode);
        reqDTO.setCreateIp(clientIp());
        try {
            smsCodeService.sendSmsCode(reqDTO);
        } catch (ServiceException ex) {
            throw remapSmsCodeException(ex);
        }
    }

    @Override
    public void verifySmsCode(String mobile, String scene, String code) {
        // 1. 映射场景并核销
        Integer sceneCode = resolveScene(scene);
        SmsCodeUseReqDTO reqDTO = new SmsCodeUseReqDTO();
        reqDTO.setMobile(mobile);
        reqDTO.setScene(sceneCode);
        reqDTO.setCode(code);
        reqDTO.setUsedIp(clientIp());
        try {
            smsCodeService.useSmsCode(reqDTO);
        } catch (ServiceException ex) {
            throw remapSmsCodeException(ex);
        }
    }

    @Override
    public void sendOrderPaid(Long orderId) {
        // 1. 加载订单
        OrderDO order = orderMapper.selectById(orderId);
        if (order == null) {
            log.warn("[sendOrderPaid][订单不存在 orderId={}]", orderId);
            return;
        }
        if (StrUtil.isBlank(order.getContactMobile())) {
            log.warn("[sendOrderPaid][无联系手机 orderId={}]", orderId);
            return;
        }
        // 2. 组装模板参数
        RoomDO room = order.getRoomId() == null ? null : roomMapper.selectById(order.getRoomId());
        Map<String, Object> params = new HashMap<>();
        params.put("roomName", room != null && StrUtil.isNotBlank(room.getName()) ? room.getName() : "房间");
        params.put("startAt", formatTime(order.getStartAt()));
        params.put("endAt", formatTime(order.getEndAt()));
        params.put("orderNo", StrUtil.blankToDefault(order.getOrderNo(), String.valueOf(order.getId())));
        if (order.getTenantId() != null) {
            params.put("tenantId", String.valueOf(order.getTenantId()));
        }
        // 3. 频控后异步发送
        sendNotify(order.getContactMobile(), order.getUserId(), UserTypeEnum.MEMBER.getValue(),
                TEMPLATE_ORDER_PAID, params);
    }

    @Override
    public int retryFailedLogs() {
        LocalDateTime initExpire = LocalDateTime.now().minusSeconds(bookingSmsProperties.getRetryInitSeconds());
        LocalDateTime since = LocalDateTime.now().minusHours(24);
        List<SmsLogDO> logs = smsLogMapper.selectList(new LambdaQueryWrapperX<SmsLogDO>()
                .in(SmsLogDO::getSendStatus, Arrays.asList(
                        SmsSendStatusEnum.FAILURE.getStatus(), SmsSendStatusEnum.INIT.getStatus()))
                .ge(SmsLogDO::getCreateTime, since)
                .orderByAsc(SmsLogDO::getId)
                .last("LIMIT " + RETRY_BATCH));
        if (CollUtil.isEmpty(logs)) {
            return 0;
        }
        int retried = 0;
        for (SmsLogDO smsLog : logs) {
            try {
                if (!shouldRetry(smsLog, initExpire)) {
                    continue;
                }
                if (!incrRetryAllowed(smsLog.getId())) {
                    continue;
                }
                bookingSmsExecutor.retry(toSendMessage(smsLog));
                retried++;
            } catch (Exception ex) {
                log.error("[retryFailedLogs][重试失败 logId={}]", smsLog.getId(), ex);
            }
        }
        return retried;
    }

    @Override
    public PageResult<MerchantSmsLogRespVO> getMerchantLogPage(MerchantSmsLogPageReqVO reqVO) {
        // 1. 当前租户；system_sms_log 无租户字段，用参数 / 会员 / 订单手机收口
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        String tenantToken = "\"tenantId\":\"" + tenantId + "\"";
        PageResult<SmsLogDO> page = smsLogMapper.selectPage(reqVO, new LambdaQueryWrapperX<SmsLogDO>()
                .likeRightIfPresent(SmsLogDO::getTemplateCode, "booking-")
                .likeIfPresent(SmsLogDO::getMobile, reqVO.getMobile())
                .eqIfPresent(SmsLogDO::getTemplateCode, reqVO.getTemplateCode())
                .eqIfPresent(SmsLogDO::getSendStatus, reqVO.getSendStatus())
                .betweenIfPresent(SmsLogDO::getCreateTime, reqVO.getCreateTime())
                .and(w -> w.like(SmsLogDO::getTemplateParams, tenantToken)
                        .or().apply("user_id IN (SELECT user_id FROM rb_member WHERE tenant_id = {0} AND deleted = 0)",
                                tenantId)
                        .or().apply("mobile IN (SELECT DISTINCT contact_mobile FROM rb_order"
                                + " WHERE tenant_id = {0} AND deleted = 0 AND contact_mobile IS NOT NULL"
                                + " AND contact_mobile <> '')", tenantId))
                .orderByDesc(SmsLogDO::getId));
        if (CollUtil.isEmpty(page.getList())) {
            return PageResult.empty(page.getTotal());
        }
        // 2. 脱敏后返回
        List<MerchantSmsLogRespVO> list = new ArrayList<>(page.getList().size());
        for (SmsLogDO smsLog : page.getList()) {
            list.add(toMerchantLogResp(smsLog));
        }
        return new PageResult<>(list, page.getTotal());
    }

    /**
     * 短信日志转管理端 VO
     *
     * @param smsLog 日志
     * @return VO
     */
    private MerchantSmsLogRespVO toMerchantLogResp(SmsLogDO smsLog) {
        MerchantSmsLogRespVO respVO = new MerchantSmsLogRespVO();
        respVO.setId(smsLog.getId());
        respVO.setMobileMasked(StrUtil.isBlank(smsLog.getMobile())
                ? null : DesensitizedUtil.mobilePhone(smsLog.getMobile()));
        respVO.setUserId(smsLog.getUserId());
        respVO.setTemplateCode(smsLog.getTemplateCode());
        respVO.setTemplateContent(smsLog.getTemplateContent());
        respVO.setSendStatus(smsLog.getSendStatus());
        respVO.setSendTime(smsLog.getSendTime());
        respVO.setReceiveStatus(smsLog.getReceiveStatus());
        respVO.setReceiveTime(smsLog.getReceiveTime());
        respVO.setApiSendMsg(smsLog.getApiSendMsg());
        respVO.setCreateTime(smsLog.getCreateTime());
        return respVO;
    }

    /**
     * 频控后异步发送业务短信
     *
     * @param mobile         手机号
     * @param userId         用户编号
     * @param userType       用户类型
     * @param templateCode   模板
     * @param templateParams 参数
     */
    private void sendNotify(String mobile, Long userId, Integer userType,
                            String templateCode, Map<String, Object> templateParams) {
        String freqKey = String.format(FREQ_KEY, mobile, templateCode);
        Boolean first = stringRedisTemplate.opsForValue().setIfAbsent(
                freqKey, "1", Duration.ofSeconds(Math.max(1, bookingSmsProperties.getFreqSeconds())));
        if (Boolean.FALSE.equals(first)) {
            log.warn("[sendNotify][频控跳过 mobile={} template={}]", mobile, templateCode);
            return;
        }
        if (templateParams != null && !templateParams.containsKey("tenantId")) {
            Long tenantId = TenantContextHolder.getTenantId();
            if (tenantId != null) {
                templateParams.put("tenantId", String.valueOf(tenantId));
            }
        }
        bookingSmsExecutor.sendAsync(mobile, userId, userType, templateCode, templateParams);
    }

    /**
     * LOGIN 等字符串场景映射到 SmsSceneEnum
     *
     * @param scene 入参
     * @return 场景编号
     */
    private Integer resolveScene(String scene) {
        if (StrUtil.isBlank(scene) || StrUtil.equalsIgnoreCase(scene, "LOGIN")
                || StrUtil.equalsIgnoreCase(scene, SmsSceneEnum.MEMBER_LOGIN.name())
                || StrUtil.equals(scene, String.valueOf(SmsSceneEnum.MEMBER_LOGIN.getScene()))
                || StrUtil.equalsIgnoreCase(scene, SmsSceneEnum.MEMBER_LOGIN.getTemplateCode())) {
            return SmsSceneEnum.MEMBER_LOGIN.getScene();
        }
        throw exception(SMS_SEND_FAILED);
    }

    /**
     * 系统验证码错误码映射为 booking 2500x
     *
     * @param ex 系统异常
     * @return booking 异常
     */
    private ServiceException remapSmsCodeException(ServiceException ex) {
        Integer code = ex.getCode();
        if (Objects.equals(code, SMS_CODE_SEND_TOO_FAST.getCode())
                || Objects.equals(code, SMS_CODE_EXCEED_SEND_MAXIMUM_QUANTITY_PER_DAY.getCode())) {
            return exception(SMS_SEND_TOO_FREQUENT);
        }
        if (Objects.equals(code, cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.SMS_CODE_EXPIRED.getCode())) {
            return exception(SMS_CODE_EXPIRED);
        }
        if (Objects.equals(code, SMS_CODE_NOT_FOUND.getCode())
                || Objects.equals(code, SMS_CODE_USED.getCode())) {
            return exception(SMS_CODE_ERROR);
        }
        return exception(SMS_SEND_FAILED);
    }

    /**
     * INIT 需卡住一段时间；FAILURE 直接可重试
     *
     * @param smsLog     日志
     * @param initExpire INIT 截止时间
     * @return 是否重试
     */
    private boolean shouldRetry(SmsLogDO smsLog, LocalDateTime initExpire) {
        if (smsLog.getSendStatus() == null) {
            return false;
        }
        if (Objects.equals(smsLog.getSendStatus(), SmsSendStatusEnum.FAILURE.getStatus())) {
            return true;
        }
        if (Objects.equals(smsLog.getSendStatus(), SmsSendStatusEnum.INIT.getStatus())) {
            return smsLog.getCreateTime() != null && smsLog.getCreateTime().isBefore(initExpire);
        }
        return false;
    }

    /**
     * Redis 记录重试次数，超过上限则跳过
     *
     * @param logId 日志编号
     * @return 是否允许
     */
    private boolean incrRetryAllowed(Long logId) {
        String key = String.format(RETRY_KEY, logId);
        Long count = stringRedisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            stringRedisTemplate.expire(key, Duration.ofDays(2));
        }
        if (count != null && count > bookingSmsProperties.getMaxRetry()) {
            log.warn("[incrRetryAllowed][超过重试上限 logId={} count={}]", logId, count);
            return false;
        }
        return true;
    }

    /**
     * 用 system_sms_log 还原发送消息
     *
     * @param smsLog 日志
     * @return 发送消息
     */
    private SmsSendMessage toSendMessage(SmsLogDO smsLog) {
        List<KeyValue<String, Object>> params = new ArrayList<>();
        SmsTemplateDO template = StrUtil.isBlank(smsLog.getTemplateCode()) ? null
                : smsTemplateService.getSmsTemplateByCodeFromCache(smsLog.getTemplateCode());
        Map<String, Object> raw = smsLog.getTemplateParams();
        if (template != null && CollUtil.isNotEmpty(template.getParams())) {
            for (String key : template.getParams()) {
                params.add(new KeyValue<>(key, raw == null ? null : raw.get(key)));
            }
        } else if (raw != null) {
            raw.forEach((k, v) -> params.add(new KeyValue<>(k, v)));
        }
        SmsSendMessage message = new SmsSendMessage();
        message.setLogId(smsLog.getId());
        message.setMobile(smsLog.getMobile());
        message.setChannelId(smsLog.getChannelId());
        message.setApiTemplateId(smsLog.getApiTemplateId());
        message.setTemplateParams(params);
        return message;
    }

    private String clientIp() {
        return StrUtil.blankToDefault(ServletUtils.getClientIP(), "127.0.0.1");
    }

    private String formatTime(LocalDateTime time) {
        return time == null ? "" : TIME_FMT.format(time);
    }

}
