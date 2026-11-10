package cn.iocoder.yudao.module.booking.admin.service.cs;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsMessageCreateReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsMessagePageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsMessageRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.cs.CsMessageDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.cs.CsSessionDO;
import cn.iocoder.yudao.module.booking.dal.mysql.cs.CsMessageMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.cs.CsSessionMapper;
import cn.iocoder.yudao.module.booking.enums.CsMsgTypeEnum;
import cn.iocoder.yudao.module.booking.enums.CsSenderTypeEnum;
import cn.iocoder.yudao.module.booking.enums.CsSessionStatusEnum;
import cn.iocoder.yudao.module.booking.service.cs.CsSessionService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.CS_SESSION_CLOSED;

/**
 * 管理端客服消息服务实现
 */
@Service
@Validated
@Slf4j
public class AdminCsMessageServiceImpl implements AdminCsMessageService {

    @Resource
    private CsMessageMapper csMessageMapper;
    @Resource
    private CsSessionMapper csSessionMapper;
    @Resource
    private CsSessionService csSessionService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MerchantCsMessageRespVO createStaffMessage(MerchantCsMessageCreateReqVO reqVO) {
        CsSessionDO session = requireOpenSession(reqVO.getSessionId());
        Long staffId = SecurityFrameworkUtils.getLoginUserId();
        if (session.getStaffId() == null) {
            CsSessionDO claim = new CsSessionDO();
            claim.setId(session.getId());
            claim.setStaffId(staffId);
            csSessionMapper.updateById(claim);
        }
        CsMessageDO message = insertMessage(session, CsSenderTypeEnum.STAFF.getType(), staffId,
                reqVO.getMsgType(), reqVO.getContent());
        return BeanUtils.toBean(message, MerchantCsMessageRespVO.class);
    }

    @Override
    public PageResult<MerchantCsMessageRespVO> getMerchantPage(MerchantCsMessagePageReqVO reqVO) {
        csSessionService.getRequired(reqVO.getSessionId());
        PageResult<CsMessageDO> page = csMessageMapper.selectPageBySessionId(reqVO, reqVO.getSessionId());
        List<MerchantCsMessageRespVO> list = page.getList() == null ? Collections.emptyList()
                : page.getList().stream()
                .map(item -> BeanUtils.toBean(item, MerchantCsMessageRespVO.class))
                .collect(Collectors.toList());
        return new PageResult<>(list, page.getTotal());
    }

    /**
     * 写消息并刷新会话 last_msg_at
     *
     * @param session    会话
     * @param senderType 发送方
     * @param senderId   发送人
     * @param msgType    类型
     * @param content    内容
     * @return 消息
     */
    private CsMessageDO insertMessage(CsSessionDO session, String senderType, Long senderId,
                                      String msgType, String content) {
        CsMessageDO message = new CsMessageDO();
        message.setSessionId(session.getId());
        message.setSenderType(senderType);
        message.setSenderId(senderId);
        message.setMsgType(CsMsgTypeEnum.normalize(msgType));
        message.setContent(content);
        csMessageMapper.insert(message);
        CsSessionDO update = new CsSessionDO();
        update.setId(session.getId());
        update.setLastMsgAt(LocalDateTime.now());
        csSessionMapper.updateById(update);
        return message;
    }

    /**
     * 会话必须存在且 OPEN
     *
     * @param sessionId 会话编号
     * @return 会话
     */
    private CsSessionDO requireOpenSession(Long sessionId) {
        CsSessionDO session = csSessionService.getRequired(sessionId);
        if (CsSessionStatusEnum.CLOSED.getStatus().equals(session.getStatus())) {
            throw exception(CS_SESSION_CLOSED);
        }
        return session;
    }

}
