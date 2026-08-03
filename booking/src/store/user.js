import { defineStore } from 'pinia'
import config from '@/config'
import { getStorage, setStorage, removeStorage } from '@/utils/storage'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getStorage(config.storageKeys.token, ''),
    profile: getStorage(config.storageKeys.user, null),
  }),
  getters: {
    isLogin: (state) => !!state.token,
  },
  actions: {
    setToken(token) {
      this.token = token || ''
      if (token) setStorage(config.storageKeys.token, token)
      else removeStorage(config.storageKeys.token)
    },
    setProfile(profile) {
      this.profile = profile
      if (profile) setStorage(config.storageKeys.user, profile)
      else removeStorage(config.storageKeys.user)
    },
    login({ token, profile }) {
      this.setToken(token)
      this.setProfile(profile)
    },
    logout() {
      this.setToken('')
      this.setProfile(null)
    },
  },
})
