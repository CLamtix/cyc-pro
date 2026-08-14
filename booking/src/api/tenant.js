/**
 * 企业主页相关 API
 */
import { get } from '@/utils/request'

/**
 * 获取企业主页聚合数据
 *
 * @param {string} code 企业 tenantCode
 */
export function getTenantHome(code) {
  return get('/app-api/booking/tenant/home', { code }, { auth: false, showError: false })
}
