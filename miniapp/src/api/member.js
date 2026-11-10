/**
 * 当前商户会员
 */
import { get } from '@/utils/request'

/**
 * 当前店铺所属商户的会员档案
 *
 * @param {string} [shopCode] 店铺 code，缺省走 Header
 */
export function getMemberMe(shopCode) {
  return get('/app-api/booking/members/me', shopCode ? { shopCode } : {})
}
