/**
 * 订单：创建、列表、详情、取消、开闸、结束
 */
import { get, post } from '@/utils/request'
import { newIdempotencyKey } from '@/utils/id'

/**
 * 创建订单
 *
 * @param {{ tenantCode: string, roomId: number, startAt: string, endAt: string, pointDeduct?: number, contactMobile?: string, remark?: string }} data
 */
export function createOrder(data) {
  return post('/app-api/booking/orders/create', data, {
    header: { 'Idempotency-Key': newIdempotencyKey() },
  })
}

/**
 * 我的订单分页
 *
 * @param {{ pageNo?: number, pageSize?: number, tenantCode?: string, status?: string }} params
 */
export function getOrderPage(params) {
  return get('/app-api/booking/orders/page', params)
}

/**
 * 订单详情
 *
 * @param {number|string} id 订单编号
 */
export function getOrder(id) {
  return get('/app-api/booking/orders/get', { id })
}

/**
 * 取消待支付订单
 *
 * @param {number|string} id 订单编号
 * @param {string} [reason] 原因
 */
export function cancelOrder(id, reason) {
  return post('/app-api/booking/orders/cancel', { id, reason }, { idempotent: true })
}

/**
 * 开始使用 / 开闸
 *
 * @param {number|string} orderId 订单编号
 */
export function startOrder(orderId) {
  // showError:false 由页面处理 26002 等引导客服
  return post('/app-api/booking/orders/start', { orderId }, { idempotent: true, showError: false })
}

/**
 * 提前结束 / 关闸
 *
 * @param {number|string} orderId 订单编号
 */
export function finishOrder(orderId) {
  return post('/app-api/booking/orders/finish', { orderId }, { idempotent: true })
}
