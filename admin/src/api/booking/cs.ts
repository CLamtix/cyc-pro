import request from '@/config/axios'

/** 客服会话 */
export interface MerchantCsSessionVO {
  id?: number
  userId?: number
  staffId?: number
  status?: string
  lastMsgAt?: string
  createTime?: string
}

/** 客服消息 */
export interface MerchantCsMessageVO {
  id?: number
  sessionId?: number
  senderType?: string
  senderId?: number
  msgType?: string
  content?: string
  createTime?: string
}

/** 会话分页 */
export const getMerchantCsSessionPage = (params: PageParam & { status?: string; userId?: number }) => {
  return request.get({ url: '/booking/merchant/cs/sessions/page', params })
}

/** 消息分页 */
export const getMerchantCsMessagePage = (params: PageParam & { sessionId: number }) => {
  return request.get({ url: '/booking/merchant/cs/messages/page', params })
}

/** 客服回复 */
export const createMerchantCsMessage = (data: {
  sessionId: number
  msgType?: string
  content: string
}) => {
  return request.post<MerchantCsMessageVO>({ url: '/booking/merchant/cs/messages/create', data })
}

/** 关闭会话 */
export const closeMerchantCsSession = (data: { sessionId: number }) => {
  return request.post({ url: '/booking/merchant/cs/sessions/close', data })
}
