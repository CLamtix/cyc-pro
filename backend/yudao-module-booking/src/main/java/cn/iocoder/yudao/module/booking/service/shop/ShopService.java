package cn.iocoder.yudao.module.booking.service.shop;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsShopPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsShopRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.shop.vo.*;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.util.BookingCodeGenerator;

/**
 * 店铺 Service：CRUD、开业/歇业、C 端可用性校验
 */
public interface ShopService {

    /**
     * 生成唯一 shop_code
     *
     * @return 8 位店铺入口码
     * @see BookingCodeGenerator#nextShopCode()
     */
    String generateShopCode();

    /**
     * 在商户下创建店铺
     *
     * @param reqVO 创建参数
     * @return 店铺编号
     */
    Long createShop(ShopCreateReqVO reqVO);

    /**
     * 更新店铺经营资料
     *
     * @param reqVO 更新参数
     */
    void updateShop(ShopUpdateReqVO reqVO);

    /**
     * 店铺详情
     *
     * @param id 店铺编号
     * @return 店铺
     */
    ShopRespVO getShop(Long id);

    /**
     * 商户下店铺分页
     *
     * @param reqVO 筛选
     * @return 分页
     */
    PageResult<ShopRespVO> getShopPage(ShopPageReqVO reqVO);

    /**
     * 租户管理员开业
     *
     * @param shopId 店铺编号
     * @return 开业结果
     */
    ShopOpenRespVO openShop(Long shopId);

    /**
     * 租户管理员歇业
     *
     * @param shopId 店铺编号
     */
    void closeShop(Long shopId);

    /**
     * 运营端强制开业（跳过部分业务条件时可仍校验 wxMchId+上架房）
     *
     * @param shopId 店铺编号
     * @return 开业结果
     */
    ShopOpenRespVO forceOpenShop(Long shopId);

    /**
     * 运营端强制歇业
     *
     * @param shopId 店铺编号
     */
    void forceCloseShop(Long shopId);

    /**
     * 运营端注销店铺
     *
     * @param shopId 店铺编号
     */
    void cancelShop(Long shopId);

    /**
     * 运营端跨租户店铺分页
     *
     * @param reqVO 筛选
     * @return 分页
     */
    PageResult<OpsShopRespVO> getOpsShopPage(OpsShopPageReqVO reqVO);

    /**
     * 按 shop_code 查询
     *
     * @param shopCode 店铺入口码
     * @return 店铺，可空
     */
    ShopDO getByShopCode(String shopCode);

    /**
     * 按主键查询，不存在抛错
     *
     * @param id 店铺编号
     * @return 店铺
     */
    ShopDO getRequired(Long id);

    /**
     * 商户下首家店（创建时间最早；兼容旧 1:1）
     *
     * @param merchantId 商户编号
     * @return 店铺，可空
     */
    ShopDO getFirstByMerchantId(Long merchantId);

    /**
     * 校验店铺可对外服务：租户启用 + 店 OPEN + 商户未注销
     *
     * @param shop 店铺
     */
    void validateShopAvailable(ShopDO shop);

}
