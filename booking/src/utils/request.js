import config from '@/config'
import { getStorage, removeStorage } from '@/utils/storage'

function buildUrl(url) {
  if (/^https?:\/\//.test(url)) return url
  const base = (config.baseUrl || '').replace(/\/$/, '')
  const path = url.startsWith('/') ? url : `/${url}`
  return `${base}${path}`
}

function handleUnauthorized() {
  removeStorage(config.storageKeys.token)
  removeStorage(config.storageKeys.user)
  // 业务页可自行监听；这里只清会话，避免循环跳转
}

/**
 * @param {object} options
 * @param {string} options.url
 * @param {string} [options.method]
 * @param {object} [options.data]
 * @param {object} [options.header]
 * @param {boolean} [options.showError=true] 失败时 toast
 * @param {boolean} [options.auth=true] 是否带 token
 * @returns {Promise<any>} 成功时返回 data 字段
 */
export function request(options = {}) {
  const {
    url,
    method = 'GET',
    data,
    header = {},
    showError = true,
    auth = true,
  } = options

  const token = getStorage(config.storageKeys.token)
  const headers = {
    'Content-Type': 'application/json;charset=UTF-8',
    ...header,
  }
  if (auth && token) {
    headers.Authorization = `Bearer ${token}`
  }

  const tenantCode = getStorage(config.storageKeys.tenantCode)
  if (tenantCode) {
    headers['X-Tenant-Code'] = tenantCode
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

        if (status === 401) {
          handleUnauthorized()
          if (showError) uni.showToast({ title: '请先登录', icon: 'none' })
          reject(body)
          return
        }

        if (status < 200 || status >= 300) {
          const msg = body.message || `网络错误(${status})`
          if (showError) uni.showToast({ title: msg, icon: 'none' })
          reject(body)
          return
        }

        // 兼容直接返回业务体 / 统一包
        if (typeof body.code === 'number') {
          if (body.code === config.successCode) {
            resolve(body.data)
            return
          }
          if (body.code === 40100) {
            handleUnauthorized()
          }
          if (showError) {
            uni.showToast({ title: body.message || '请求失败', icon: 'none' })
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

export function get(url, data, options = {}) {
  return request({ url, method: 'GET', data, ...options })
}

export function post(url, data, options = {}) {
  return request({ url, method: 'POST', data, ...options })
}

export function put(url, data, options = {}) {
  return request({ url, method: 'PUT', data, ...options })
}

export function del(url, data, options = {}) {
  return request({ url, method: 'DELETE', data, ...options })
}

export default request
