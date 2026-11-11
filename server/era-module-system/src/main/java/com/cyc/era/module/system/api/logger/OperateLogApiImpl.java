package com.cyc.era.module.system.api.logger;

import com.cyc.era.framework.common.pojo.PageResult;
import com.cyc.era.framework.common.util.collection.CollectionUtils;
import com.cyc.era.framework.common.util.object.BeanUtils;
import com.cyc.era.framework.common.biz.system.logger.dto.OperateLogCreateReqDTO;
import com.cyc.era.module.system.api.logger.dto.OperateLogPageReqDTO;
import com.cyc.era.module.system.api.logger.dto.OperateLogRespDTO;
import com.cyc.era.module.system.dal.dataobject.logger.OperateLogDO;
import com.cyc.era.module.system.dal.dataobject.user.AdminUserDO;
import com.cyc.era.module.system.service.logger.OperateLogService;
import com.cyc.era.module.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Map;

/**
 * 操作日志 API 实现类
 *
 * @author era
 */
@Service
@Validated
public class OperateLogApiImpl implements OperateLogApi {

    @Resource
    private OperateLogService operateLogService;
    @Resource
    private AdminUserService adminUserService;

    @Override
    public void createOperateLog(OperateLogCreateReqDTO createReqDTO) {
        operateLogService.createOperateLog(createReqDTO);
    }

    @Override
    public PageResult<OperateLogRespDTO> getOperateLogPage(OperateLogPageReqDTO pageReqDTO) {
        PageResult<OperateLogDO> operateLogPage = operateLogService.getOperateLogPage(pageReqDTO);
        Map<Long, AdminUserDO> userMap = adminUserService.getUserMap(
                CollectionUtils.convertList(operateLogPage.getList(), OperateLogDO::getUserId));
        return BeanUtils.toBean(operateLogPage, OperateLogRespDTO.class, dto -> {
            AdminUserDO user = userMap.get(dto.getUserId());
            if (user != null) {
                dto.setUserName(user.getNickname());
            }
        });
    }

}
