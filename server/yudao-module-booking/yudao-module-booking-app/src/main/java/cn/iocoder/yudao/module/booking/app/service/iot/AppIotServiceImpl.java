package cn.iocoder.yudao.module.booking.app.service.iot;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.HMac;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.app.controller.iot.vo.IotCallbackReqVO;
import cn.iocoder.yudao.module.booking.app.controller.iot.vo.IotHeartbeatReqVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.iot.IotDeviceDO;
import cn.iocoder.yudao.module.booking.dal.mysql.iot.IotDeviceMapper;
import cn.iocoder.yudao.module.booking.enums.IotOnlineStatusEnum;
import cn.iocoder.yudao.module.booking.framework.config.BookingIotProperties;
import cn.iocoder.yudao.module.booking.service.iot.IotService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.invalidParamException;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.IOT_DEVICE_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.SIGNATURE_INVALID;

/**
 * 设备回调服务实现
 */
@Service
@Validated
@Slf4j
public class AppIotServiceImpl implements AppIotService {

    @Resource
    private IotDeviceMapper iotDeviceMapper;
    @Resource
    private BookingIotProperties iotProperties;
    @Resource
    private IotService iotService;

    @Override
    @TenantIgnore
    public void handleCallback(String signature, String body) {
        // 1. 验签
        verifySignature(signature, body);
        IotCallbackReqVO reqVO = JsonUtils.parseObject(body, IotCallbackReqVO.class);
        if (reqVO == null || StrUtil.isBlank(reqVO.getRequestId())) {
            throw invalidParamException("requestId 不能为空");
        }
        boolean ok = reqVO.getOk() == null || Boolean.TRUE.equals(reqVO.getOk());
        iotService.onAck(reqVO.getRequestId(), ok, reqVO.getPayload());
    }

    @Override
    @TenantIgnore
    public void handleHeartbeat(String signature, String body) {
        // 1. 验签
        verifySignature(signature, body);
        IotHeartbeatReqVO reqVO = JsonUtils.parseObject(body, IotHeartbeatReqVO.class);
        if (reqVO == null || StrUtil.isBlank(reqVO.getDeviceSn())) {
            throw invalidParamException("deviceSn 不能为空");
        }
        // 2. 按 SN 更新在线状态
        IotDeviceDO device = iotDeviceMapper.selectByDeviceSn(reqVO.getDeviceSn());
        if (device == null) {
            throw exception(IOT_DEVICE_NOT_EXISTS);
        }
        boolean online = reqVO.getOnline() == null || Boolean.TRUE.equals(reqVO.getOnline());
        TenantUtils.execute(device.getTenantId(), () -> {
            IotDeviceDO update = new IotDeviceDO();
            update.setId(device.getId());
            update.setOnlineStatus(online ? IotOnlineStatusEnum.ONLINE.getStatus()
                    : IotOnlineStatusEnum.OFFLINE.getStatus());
            update.setLastHeartbeatAt(LocalDateTime.now());
            iotDeviceMapper.updateById(update);
        });
    }

    /**
     * HMAC-SHA256 验签，Header 为 hex
     *
     * @param signature 签名
     * @param body      原文
     */
    private void verifySignature(String signature, String body) {
        String secret = iotProperties.getCallbackSecret();
        if (StrUtil.isBlank(secret)) {
            throw exception(SIGNATURE_INVALID);
        }
        if (StrUtil.isBlank(body)) {
            throw exception(SIGNATURE_INVALID);
        }
        HMac hmac = SecureUtil.hmacSha256(secret.getBytes(StandardCharsets.UTF_8));
        String expect = hmac.digestHex(body).toLowerCase();
        if (StrUtil.isBlank(signature)
                || !MessageDigest.isEqual(expect.getBytes(StandardCharsets.UTF_8),
                signature.trim().toLowerCase().getBytes(StandardCharsets.UTF_8))) {
            throw exception(SIGNATURE_INVALID);
        }
    }

}
