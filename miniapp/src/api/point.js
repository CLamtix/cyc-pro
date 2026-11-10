/**
 * 积分余额与流水
 */
import { get } from '@/utils/request'

/**
 * 当前商户积分账户
 *
 * @param {string} [shopCode] 店铺 code，缺省走 Header
 */
export function getPointAccount(shopCode) {
  return get('/app-api/booking/points/me', shopCode ? { shopCode } : {})
}

/**
 * 积分流水分页
 *
 * @param {{ shopCode?: string, pageNo?: number, pageSize?: number }} [params]
 */
export function getPointLedgers(params) {
  return get('/app-api/booking/points/ledgers', params || {})
}
