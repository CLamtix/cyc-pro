package com.cyc.module.system.dal.mysql.mail;

import cn.hutool.core.util.StrUtil;
import com.cyc.framework.common.pojo.PageResult;
import com.cyc.framework.mybatis.core.mapper.BaseMapperX;
import com.cyc.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.cyc.framework.mybatis.core.util.MyBatisUtils;
import com.cyc.module.system.controller.admin.mail.vo.log.MailLogPageReqVO;
import com.cyc.module.system.dal.dataobject.mail.MailLogDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MailLogMapper extends BaseMapperX<MailLogDO> {

    default PageResult<MailLogDO> selectPage(MailLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MailLogDO>()
                .eqIfPresent(MailLogDO::getUserId, reqVO.getUserId())
                .eqIfPresent(MailLogDO::getUserType, reqVO.getUserType())
                .eqIfPresent(MailLogDO::getAccountId, reqVO.getAccountId())
                .eqIfPresent(MailLogDO::getTemplateId, reqVO.getTemplateId())
                .eqIfPresent(MailLogDO::getSendStatus, reqVO.getSendStatus())
                .betweenIfPresent(MailLogDO::getSendTime, reqVO.getSendTime())
                .apply(StrUtil.isNotBlank(reqVO.getToMail()),
                        MyBatisUtils.findInSet("to_mails"), reqVO.getToMail())
                .orderByDesc(MailLogDO::getId));
    }

}
