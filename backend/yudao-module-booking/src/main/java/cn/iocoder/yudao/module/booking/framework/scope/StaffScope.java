package cn.iocoder.yudao.module.booking.framework.scope;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 管理端子账号数据范围：租户全量 / 商户 / 店铺
 */
@Data
@AllArgsConstructor
public class StaffScope {

    public enum Level {
        /** 租户管理员等：本租户全部 */
        TENANT,
        /** 商户管理员：仅本商户 */
        MERCHANT,
        /** 店长：仅本店 */
        SHOP
    }

    private final Level level;
    private final Long merchantId;
    private final Long shopId;

    public static StaffScope tenantWide() {
        return new StaffScope(Level.TENANT, null, null);
    }

    public static StaffScope merchant(Long merchantId) {
        return new StaffScope(Level.MERCHANT, merchantId, null);
    }

    public static StaffScope shop(Long merchantId, Long shopId) {
        return new StaffScope(Level.SHOP, merchantId, shopId);
    }

    public boolean isTenantWide() {
        return level == Level.TENANT;
    }

}
