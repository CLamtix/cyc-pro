/**
 * C 端登录：静默微信登录、跳转登录页（不清理 tenantCode）
 */
import { wxLogin } from '@/api/auth'
import { useTenantStore } from '@/store/tenant'
import { useUserStore } from '@/store/user'

const LOGIN_ROUTE = 'pages/auth/login'

/**
 * 写入登录态
 *
 * @param {{ token?: string, refreshToken?: string, user?: object }} data
 */
export function applyLoginResult(data) {
  useUserStore().login({
    token: data?.token,
    refreshToken: data?.refreshToken,
    profile: data?.user,
  })
}

/**
 * 当前页完整路径（含 query），供登录回跳
 *
 * @returns {string}
 */
export function getCurrentPageUrl() {
  const pages = getCurrentPages()
  const page = pages[pages.length - 1]
  if (!page) return '/pages/index/index'
  const route = page.route || ''
  const options = page.options || {}
  const qs = Object.keys(options)
    .map((k) => `${k}=${options[k]}`)
    .join('&')
  return qs ? `/${route}?${qs}` : `/${route}`
}

/**
 * 跳转登录页，redirect 保留当前页
 *
 * @param {string} [redirect]
 */
export function goLogin(redirect) {
  const pages = getCurrentPages()
  const cur = pages[pages.length - 1]
  if (cur && String(cur.route || '').includes(LOGIN_ROUTE)) {
    return
  }
  const target = redirect || getCurrentPageUrl()
  uni.navigateTo({
    url: `/pages/auth/login?redirect=${encodeURIComponent(target || '')}`,
  })
}

/**
 * 微信静默登录（带当前 tenantCode）
 *
 * @returns {Promise<object>}
 */
export function silentWxLogin() {
  return new Promise((resolve, reject) => {
    uni.login({
      provider: 'weixin',
      success: async (res) => {
        if (!res?.code) {
          reject(new Error('未获取到微信 code'))
          return
        }
        try {
          const tenantCode = useTenantStore().tenantCode || undefined
          const data = await wxLogin({ code: res.code, tenantCode })
          applyLoginResult(data)
          resolve(data)
        } catch (err) {
          reject(err)
        }
      },
      fail: (err) => reject(err),
    })
  })
}

/**
 * 确保已登录：已有 token 直接通过；否则尝试静默登录，失败则跳转登录页
 *
 * @returns {Promise<boolean>}
 */
export async function ensureLogin() {
  if (useUserStore().isLogin) return true
  try {
    await silentWxLogin()
    return true
  } catch (err) {
    goLogin()
    return false
  }
}
