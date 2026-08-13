import request from '@/config/axios'

/** 企业订单 */
export interface MerchantOrderVO {
  id?: number
  orderNo?: string
  userId?: number
  roomId?: number
  roomName?: string
  startAt?: string
  endAt?: string
  amountFen?: number
  discountFen?: number
  pointDeductFen?: number
  payAmountFen?: number
  depositFen?: number
  status?: string
  payStatus?: string
  powerStatus?: string
  contactMobile?: string
  remark?: string
  payExpireAt?: string
  paidAt?: string
  cancelAt?: string
  cancelReason?: string
  createTime?: string
}

/** 订单分页 */
export const getMerchantOrderPage = (
  params: PageParam & { orderNo?: string; status?: string; roomId?: number }
) => {
  return request.get({ url: '/booking/merchant/orders/page', params })
}

/** 订单详情 */
export const getMerchantOrder = (id: number) => {
  return request.get<MerchantOrderVO>({ url: '/booking/merchant/orders/get', params: { id } })
}

/** 代客开闸 */
export const powerOnMerchantOrder = (data: { orderId: number; reason: string }) => {
  return request.post({ url: '/booking/merchant/orders/power-on', data })
}

/** 强制关闸 */
export const powerOffMerchantOrder = (data: { orderId: number; reason: string }) => {
  return request.post({ url: '/booking/merchant/orders/power-off', data })
}
