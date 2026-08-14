/**
 * 登录用户：token / 资料。logout 不清理 tenantCode
 */
import { defineStore } from 'pinia'
import config from '@/config'
import { getStorage, setStorage, removeStorage } from '@/utils/storage'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getStorage(config.storageKeys.token, ''),
    refreshToken: getStorage(config.storageKeys.refreshToken, ''),
    profile: getStorage(config.storageKeys.user, null),
  }),
  getters: {
    isLogin: (state) => !!state.token,
  },
  actions: {
    /**
     * 写入访问令牌
     *
     * @param {string} token
     */
    setToken(token) {
      this.token = token || ''
      if (token) setStorage(config.storageKeys.token, token)
      else removeStorage(config.storageKeys.token)
    },
    /**
     * 写入刷新令牌
     *
     * @param {string} refreshToken
     */
    setRefreshToken(refreshToken) {
      this.refreshToken = refreshToken || ''
      if (refreshToken) setStorage(config.storageKeys.refreshToken, refreshToken)
      else removeStorage(config.storageKeys.refreshToken)
    },
    /**
     * 写入用户资料
     *
     * @param {object|null} profile
     */
    setProfile(profile) {
      this.profile = profile
      if (profile) setStorage(config.storageKeys.user, profile)
      else removeStorage(config.storageKeys.user)
    },
    /**
     * 登录成功
     *
     * @param {{ token?: string, refreshToken?: string, profile?: object }} payload
     */
    login({ token, refreshToken, profile }) {
      this.setToken(token)
      this.setRefreshToken(refreshToken)
      this.setProfile(profile)
    },
    /**
     * 退出登录（保留当前企业 code）
     */
    logout() {
      this.setToken('')
      this.setRefreshToken('')
      this.setProfile(null)
    },
  },
})
