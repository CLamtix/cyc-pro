/**
 * 统一请求：仅 GET / POST；POST 为 JSON Body
 */
import config from '@/config'
import { useUserStore } from '@/store/user'
import { newIdempotencyKey } from '@/utils/id'
import { getStorage, removeStorage } from '@/utils/storage'

const LOGIN_ROUTE = 'pages/auth/login'
let loginRedirecting = false

function buildUrl(url) {
  if (/^https?:\/\//.test(url)) return url
  const base = (config.baseUrl || '').replace(/\/$/, '')
  const path = url.startsWith('/') ? url : `/${url}`
  return `${base}${path}`
}

function errMsg(body, fallback) {
  return (body && (body.msg || body.message)) || fallback
}

function getCurrentPageUrl() {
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
 * Token 过期：清会话、跳转登录，保留 shopCode
 */
function handleUnauthorized() {
  // 1. 只清登录态，不删 shopCode
  removeStorage(config.storageKeys.token)
  removeStorage(config.storageKeys.user)
  if (config.storageKeys.refreshToken) {
    removeStorage(config.storageKeys.refreshToken)
  }
  try {
    useUserStore().logout()
  } catch (e) {
    // Pinia 未就绪时忽略
  }
  // 2. 跳转登录并带上当前页
  const pages = getCurrentPages()
  const cur = pages[pages.length - 1]
  if (cur && String(cur.route || '').includes(LOGIN_ROUTE)) {
    return
  }
  if (loginRedirecting) return
  loginRedirecting = true
  const redirect = encodeURIComponent(getCurrentPageUrl())
  uni.navigateTo({
    url: `/pages/auth/login?redirect=${redirect}`,
    complete: () => {
      setTimeout(() => {
        loginRedirecting = false
      }, 800)
    },
  })
}

function isUnauthorized(status, body) {
  if (status === 401) return true
  const code = body && body.code
  return code === 401 || code === 40100
}

/**
 * @param {object} options
 * @param {string} options.url
 * @param {string} [options.method]
 * @param {object} [options.data]
 * @param {object} [options.header]
 * @param {boolean} [options.showError=true]
 * @param {boolean} [options.auth=true]
 * @param {boolean} [options.idempotent] POST 时自动带 Idempotency-Key
 * @returns {Promise<any>} 成功时返回 data 字段
 */
export function request(options = {}) {
  const {
    url,
    data,
    header = {},
    showError = true,
    auth = true,
    idempotent = false,
  } = options
  const method = String(options.method || 'GET').toUpperCase()
  if (method !== 'GET' && method !== 'POST') {
    return Promise.reject({ msg: '仅支持 GET/POST', message: '仅支持 GET/POST' })
  }

  // 1. 组装 Header：JSON、租户、Token、幂等键
  const token = getStorage(config.storageKeys.token)
  const headers = {
    'Content-Type': 'application/json;charset=UTF-8',
    'X-Client': 'miniapp',
    'X-Request-Id': newIdempotencyKey(),
    ...header,
  }
  if (auth && token) {
    headers.Authorization = `Bearer ${token}`
  }
  const shopCode =
    getStorage(config.storageKeys.shopCode) || getStorage(config.storageKeys.tenantCode)
  if (shopCode) {
    // 后端仍读 X-Tenant-Code 作为入口码（shopCode）
    headers['X-Tenant-Code'] = shopCode
  }
  if (method === 'POST' && idempotent && !headers['Idempotency-Key']) {
    headers['Idempotency-Key'] = newIdempotencyKey()
  }

  return new Promise((resolve, reject) => {
    uni.request({
      url: buildUrl(url),
      method,
      data,
      header: headers,
      timeout: config.timeout,
      success: (res) => {
        const status = res.statusCode
        const body = res.data || {}

        // 2. Token 过期跳转登录，保留 shopCode
        if (isUnauthorized(status, body)) {
          handleUnauthorized()
          reject(body)
          return
        }

        if (status < 200 || status >= 300) {
          const msg = errMsg(body, `网络错误(${status})`)
          if (showError) uni.showToast({ title: msg, icon: 'none' })
          reject(body)
          return
        }

        if (typeof body.code === 'number') {
          if (body.code === config.successCode) {
            resolve(body.data)
            return
          }
          if (showError) {
            uni.showToast({ title: errMsg(body, '请求失败'), icon: 'none' })
          }
          reject(body)
          return
        }

        resolve(body)
      },
      fail: (err) => {
        if (showError) uni.showToast({ title: '网络异常', icon: 'none' })
        reject(err)
      },
    })
  })
}

/**
 * GET 查询，data 作为 Query String
 *
 * @param {string} url
 * @param {object} [data]
 * @param {object} [options]
 */
export function get(url, data, options = {}) {
  return request({ url, method: 'GET', data, ...options })
}

/**
 * POST JSON Body
 *
 * @param {string} url
 * @param {object} [data]
 * @param {object} [options]
 */
export function post(url, data, options = {}) {
  return request({ url, method: 'POST', data, ...options })
}

export default request
