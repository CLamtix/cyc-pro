/**
 * 支付：预下单（小程序页 11 批接入 wx.requestPayment）
 */
import { post } from '@/utils/request'

/**
 * 获取小程序支付参数
 *
 * @param {number|string} orderId 订单编号
 */
export function prepay(orderId) {
  return post('/app-api/booking/payments/prepay', { orderId })
}
