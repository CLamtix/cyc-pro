import request from '@/config/axios'

/** 积分调账 */
export const adjustMerchantPoints = (data: {
  userId: number
  changeAmount: number
  remark?: string
}) => {
  return request.post({ url: '/booking/merchant/points/adjust', data })
}
