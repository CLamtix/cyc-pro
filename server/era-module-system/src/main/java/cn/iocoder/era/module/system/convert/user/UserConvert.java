package cn.iocoder.era.module.system.convert.user;

import cn.iocoder.era.framework.common.util.object.BeanUtils;
import cn.iocoder.era.module.system.controller.admin.permission.vo.role.RoleSimpleRespVO;
import cn.iocoder.era.module.system.controller.admin.user.vo.profile.UserProfileRespVO;
import cn.iocoder.era.module.system.controller.admin.user.vo.user.UserRespVO;
import cn.iocoder.era.module.system.controller.admin.user.vo.user.UserSimpleRespVO;
import cn.iocoder.era.module.system.dal.dataobject.permission.RoleDO;
import cn.iocoder.era.module.system.dal.dataobject.user.AdminUserDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface UserConvert {

    UserConvert INSTANCE = Mappers.getMapper(UserConvert.class);

    default List<UserRespVO> convertList(List<AdminUserDO> list) {
        return BeanUtils.toBean(list, UserRespVO.class);
    }

    default UserRespVO convert(AdminUserDO user) {
        return BeanUtils.toBean(user, UserRespVO.class);
    }

    default List<UserSimpleRespVO> convertSimpleList(List<AdminUserDO> list) {
        return BeanUtils.toBean(list, UserSimpleRespVO.class);
    }

    default UserProfileRespVO convert(AdminUserDO user, List<RoleDO> userRoles) {
        UserProfileRespVO userVO = BeanUtils.toBean(user, UserProfileRespVO.class);
        userVO.setRoles(BeanUtils.toBean(userRoles, RoleSimpleRespVO.class));
        return userVO;
    }

}
