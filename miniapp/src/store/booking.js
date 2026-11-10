/**
 * 下单草稿：房间详情选时段后带到确认页
 */
import { defineStore } from 'pinia'

export const useBookingStore = defineStore('booking', {
  state: () => ({
    draft: null,
  }),
  actions: {
    /**
     * 保存确认页草稿
     *
     * @param {object|null} draft
     */
    setDraft(draft) {
      this.draft = draft
    },
    /**
     * 清空草稿
     */
    clearDraft() {
      this.draft = null
    },
  },
})
