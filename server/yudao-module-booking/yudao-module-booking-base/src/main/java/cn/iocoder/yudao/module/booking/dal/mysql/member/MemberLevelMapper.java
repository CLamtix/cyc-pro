package cn.iocoder.yudao.module.booking.dal.mysql.member;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberLevelDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会员等级 Mapper
 */
@Mapper
public interface MemberLevelMapper extends BaseMapperX<MemberLevelDO> {

    /**
     * 按商户 + 等级编码查询
     *
     * @param merchantId 商户编号
     * @param levelCode  等级编码
     * @return 等级
     */
    default MemberLevelDO selectByMerchantIdAndLevelCode(Long merchantId, String levelCode) {
        return selectOne(MemberLevelDO::getMerchantId, merchantId, MemberLevelDO::getLevelCode, levelCode);
    }

}
