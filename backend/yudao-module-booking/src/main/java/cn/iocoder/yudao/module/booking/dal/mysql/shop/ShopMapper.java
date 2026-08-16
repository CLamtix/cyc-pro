package cn.iocoder.yudao.module.booking.dal.mysql.shop;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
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
        return selectList(ShopDO::getMerchantId, merchantId);
    }

    default ShopDO selectFirstByMerchantId(Long merchantId) {
        return selectOne(ShopDO::getMerchantId, merchantId);
    }

}
