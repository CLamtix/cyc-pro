import request from '@/config/axios'

/** 企业设备 */
export interface MerchantDeviceVO {
  id?: number
  deviceSn?: string
  deviceName?: string
  gatewayType?: string
  onlineStatus?: string
  lastHeartbeatAt?: string
  status?: string
  roomId?: number
  createTime?: string
}

/** 指令记录 */
export interface MerchantIotCommandVO {
  id?: number
  deviceId?: number
  roomId?: number
  orderId?: number
  command?: string
  requestId?: string
  status?: string
  retryCount?: number
  finishedAt?: string
  createTime?: string
}

/** 下发指令结果 */
export interface MerchantDeviceCommandResultVO {
  requestId?: string
  status?: string
}

/** 设备分页 */
export const getMerchantDevicePage = (
  params: PageParam & { deviceSn?: string; deviceName?: string; onlineStatus?: string }
) => {
  return request.get({ url: '/booking/merchant/devices/page', params })
}

/** 设备详情 */
export const getMerchantDevice = (id: number) => {
  return request.get<MerchantDeviceVO>({ url: '/booking/merchant/devices/get', params: { id } })
}

/** 登记设备 */
export const createMerchantDevice = (data: {
  deviceSn: string
  deviceName?: string
  gatewayType?: string
}) => {
  return request.post<number>({ url: '/booking/merchant/devices/create', data })
}

/** 绑定电闸到房间 */
export const bindRoomDevice = (data: { roomId: number; deviceId: number }) => {
  return request.post({ url: '/booking/merchant/rooms/bind-device', data })
}

/** 运维下发指令 */
export const sendMerchantDeviceCommand = (data: {
  deviceId: number
  command: string
  reason?: string
}) => {
  return request.post<MerchantDeviceCommandResultVO>({
    url: '/booking/merchant/devices/command',
    data
  })
}

/** 指令记录分页 */
export const getMerchantIotCommandPage = (
  params: PageParam & { deviceId?: number; orderId?: number; command?: string; status?: string }
) => {
  return request.get({ url: '/booking/merchant/iot/commands/page', params })
}
