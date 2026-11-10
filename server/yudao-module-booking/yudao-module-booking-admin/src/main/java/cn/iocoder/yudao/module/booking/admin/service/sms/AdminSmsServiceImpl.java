package cn.iocoder.yudao.module.booking.admin.service.sms;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantSmsLogPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantSmsLogRespVO;
import cn.iocoder.yudao.module.system.dal.dataobject.sms.SmsLogDO;
import cn.iocoder.yudao.module.system.dal.mysql.sms.SmsLogMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理端短信：本企业业务短信记录
 */
@Service
@Validated
public class AdminSmsServiceImpl implements AdminSmsService {

    @Resource
    private SmsLogMapper smsLogMapper;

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

}
