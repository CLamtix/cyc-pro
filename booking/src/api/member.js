/**
 * 当前企业会员
 */
import { get } from '@/utils/request'

/**
 * 当前企业会员档案
 *
 * @param {string} [tenantCode] 企业 code，缺省走 X-Tenant-Code
 */
export function getMemberMe(tenantCode) {
  return get('/app-api/booking/members/me', tenantCode ? { tenantCode } : {})
}
