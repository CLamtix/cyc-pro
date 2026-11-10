package cn.iocoder.yudao.module.booking.framework.scope;

import cn.iocoder.yudao.framework.common.biz.system.permission.PermissionCommonApi;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.enums.permission.RoleCodeEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.STAFF_SCOPE_DENIED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.STAFF_SCOPE_NOT_BOUND;

/**
 * 解析当前登录员工的商户/店铺数据范围
 */
@Service
public class StaffScopeService {

    @Resource
    private PermissionCommonApi permissionApi;
    @Resource
    private AdminUserApi adminUserApi;

    /**
     * 解析当前登录用户的数据范围
     *
     * @return 范围
     */
    public StaffScope getCurrent() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return StaffScope.tenantWide();
        }
        if (permissionApi.hasAnyRoles(userId,
                RoleCodeEnum.SUPER_ADMIN.getCode(), RoleCodeEnum.TENANT_ADMIN.getCode())) {
            return StaffScope.tenantWide();
        }
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        if (permissionApi.hasAnyRoles(userId, RoleCodeEnum.MERCHANT_ADMIN.getCode())) {
            if (user == null || user.getMerchantId() == null) {
                throw exception(STAFF_SCOPE_NOT_BOUND);
            }
            return StaffScope.merchant(user.getMerchantId());
        }
        if (permissionApi.hasAnyRoles(userId, RoleCodeEnum.SHOP_MANAGER.getCode())) {
            if (user == null || user.getShopId() == null) {
                throw exception(STAFF_SCOPE_NOT_BOUND);
            }
            return StaffScope.shop(user.getMerchantId(), user.getShopId());
        }
        // 其他自定义角色：不额外收紧（兼容旧账号）
        return StaffScope.tenantWide();
    }

    /**
     * 校验目标商户在当前范围内
     *
     * @param merchantId 商户编号
     */
    public void assertMerchantAccessible(Long merchantId) {
        StaffScope scope = getCurrent();
        if (scope.isTenantWide()) {
            return;
        }
        if (merchantId == null || !merchantId.equals(scope.getMerchantId())) {
            throw exception(STAFF_SCOPE_DENIED);
        }
    }

    /**
     * 校验目标店铺在当前范围内
     *
     * @param merchantId 商户编号（可空，店长时以 shop 为准）
     * @param shopId     店铺编号
     */
    public void assertShopAccessible(Long merchantId, Long shopId) {
        StaffScope scope = getCurrent();
        if (scope.isTenantWide()) {
            return;
        }
        if (scope.getLevel() == StaffScope.Level.MERCHANT) {
            if (merchantId == null || !merchantId.equals(scope.getMerchantId())) {
                throw exception(STAFF_SCOPE_DENIED);
            }
            return;
        }
        // SHOP
        if (shopId == null || !shopId.equals(scope.getShopId())) {
            throw exception(STAFF_SCOPE_DENIED);
        }
    }

    /**
     * 将范围强制写入筛选条件（列表查询用）
     *
     * @param merchantIdHolder 商户筛选（可被覆盖）
     * @param shopIdHolder     店铺筛选（可被覆盖）
     * @return [merchantId, shopId]，未限制则为原值
     */
    public Long[] applyFilter(Long merchantIdHolder, Long shopIdHolder) {
        StaffScope scope = getCurrent();
        if (scope.isTenantWide()) {
            return new Long[]{merchantIdHolder, shopIdHolder};
        }
        if (scope.getLevel() == StaffScope.Level.MERCHANT) {
            // 不允许跨商户查询
            if (merchantIdHolder != null && !merchantIdHolder.equals(scope.getMerchantId())) {
                throw exception(STAFF_SCOPE_DENIED);
            }
            return new Long[]{scope.getMerchantId(), shopIdHolder};
        }
        // SHOP：强制本店；若请求带了其它店则拒绝
        if (shopIdHolder != null && !shopIdHolder.equals(scope.getShopId())) {
            throw exception(STAFF_SCOPE_DENIED);
        }
        if (merchantIdHolder != null && scope.getMerchantId() != null
                && !merchantIdHolder.equals(scope.getMerchantId())) {
            throw exception(STAFF_SCOPE_DENIED);
        }
        return new Long[]{
                scope.getMerchantId() != null ? scope.getMerchantId() : merchantIdHolder,
                scope.getShopId()
        };
    }

}
