import request from '@/config/axios'

/** 商户 */
export interface MerchantVO {
  id?: number
  tenantId?: number
  merchantCode?: string
  shortName?: string
  logoUrl?: string
  category?: string
  status?: string
  wxMchId?: string
  createTime?: string
}

/** 商户分页 */
export const getMerchantPage = (
  params: PageParam & { shortName?: string; status?: string }
) => {
  return request.get({ url: '/booking/merchant/merchants/page', params })
}

/** 商户详情 */
export const getMerchant = (id: number) => {
  return request.get<MerchantVO>({ url: '/booking/merchant/merchants/get', params: { id } })
}

/** 创建商户 */
export const createMerchant = (data: MerchantVO) => {
  return request.post<number>({ url: '/booking/merchant/merchants/create', data })
}

/** 更新商户 */
export const updateMerchant = (data: MerchantVO) => {
  return request.post({ url: '/booking/merchant/merchants/update', data })
}
