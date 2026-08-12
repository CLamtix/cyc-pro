/**
 * 房间列表、详情、可约时段 API
 */
import { get } from '@/utils/request'

/**
 * 上架房间列表
 *
 * @param {string} tenantCode 企业 code
 */
export function getRoomList(tenantCode) {
  return get('/app-api/booking/rooms', { tenantCode }, { auth: false })
}

/**
 * 房间详情
 *
 * @param {number|string} id 房间编号
 */
export function getRoom(id) {
  return get('/app-api/booking/rooms/get', { id }, { auth: false })
}

/**
 * 某日可约时段
 *
 * @param {number|string} roomId 房间编号
 * @param {string} date YYYY-MM-DD
 */
export function getRoomAvailability(roomId, date) {
  return get('/app-api/booking/rooms/availability', { roomId, date }, { auth: false })
}
