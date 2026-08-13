import request from '@/config/axios'

/** 企业会员 */
export interface MerchantMemberVO {
  id?: number
  userId?: number
  nickname?: string
  mobileMasked?: string
  levelCode?: string
  levelName?: string
  status?: string
  pointBalance?: number
  pointFrozen?: number
  joinedAt?: string
  expireAt?: string
}

/** 会员分页 */
export const getMerchantMemberPage = (
  params: PageParam & { userId?: number; mobile?: string; status?: string; levelCode?: string }
) => {
  return request.get({ url: '/booking/merchant/members/page', params })
}
