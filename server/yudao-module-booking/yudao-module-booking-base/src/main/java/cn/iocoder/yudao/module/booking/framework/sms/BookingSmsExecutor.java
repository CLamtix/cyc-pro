package cn.iocoder.yudao.module.booking.framework.sms;

import cn.iocoder.yudao.module.system.mq.message.sms.SmsSendMessage;
import cn.iocoder.yudao.module.system.service.sms.SmsSendService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 业务短信异步发送：封装 SmsSendService，不走 MQ
 */
@Component
@Slf4j
public class BookingSmsExecutor {

    @Resource
    private SmsSendService smsSendService;

    /**
     * 异步发送单条短信（写 system_sms_log 后由 Spring Event 真正下发）
     *
     * @param mobile        手机号
     * @param userId        用户编号，可空
     * @param userType      用户类型，可空
     * @param templateCode  模板编码
     * @param templateParams 模板参数
     */
    @Async
    public void sendAsync(String mobile, Long userId, Integer userType,
                          String templateCode, Map<String, Object> templateParams) {
        try {
            Long logId = smsSendService.sendSingleSms(mobile, userId, userType, templateCode, templateParams);
            log.info("[sendAsync][已提交 template={} mobile={} logId={}]", templateCode, mobile, logId);
        } catch (Exception ex) {
            log.error("[sendAsync][发送失败 template={} mobile={}]", templateCode, mobile, ex);
        }
    }

    /**
     * 同步重试（Job 使用）：直接调用 doSendSms
     *
     * @param message 发送消息
     */
    public void retry(SmsSendMessage message) {
        smsSendService.doSendSms(message);
    }

}
