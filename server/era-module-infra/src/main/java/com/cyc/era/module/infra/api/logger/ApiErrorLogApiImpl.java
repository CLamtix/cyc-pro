package com.cyc.era.module.infra.api.logger;

import com.cyc.era.framework.common.biz.infra.logger.ApiErrorLogCommonApi;
import com.cyc.era.framework.common.biz.infra.logger.dto.ApiErrorLogCreateReqDTO;
import com.cyc.era.module.infra.service.logger.ApiErrorLogService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

/**
 * API 访问日志的 API 接口
 *
 * @author era
 */
@Service
@Validated
public class ApiErrorLogApiImpl implements ApiErrorLogCommonApi {

    @Resource
    private ApiErrorLogService apiErrorLogService;

    @Override
    public void createApiErrorLog(ApiErrorLogCreateReqDTO createDTO) {
        apiErrorLogService.createApiErrorLog(createDTO);
    }

}
