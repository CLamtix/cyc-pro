package cn.iocoder.yudao.module.booking.util;

import cn.hutool.core.util.RandomUtil;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.merchant.MerchantMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.shop.ShopMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.BOOKING_CODE_GENERATE_FAILED;

/**
 * 预约业务码生成：merchant_code / shop_code（及兼容期 merchant.tenant_code）
 * <p>merchant_code：8 位 [A-Z0-9]；shop_code：8 位 [a-z0-9]；均全库唯一。
 */
@Component
public class BookingCodeGenerator {

    public static final int CODE_LENGTH = 8;
    private static final String MERCHANT_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final String SHOP_ALPHABET = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final int MAX_RETRY = 20;

    @Resource
    private MerchantMapper merchantMapper;
    @Resource
    private ShopMapper shopMapper;

    /**
     * 生成唯一商户 code
     */
    public String nextMerchantCode() {
        for (int i = 0; i < MAX_RETRY; i++) {
            String code = randomMerchantCode();
            MerchantDO exists = TenantUtils.executeIgnore(() -> merchantMapper.selectByMerchantCode(code));
            if (exists == null) {
                // 兼容期：避免与旧 tenant_code 撞车
                MerchantDO byLegacy = TenantUtils.executeIgnore(() -> merchantMapper.selectByTenantCode(code));
                if (byLegacy == null) {
                    ShopDO shop = TenantUtils.executeIgnore(() -> shopMapper.selectByShopCode(code));
                    if (shop == null) {
                        return code;
                    }
                }
            }
        }
        throw exception(BOOKING_CODE_GENERATE_FAILED, "merchant_code");
    }

    /**
     * 生成唯一店铺 code（C 端主入口）
     */
    public String nextShopCode() {
        for (int i = 0; i < MAX_RETRY; i++) {
            String code = randomCode();
            ShopDO shop = TenantUtils.executeIgnore(() -> shopMapper.selectByShopCode(code));
            if (shop == null) {
                MerchantDO byLegacy = TenantUtils.executeIgnore(() -> merchantMapper.selectByTenantCode(code));
                if (byLegacy == null) {
                    MerchantDO byMerchant = TenantUtils.executeIgnore(() -> merchantMapper.selectByMerchantCode(code));
                    if (byMerchant == null) {
                        return code;
                    }
                }
            }
        }
        throw exception(BOOKING_CODE_GENERATE_FAILED, "shop_code");
    }

    /**
     * 兼容旧开业：生成仍写在 merchant.tenant_code 的入口码（与 shop_code 同字符空间）
     */
    public String nextLegacyEntryCode() {
        return nextShopCode();
    }

    public static String randomMerchantCode() {
        return RandomUtil.randomString(MERCHANT_ALPHABET, CODE_LENGTH);
    }

    public static String randomCode() {
        return RandomUtil.randomString(SHOP_ALPHABET, CODE_LENGTH);
    }

}
