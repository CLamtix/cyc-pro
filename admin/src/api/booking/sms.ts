import request from '@/config/axios'

/** 企业短信记录 */
export interface MerchantSmsLogVO {
  id?: number
  mobileMasked?: string
  userId?: number
  templateCode?: string
  templateContent?: string
  sendStatus?: number
  sendTime?: string
  receiveStatus?: number
  receiveTime?: string
  apiSendMsg?: string
  createTime?: string
}

/** 短信记录分页（只读） */
export const getMerchantSmsLogPage = (
  params: PageParam & {
    mobile?: string
    templateCode?: string
    sendStatus?: number
    createTime?: string[]
  }
) => {
  return request.get({ url: '/booking/merchant/sms/logs/page', params })
}
