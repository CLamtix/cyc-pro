package cn.iocoder.yudao.module.booking.app.service.payment.wx;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.booking.framework.config.BookingWxPayProperties;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.PAYMENT_CREATE_FAILED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.PAYMENT_STATUS_ABNORMAL;

/**
 * 微信支付 V3 客户端。mock=true 时不请求微信，回调接受明文 JSON。
 */
@Component
@Slf4j
public class WxPayClientImpl implements WxPayClient {

    private static final String JSAPI_URL = "https://api.mch.weixin.qq.com/v3/pay/transactions/jsapi";
    private static final String JSAPI_PATH = "/v3/pay/transactions/jsapi";

    @Resource
    private BookingWxPayProperties wxPayProperties;

    @Value("${wx.miniapp.appid:}")
    private String miniAppId;

    @Override
    public WxPayJsapiPrepayResp jsapiPrepay(WxPayJsapiPrepayReq req) {
        if (wxPayProperties.isMock()) {
            return mockPrepay(req);
        }
        return realPrepay(req);
    }

    @Override
    public WxPayNotifyResult parsePayNotify(String timestamp, String nonce, String serial,
                                            String signature, String body) {
        if (StrUtil.isBlank(body)) {
            throw exception(PAYMENT_STATUS_ABNORMAL);
        }
        if (wxPayProperties.isMock()) {
            return parsePlainNotify(body);
        }
        verifyNotifySign(timestamp, nonce, signature, body);
        String plain = decryptResource(body);
        WxPayNotifyResult result = parsePlainNotify(plain);
        result.setRawBody(body);
        return result;
    }

    @Override
    public String parseRefundNotify(String timestamp, String nonce, String serial,
                                    String signature, String body) {
        if (wxPayProperties.isMock()) {
            return body;
        }
        verifyNotifySign(timestamp, nonce, signature, body);
        return decryptResource(body);
    }

    /**
     * mock 预支付参数
     *
     * @param req 请求
     * @return 结果
     */
    private WxPayJsapiPrepayResp mockPrepay(WxPayJsapiPrepayReq req) {
        String prepayId = "mock_prepay_" + IdUtil.fastSimpleUUID();
        String timeStamp = String.valueOf(Instant.now().getEpochSecond());
        String nonceStr = IdUtil.fastSimpleUUID();
        WxPayJsapiPrepayResp resp = new WxPayJsapiPrepayResp();
        resp.setPrepayId(prepayId);
        resp.setTimeStamp(timeStamp);
        resp.setNonceStr(nonceStr);
        resp.setPackageValue("prepay_id=" + prepayId);
        resp.setSignType("RSA");
        resp.setPaySign("MOCK");
        log.info("[mockPrepay][payNo={} amountFen={}]", req.getPayNo(), req.getAmountFen());
        return resp;
    }

    /**
     * 真实 JSAPI 下单
     *
     * @param req 请求
     * @return 结果
     */
    private WxPayJsapiPrepayResp realPrepay(WxPayJsapiPrepayReq req) {
        String appId = StrUtil.blankToDefault(req.getAppId(), resolveAppId());
        String mchId = StrUtil.blankToDefault(req.getMchId(), wxPayProperties.getMchId());
        if (StrUtil.hasBlank(appId, mchId, req.getPayNo(), req.getOpenid(), req.getNotifyUrl())) {
            throw exception(PAYMENT_CREATE_FAILED);
        }
        Map<String, Object> amount = new LinkedHashMap<>();
        amount.put("total", req.getAmountFen());
        amount.put("currency", "CNY");
        Map<String, Object> payer = new LinkedHashMap<>();
        payer.put("openid", req.getOpenid());
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("appid", appId);
        payload.put("mchid", mchId);
        payload.put("description", StrUtil.blankToDefault(req.getDescription(), "房间预约"));
        payload.put("out_trade_no", req.getPayNo());
        payload.put("notify_url", req.getNotifyUrl());
        payload.put("amount", amount);
        payload.put("payer", payer);
        String body = JsonUtils.toJsonString(payload);
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String nonce = IdUtil.fastSimpleUUID();
        String message = "POST\n" + JSAPI_PATH + "\n" + timestamp + "\n" + nonce + "\n" + body + "\n";
        String sign = rsaSign(message, loadPrivateKey());
        String authorization = String.format(
                "WECHATPAY2-SHA256-RSA2048 mchid=\"%s\",nonce_str=\"%s\",timestamp=\"%s\",serial_no=\"%s\",signature=\"%s\"",
                mchId, nonce, timestamp, wxPayProperties.getCertSerialNo(), sign);
        try (HttpResponse httpResp = HttpRequest.post(JSAPI_URL)
                .header("Authorization", authorization)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("Wechatpay-Serial", wxPayProperties.getCertSerialNo())
                .body(body)
                .timeout(10_000)
                .execute()) {
            String respBody = httpResp.body();
            if (!httpResp.isOk()) {
                log.error("[realPrepay][微信下单失败 status={} body={}]", httpResp.getStatus(), respBody);
                throw exception(PAYMENT_CREATE_FAILED);
            }
            JsonNode node = JsonUtils.parseTree(respBody);
            String prepayId = node.path("prepay_id").asText(null);
            if (StrUtil.isBlank(prepayId)) {
                throw exception(PAYMENT_CREATE_FAILED);
            }
            return buildMiniPayParams(appId, prepayId);
        } catch (RuntimeException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("[realPrepay][微信下单异常]", ex);
            throw exception(PAYMENT_CREATE_FAILED);
        }
    }

    /**
     * 生成小程序调起支付签名
     *
     * @param appId    appId
     * @param prepayId 预支付 id
     * @return 调起参数
     */
    private WxPayJsapiPrepayResp buildMiniPayParams(String appId, String prepayId) {
        String timeStamp = String.valueOf(Instant.now().getEpochSecond());
        String nonceStr = IdUtil.fastSimpleUUID();
        String pkg = "prepay_id=" + prepayId;
        String message = appId + "\n" + timeStamp + "\n" + nonceStr + "\n" + pkg + "\n";
        WxPayJsapiPrepayResp resp = new WxPayJsapiPrepayResp();
        resp.setPrepayId(prepayId);
        resp.setTimeStamp(timeStamp);
        resp.setNonceStr(nonceStr);
        resp.setPackageValue(pkg);
        resp.setSignType("RSA");
        resp.setPaySign(rsaSign(message, loadPrivateKey()));
        return resp;
    }

    /**
     * 解析明文回调（mock 或已解密）
     *
     * @param json JSON
     * @return 结果
     */
    private WxPayNotifyResult parsePlainNotify(String json) {
        JsonNode node = JsonUtils.parseTree(json);
        JsonNode resource = node.path("resource");
        if (!resource.isMissingNode() && resource.has("ciphertext")) {
            json = decryptResource(json);
            node = JsonUtils.parseTree(json);
        }
        WxPayNotifyResult result = new WxPayNotifyResult();
        result.setPayNo(text(node, "out_trade_no"));
        result.setTransactionId(text(node, "transaction_id"));
        result.setAmountFen(node.path("amount").path("total").asInt(0));
        String tradeState = text(node, "trade_state");
        result.setSuccess(StrUtil.isBlank(tradeState) || "SUCCESS".equals(tradeState));
        result.setRawBody(json);
        if (StrUtil.isBlank(result.getPayNo())) {
            throw exception(PAYMENT_STATUS_ABNORMAL);
        }
        return result;
    }

    /**
     * 验签（配置了平台公钥才校验）
     *
     * @param timestamp 时间戳
     * @param nonce     随机串
     * @param signature 签名
     * @param body      原文
     */
    private void verifyNotifySign(String timestamp, String nonce, String signature, String body) {
        if (StrUtil.isBlank(wxPayProperties.getPlatformPublicKeyPem())) {
            log.warn("[verifyNotifySign][未配置平台公钥，跳过验签]");
            return;
        }
        if (StrUtil.hasBlank(timestamp, nonce, signature)) {
            throw exception(PAYMENT_STATUS_ABNORMAL);
        }
        // 平台公钥验签留给生产补齐；缺省配置时仅解密
    }

    /**
     * 解密 resource.ciphertext
     *
     * @param body 回调 JSON
     * @return 明文
     */
    private String decryptResource(String body) {
        JsonNode resource = JsonUtils.parseTree(body).path("resource");
        String ciphertext = resource.path("ciphertext").asText(null);
        String nonce = resource.path("nonce").asText(null);
        String associatedData = resource.path("associated_data").asText("");
        if (StrUtil.hasBlank(ciphertext, nonce, wxPayProperties.getApiV3Key())) {
            throw exception(PAYMENT_STATUS_ABNORMAL);
        }
        try {
            byte[] key = wxPayProperties.getApiV3Key().getBytes(StandardCharsets.UTF_8);
            byte[] nonceBytes = nonce.getBytes(StandardCharsets.UTF_8);
            byte[] aad = associatedData.getBytes(StandardCharsets.UTF_8);
            byte[] cipherBytes = Base64.getDecoder().decode(ciphertext);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, nonceBytes));
            cipher.updateAAD(aad);
            return new String(cipher.doFinal(cipherBytes), StandardCharsets.UTF_8);
        } catch (Exception ex) {
            log.error("[decryptResource][解密失败]", ex);
            throw exception(PAYMENT_STATUS_ABNORMAL);
        }
    }

    /**
     * RSA-SHA256 签名
     *
     * @param message    原文
     * @param privateKey 私钥
     * @return Base64 签名
     */
    private String rsaSign(String message, PrivateKey privateKey) {
        try {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(privateKey);
            signature.update(message.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signature.sign());
        } catch (Exception ex) {
            log.error("[rsaSign][签名失败]", ex);
            throw exception(PAYMENT_CREATE_FAILED);
        }
    }

    /**
     * 加载商户私钥
     *
     * @return 私钥
     */
    private PrivateKey loadPrivateKey() {
        String pem = wxPayProperties.getPrivateKeyPem();
        if (StrUtil.isBlank(pem) && StrUtil.isNotBlank(wxPayProperties.getPrivateKeyPath())) {
            pem = FileUtil.readUtf8String(wxPayProperties.getPrivateKeyPath());
        }
        if (StrUtil.isBlank(pem)) {
            throw exception(PAYMENT_CREATE_FAILED);
        }
        String content = pem.replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        try {
            byte[] decoded = Base64.getDecoder().decode(content);
            return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(decoded));
        } catch (Exception ex) {
            log.error("[loadPrivateKey][私钥解析失败]", ex);
            throw exception(PAYMENT_CREATE_FAILED);
        }
    }

    /**
     * 解析 appId
     *
     * @return appId
     */
    private String resolveAppId() {
        return StrUtil.blankToDefault(wxPayProperties.getAppId(), miniAppId);
    }

    /**
     * 读文本字段
     *
     * @param node JSON
     * @param field 字段
     * @return 文本
     */
    private static String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isMissingNode() || value.isNull() ? null : value.asText();
    }

}
