/**
 * 积分余额与流水
 */
import { get } from '@/utils/request'

/**
 * 当前企业积分账户
 *
 * @param {string} [tenantCode] 企业 code，缺省走 X-Tenant-Code
 */
export function getPointAccount(tenantCode) {
  return get('/app-api/booking/points/me', tenantCode ? { tenantCode } : {})
}

/**
 * 积分流水分页
 *
 * @param {{ tenantCode?: string, pageNo?: number, pageSize?: number }} [params]
 */
export function getPointLedgers(params) {
  return get('/app-api/booking/points/ledgers', params || {})
}
