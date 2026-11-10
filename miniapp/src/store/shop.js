/**
 * 当前店铺上下文（C 端主入口为 shopCode）
 */
import { defineStore } from 'pinia'
import config from '@/config'
import { getStorage, setStorage, removeStorage } from '@/utils/storage'

function readShopCode() {
  const shop = getStorage(config.storageKeys.shopCode, '')
  if (shop) return shop
  // 兼容旧本地 key
  const legacy = getStorage(config.storageKeys.tenantCode, '')
  if (legacy) {
    setStorage(config.storageKeys.shopCode, legacy)
    return legacy
  }
  return ''
}

export const useShopStore = defineStore('shop', {
  state: () => ({
    shopCode: readShopCode(),
    home: null,
  }),
  getters: {
    /** 当前店铺 shopCode */
    currentShopCode: (state) => state.shopCode,
    /**
     * @deprecated 请用 shopCode / currentShopCode
     */
    tenantCode: (state) => state.shopCode,
    /**
     * @deprecated 请用 currentShopCode
     */
    currentTenantCode: (state) => state.shopCode,
  },
  actions: {
    /**
     * 设置当前店铺 code
     *
     * @param {string} code
     */
    setShopCode(code) {
      this.shopCode = code || ''
      if (code) {
        setStorage(config.storageKeys.shopCode, code)
        // 同步旧 key，便于过渡期 Header / 其它读写
        setStorage(config.storageKeys.tenantCode, code)
      } else {
        removeStorage(config.storageKeys.shopCode)
        removeStorage(config.storageKeys.tenantCode)
      }
    },
    /**
     * @deprecated 请用 setShopCode
     * @param {string} code
     */
    setTenantCode(code) {
      this.setShopCode(code)
    },
    /**
     * 缓存主页数据
     *
     * @param {object|null} home
     */
    setHome(home) {
      this.home = home
    },
  },
})

/** @deprecated 请用 useShopStore */
export const useTenantStore = useShopStore
