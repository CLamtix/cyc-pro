import request from '@/config/axios'

/** 店铺 */
export interface ShopVO {
  id?: number
  tenantId?: number
  merchantId?: number
  shopCode?: string
  miniProgramPath?: string
  name?: string
  logoUrl?: string
  address?: string
  latitude?: number
  longitude?: number
  configJson?: string
  bookingStatus?: string
  openedAt?: string
  createTime?: string
}

/** 开业结果 */
export interface ShopOpenVO {
  shopCode?: string
  miniProgramPath?: string
  openedAt?: string
}

/** 店铺分页（须传 merchantId） */
export const getShopPage = (
  params: PageParam & { merchantId: number; name?: string; bookingStatus?: string }
) => {
  return request.get({ url: '/booking/merchant/shops/page', params })
}

/** 店铺详情 */
export const getShop = (id: number) => {
  return request.get<ShopVO>({ url: '/booking/merchant/shops/get', params: { id } })
}

/** 创建店铺 */
export const createShop = (data: ShopVO & { merchantId: number }) => {
  return request.post<number>({ url: '/booking/merchant/shops/create', data })
}

/** 更新店铺资料 */
export const updateShop = (data: ShopVO) => {
  return request.post({ url: '/booking/merchant/shops/update', data })
}

/** 开业 */
export const openShop = (data: { id: number }) => {
  return request.post<ShopOpenVO>({ url: '/booking/merchant/shops/open', data })
}

/** 歇业 */
export const closeShop = (data: { id: number }) => {
  return request.post({ url: '/booking/merchant/shops/close', data })
}
