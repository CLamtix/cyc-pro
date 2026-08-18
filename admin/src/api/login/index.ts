import request from '@/config/axios'
import type { RegisterVO, UserLoginVO } from './types'
import { getOriginalSession } from '@/utils/auth'

export interface SmsCodeVO {
  mobile: string
  scene: number
}

export interface SmsLoginVO {
  mobile: string
  code: string
}

// 登录
export const login = (data: UserLoginVO) => {
  return request.post({
    url: '/system/auth/login',
    data,
    headers: {
      isEncrypt: false
    }
  })
}

// 注册
export const register = (data: RegisterVO) => {
  return request.post({ url: '/system/auth/register', data })
}

// 使用租户名，获得租户编号
export const getTenantIdByName = (name: string) => {
  return request.get({ url: '/system/tenant/get-id-by-name?name=' + name })
}

// 使用租户域名，获得租户信息
export const getTenantByWebsite = (website: string) => {
  return request.get({ url: '/system/tenant/get-by-website?website=' + website })
}

// 登出
export const loginOut = () => {
  return request.post({ url: '/system/auth/logout' })
}

// 获取用户权限信息
export const getInfo = () => {
  return request.get({ url: '/system/auth/get-permission-info' })
}

//获取登录验证码
export const sendSmsCode = (data: SmsCodeVO) => {
  return request.post({ url: '/system/auth/send-sms-code', data })
}

// 短信验证码登录
export const smsLogin = (data: SmsLoginVO) => {
  return request.post({ url: '/system/auth/sms-login', data })
}

export interface SwitchUserVO {
  userId: number
  tenantId: number
}

export interface SwitchUserItemVO {
  id: number
  username: string
  nickname: string
  roleNames: string[]
}

/** 一键切换账号：存在 stash 时用原超管 token / tenant-id */
const withOriginalSessionHeaders = (): Record<string, any> | undefined => {
  const session = getOriginalSession()
  if (!session) {
    return undefined
  }
  return {
    Authorization: 'Bearer ' + session.accessToken,
    'tenant-id': session.tenantId
  }
}

// 获得可切换用户列表
export const getSwitchUsers = (tenantId: number) => {
  return request.get<SwitchUserItemVO[]>({
    url: '/system/auth/switch-users',
    params: { tenantId },
    headers: withOriginalSessionHeaders()
  })
}

// 一键切换账号
export const switchUser = (data: SwitchUserVO) => {
  return request.post({
    url: '/system/auth/switch-user',
    data,
    headers: withOriginalSessionHeaders()
  })
}
