import request from '@/config/axios'

/** 价格规则 */
export interface MerchantRoomPriceRuleVO {
  id?: number
  ruleType?: string
  dayType?: string
  startTime?: string
  endTime?: string
  durationMinutes?: number
  priceFen?: number
  memberPriceFen?: number
  depositFen?: number
  priority?: number
  status?: string
}

/** 房间 */
export interface MerchantRoomVO {
  id?: number
  merchantId?: number
  shopId?: number
  name?: string
  description?: string
  coverUrl?: string
  imageUrls?: string[]
  capacity?: number
  tags?: string[]
  areaSqm?: number
  status?: string
  sortNo?: number
  startingPriceFen?: number
  priceRules?: MerchantRoomPriceRuleVO[]
  createTime?: string
}

/** 房间分页 */
export const getMerchantRoomPage = (
  params: PageParam & { name?: string; status?: string; shopId?: number; merchantId?: number }
) => {
  return request.get({ url: '/booking/merchant/rooms/page', params })
}

/** 房间详情 */
export const getMerchantRoom = (id: number) => {
  return request.get<MerchantRoomVO>({ url: '/booking/merchant/rooms/get', params: { id } })
}

/** 新建房间 */
export const createMerchantRoom = (data: MerchantRoomVO) => {
  return request.post<number>({ url: '/booking/merchant/rooms/create', data })
}

/** 更新房间基础信息 */
export const updateMerchantRoom = (data: MerchantRoomVO) => {
  return request.post({ url: '/booking/merchant/rooms/update', data })
}

/** 删除房间 */
export const deleteMerchantRoom = (id: number) => {
  return request.post({ url: '/booking/merchant/rooms/delete', data: { id } })
}

/** 上架 / 下架 */
export const updateMerchantRoomStatus = (id: number, status: string) => {
  return request.post({ url: '/booking/merchant/rooms/update-status', data: { id, status } })
}

/** 全量替换价格规则 */
export const updateMerchantRoomPriceRules = (id: number, priceRules: MerchantRoomPriceRuleVO[]) => {
  return request.post({
    url: '/booking/merchant/rooms/update-price-rules',
    data: { id, priceRules }
  })
}

/** 全量替换相册 */
export const updateMerchantRoomImages = (id: number, imageUrls: string[]) => {
  return request.post({
    url: '/booking/merchant/rooms/update-images',
    data: { id, imageUrls }
  })
}

/** 绑定电闸到房间 */
export const bindMerchantRoomDevice = (roomId: number, deviceId: number) => {
  return request.post({ url: '/booking/merchant/rooms/bind-device', data: { roomId, deviceId } })
}
