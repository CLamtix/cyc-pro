/**
 * 支付：预下单、mock 确认
 */
import { post } from '@/utils/request'
import { newIdempotencyKey } from '@/utils/id'

/**
 * 获取小程序支付参数
 *
 * @param {number|string} orderId 订单编号
 */
export function prepay(orderId) {
  return post(
    '/app-api/booking/payments/prepay',
    { orderId: Number(orderId) },
    { header: { 'Idempotency-Key': newIdempotencyKey() } },
  )
}

/**
 * mock 支付确认（booking.wx-pay.mock=true）
 *
 * @param {number|string} orderId 订单编号
 */
export function mockConfirmPay(orderId) {
  return post(
    '/app-api/booking/payments/mock-confirm',
    { orderId: Number(orderId) },
    { header: { 'Idempotency-Key': newIdempotencyKey() } },
  )
}
