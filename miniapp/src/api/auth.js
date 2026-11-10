/**
 * C 端认证 API
 */
import { get, post } from '@/utils/request'

/**
 * 微信小程序登录
 *
 * @param {{ code: string, shopCode?: string, tenantCode?: string, state?: string }} data
 */
export function wxLogin(data) {
  return post('/app-api/booking/auth/wx-login', data, { auth: false })
}

/**
 * 刷新 Token
 *
 * @param {string} refreshToken
 */
export function refreshToken(refreshToken) {
  return post('/app-api/booking/auth/refresh', { refreshToken }, { auth: false })
}

/**
 * 当前用户信息
 */
export function getMe() {
  return get('/app-api/booking/auth/me')
}
