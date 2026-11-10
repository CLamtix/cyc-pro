package cn.iocoder.yudao.module.booking.dal.mysql.shop;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 店铺 Mapper
 */
@Mapper
public interface ShopMapper extends BaseMapperX<ShopDO> {

    default ShopDO selectByShopCode(String shopCode) {
        return selectOne(ShopDO::getShopCode, shopCode);
    }

    default List<ShopDO> selectListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<ShopDO>()
                .eq(ShopDO::getMerchantId, merchantId)
                .orderByDesc(ShopDO::getId));
    }

    default ShopDO selectFirstByMerchantId(Long merchantId) {
        return selectOne(new LambdaQueryWrapperX<ShopDO>()
                .eq(ShopDO::getMerchantId, merchantId)
                .orderByAsc(ShopDO::getId)
                .last("LIMIT 1"));
    }

    default PageResult<ShopDO> selectPageByMerchant(Long merchantId, String name, String bookingStatus,
                                                    PageParam pageParam) {
        return selectPage(pageParam, new LambdaQueryWrapperX<ShopDO>()
                .eq(ShopDO::getMerchantId, merchantId)
                .likeIfPresent(ShopDO::getName, name)
                .eqIfPresent(ShopDO::getBookingStatus, bookingStatus)
                .orderByDesc(ShopDO::getId));
    }

    default Long selectCountByMerchantIdAndBookingStatus(Long merchantId, String bookingStatus) {
        return selectCount(new LambdaQueryWrapperX<ShopDO>()
                .eq(ShopDO::getMerchantId, merchantId)
                .eq(ShopDO::getBookingStatus, bookingStatus));
    }

    /**
     * 运营端跨租户店铺分页（须配合 @TenantIgnore）
     */
    default PageResult<ShopDO> selectOpsPage(Long tenantId, Long merchantId, String shopCode,
                                             String name, String bookingStatus, PageParam pageParam) {
        return selectPage(pageParam, new LambdaQueryWrapperX<ShopDO>()
                .eqIfPresent(ShopDO::getTenantId, tenantId)
                .eqIfPresent(ShopDO::getMerchantId, merchantId)
                .eqIfPresent(ShopDO::getShopCode, shopCode)
                .likeIfPresent(ShopDO::getName, name)
                .eqIfPresent(ShopDO::getBookingStatus, bookingStatus)
                .orderByDesc(ShopDO::getId));
    }

}
