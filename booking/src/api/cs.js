/**
 * 客服会话与消息（HTTP 轮询）
 */
import { get, post } from '@/utils/request'

/**
 * 创建或获取进行中的会话
 *
 * @param {{ shopCode?: string }} [data]
 */
export function createCsSession(data) {
  return post('/app-api/booking/cs/sessions/create', data || {})
}

/**
 * 拉消息
 *
 * @param {{ sessionId: number, pageNo?: number, pageSize?: number, shopCode?: string }} params
 */
export function getCsMessagePage(params) {
  return get('/app-api/booking/cs/messages/page', params)
}

/**
 * 发消息
 *
 * @param {{ sessionId: number, content: string, msgType?: string, shopCode?: string }} data
 */
export function createCsMessage(data) {
  return post('/app-api/booking/cs/messages/create', data)
}
