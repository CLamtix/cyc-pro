/**
 * 当前企业上下文
 */
import { defineStore } from 'pinia'
import config from '@/config'
import { getStorage, setStorage, removeStorage } from '@/utils/storage'

export const useTenantStore = defineStore('tenant', {
  state: () => ({
    tenantCode: getStorage(config.storageKeys.tenantCode, ''),
    home: null,
  }),
  getters: {
    /** 当前企业 tenantCode */
    currentTenantCode: (state) => state.tenantCode,
  },
  actions: {
    /**
     * 设置当前企业 code
     *
     * @param {string} code
     */
    setTenantCode(code) {
      this.tenantCode = code || ''
      if (code) setStorage(config.storageKeys.tenantCode, code)
      else removeStorage(config.storageKeys.tenantCode)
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
