/**
 * 店铺 / 商户入口 API
 */
import { get } from '@/utils/request'

/**
 * 解析入口码：SHOP / MERCHANT
 *
 * @param {string} code
 */
export function resolveEntry(code) {
  return get('/app-api/booking/entry/resolve', { code }, { auth: false, showError: false })
}

/**
 * 店铺主页聚合
 *
 * @param {string} code shopCode 或旧企业码
 */
export function getShopHome(code) {
  return get('/app-api/booking/shop/home', { code }, { auth: false, showError: false })
}

/**
 * 商户下店铺列表
 *
 * @param {string} code merchantCode
 */
export function getMerchantShops(code) {
  return get('/app-api/booking/merchant/shops', { code }, { auth: false, showError: false })
}

/**
 * @deprecated 请用 getShopHome
 * @param {string} code
 */
export function getTenantHome(code) {
  return get('/app-api/booking/tenant/home', { code }, { auth: false, showError: false })
}
