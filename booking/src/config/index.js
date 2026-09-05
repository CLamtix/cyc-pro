/**
 * 运行时配置：按需改 baseUrl，业务代码不要散落写域名。
 *
 * 开发默认指向本地后端；H5 可用 vite 代理到 /api。
 */
const ENV = {
  development: {
    // #ifdef H5
    baseUrl: '/api',
    // #endif
    // #ifndef H5
    baseUrl: 'http://127.0.0.1:48080',
    // #endif
  },
  production: {
    baseUrl: 'https://api.example.com',
  },
}

const mode = process.env.NODE_ENV === 'production' ? 'production' : 'development'

export default {
  ...ENV[mode],
  /**
   * 小程序默认商户入口码（「四个朋友」）
   */
  defaultMerchantCode: 'P9XK7M2A',
  /** 与后端统一响应约定：0 成功 */
  successCode: 0,
  /** 本地存储 key */
  storageKeys: {
    token: 'BOOKING_TOKEN',
    refreshToken: 'BOOKING_REFRESH_TOKEN',
    user: 'BOOKING_USER',
    shopCode: 'BOOKING_SHOP_CODE',
    /** @deprecated 兼容旧本地缓存，读写由 shop store 同步 */
    tenantCode: 'BOOKING_TENANT_CODE',
  },
  /** 请求超时 ms */
  timeout: 15000,
}
