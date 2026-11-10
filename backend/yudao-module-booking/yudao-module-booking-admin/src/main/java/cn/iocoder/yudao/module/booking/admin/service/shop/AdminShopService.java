package cn.iocoder.yudao.module.booking.admin.service.shop;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsShopPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsShopRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.shop.vo.ShopCreateReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.shop.vo.ShopOpenRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.shop.vo.ShopPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.shop.vo.ShopRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.shop.vo.ShopUpdateReqVO;

/**
 * 管理端店铺维护、开业歇业与运营巡检
 */
public interface AdminShopService {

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

}
