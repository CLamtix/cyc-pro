package cn.iocoder.yudao.module.booking.dal.mysql.member;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 企业会员 Mapper
 */
@Mapper
public interface MemberMapper extends BaseMapperX<MemberDO> {

    /**
     * 按租户 + 用户查询会员
     *
     * @param tenantId 租户编号
     * @param userId   C 端用户编号
     * @return 会员档案
     */
    default MemberDO selectByTenantIdAndUserId(Long tenantId, Long userId) {
        return selectOne(MemberDO::getTenantId, tenantId, MemberDO::getUserId, userId);
    }

}
