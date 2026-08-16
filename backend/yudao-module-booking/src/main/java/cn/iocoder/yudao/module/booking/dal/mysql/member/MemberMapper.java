package cn.iocoder.yudao.module.booking.dal.mysql.member;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantMemberPageReqVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;

/**
 * 企业会员 Mapper
 */
@Mapper
public interface MemberMapper extends BaseMapperX<MemberDO> {

    /**
     * 按商户 + 用户查询会员
     *
     * @param merchantId 商户编号
     * @param userId     C 端用户编号
     * @return 会员档案
     */
    default MemberDO selectByMerchantIdAndUserId(Long merchantId, Long userId) {
        return selectOne(MemberDO::getMerchantId, merchantId, MemberDO::getUserId, userId);
    }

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
