package cn.iocoder.yudao.module.booking.admin.service.cs;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsSessionPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantCsSessionRespVO;
import cn.iocoder.yudao.module.booking.admin.dal.mysql.cs.AdminCsSessionMapper;
import cn.iocoder.yudao.module.booking.dal.dataobject.cs.CsSessionDO;
import cn.iocoder.yudao.module.booking.framework.scope.StaffScopeService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 管理端客服会话服务实现
 */
@Service
@Validated
@Slf4j
public class AdminCsSessionServiceImpl implements AdminCsSessionService {

    @Resource
    private AdminCsSessionMapper csSessionMapper;
    @Resource
    private StaffScopeService staffScopeService;

    @Override
    public PageResult<MerchantCsSessionRespVO> getMerchantPage(MerchantCsSessionPageReqVO reqVO) {
        Long[] filter = staffScopeService.applyFilter(reqVO.getMerchantId(), reqVO.getShopId());
        reqVO.setMerchantId(filter[0]);
        reqVO.setShopId(filter[1]);
        PageResult<CsSessionDO> page = csSessionMapper.selectMerchantPage(reqVO);
        List<MerchantCsSessionRespVO> list = page.getList() == null ? Collections.emptyList()
                : page.getList().stream()
                .map(item -> BeanUtils.toBean(item, MerchantCsSessionRespVO.class))
                .collect(Collectors.toList());
        return new PageResult<>(list, page.getTotal());
    }

}
