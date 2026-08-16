import request from '@/config/axios'

/** 运营端租户 booking 巡检 */
export interface OpsTenantVO {
  id?: number
  name?: string
  tenantCode?: string
  miniProgramPath?: string
  bookingStatus?: string
  openedAt?: string
  category?: string
  contactName?: string
  contactMobile?: string
  address?: string
  status?: number
}

/** 运营端跨租户订单巡检 */
export interface OpsOrderVO {
  id?: number
  orderNo?: string
  tenantId?: number
  tenantName?: string
  tenantCode?: string
  roomName?: string
  startAt?: string
  endAt?: string
  payAmountFen?: number
  status?: string
  payStatus?: string
  powerStatus?: string
  mobileMasked?: string
  createTime?: string
}

/** 带 booking_status / tenant_code 的租户分页 */
export const getOpsTenantBookingPage = (
  params: PageParam & { name?: string; tenantCode?: string; bookingStatus?: string }
) => {
  return request.get({ url: '/booking/ops/tenant/booking-page', params })
}

/** 强制歇业 */
export const forceCloseOpsTenant = (data: { tenantId: number }) => {
  return request.post({ url: '/booking/ops/tenant/force-close', data })
}

/** 商家资料详情 */
export const getOpsTenantProfile = (id: number) => {
  return request.get({ url: '/booking/ops/tenant/get', params: { id } })
}

/** 代维商家资料 */
export const updateOpsTenantProfile = (data: Record<string, unknown>) => {
  return request.post({ url: '/booking/ops/tenant/update-profile', data })
}

/** 跨租户订单分页 */
export const getOpsOrderPage = (
  params: PageParam & { tenantId?: number; orderNo?: string; status?: string }
) => {
  return request.get({ url: '/booking/ops/order/page', params })
}

/** 跨租户订单详情 */
export const getOpsOrder = (id: number) => {
  return request.get<OpsOrderVO>({ url: '/booking/ops/order/get', params: { id } })
}

/** 运营端店铺巡检 */
export interface OpsShopVO {
  id?: number
  tenantId?: number
  merchantId?: number
  shopCode?: string
  miniProgramPath?: string
  name?: string
  bookingStatus?: string
  openedAt?: string
  merchantCode?: string
  merchantShortName?: string
  wxMchId?: string
}

/** 跨租户店铺分页 */
export const getOpsShopPage = (
  params: PageParam & {
    tenantId?: number
    merchantId?: number
    shopCode?: string
    name?: string
    bookingStatus?: string
  }
) => {
  return request.get({ url: '/booking/ops/shop/page', params })
}

/** 强制开业 */
export const forceOpenOpsShop = (data: { id: number }) => {
  return request.post<ShopOpenLike>({ url: '/booking/ops/shop/force-open', data })
}

/** 强制歇业（店铺） */
export const forceCloseOpsShop = (data: { id: number }) => {
  return request.post({ url: '/booking/ops/shop/force-close', data })
}

/** 注销店铺 */
export const cancelOpsShop = (data: { id: number }) => {
  return request.post({ url: '/booking/ops/shop/cancel', data })
}

/** 注销商户（级联店铺） */
export const cancelOpsMerchant = (data: { merchantId: number }) => {
  return request.post({ url: '/booking/ops/merchant/cancel', data })
}

interface ShopOpenLike {
  shopCode?: string
  miniProgramPath?: string
  openedAt?: string
}
