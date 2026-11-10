package cn.iocoder.era.module.booking.admin.dal.mysql.member;

import cn.iocoder.era.framework.common.pojo.PageResult;
import cn.iocoder.era.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.era.module.booking.admin.controller.merchant.vo.MerchantMemberPageReqVO;
import cn.iocoder.era.module.booking.dal.dataobject.member.MemberDO;
import cn.iocoder.era.module.booking.dal.mysql.member.MemberMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;

/**
 * 管理端会员查询
 */
@Mapper
public interface AdminMemberMapper extends MemberMapper {

    /**
     * 管理端会员分页
     *
     * @param reqVO         筛选
     * @param mobileUserIds 按手机命中的用户编号，空表示不限制
     * @return 分页
     */
    default PageResult<MemberDO> selectMerchantPage(MerchantMemberPageReqVO reqVO, Collection<Long> mobileUserIds) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MemberDO>()
                .eqIfPresent(MemberDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(MemberDO::getUserId, reqVO.getUserId())
                .eqIfPresent(MemberDO::getStatus, reqVO.getStatus())
                .eqIfPresent(MemberDO::getLevelCode, reqVO.getLevelCode())
                .inIfPresent(MemberDO::getUserId, mobileUserIds)
                .orderByDesc(MemberDO::getId));
    }

}
