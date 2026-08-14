import request from '@/config/axios'

/** 企业资料 */
export interface MerchantTenantVO {
  id?: number
  name?: string
  tenantCode?: string
  miniProgramPath?: string
  shortName?: string
  logoUrl?: string
  category?: string
  bookingStatus?: string
  openedAt?: string
  address?: string
  latitude?: number
  longitude?: number
  wxMchId?: string
  configJson?: string
  contactName?: string
  contactMobile?: string
}

/** 开业结果 */
export interface MerchantTenantOpenVO {
  tenantCode: string
  miniProgramPath: string
  openedAt: string
}

/** 获取本企业资料 */
export const getMerchantTenant = () => {
  return request.get<MerchantTenantVO>({ url: '/booking/merchant/tenant/get' })
}

/** 更新企业资料 / 主页配置 */
export const updateMerchantTenantProfile = (data: MerchantTenantVO) => {
  return request.post({ url: '/booking/merchant/tenant/update-profile', data })
}

/** 开业 */
export const openMerchantTenant = () => {
  return request.post<MerchantTenantOpenVO>({ url: '/booking/merchant/tenant/open' })
}

/** 歇业 */
export const closeMerchantTenant = () => {
  return request.post({ url: '/booking/merchant/tenant/close' })
}
