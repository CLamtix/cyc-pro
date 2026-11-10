/**
 * 短信验证码
 */
import { post } from '@/utils/request'

/**
 * 发送验证码
 *
 * @param {{ mobile: string, scene?: string }} data scene 默认 LOGIN
 */
export function sendSmsCode(data) {
  return post('/app-api/booking/sms/code', data, { auth: false })
}

/**
 * 校验并核销验证码
 *
 * @param {{ mobile: string, code: string, scene?: string }} data
 */
export function verifySmsCode(data) {
  return post('/app-api/booking/sms/code/verify', data, { auth: false })
}
