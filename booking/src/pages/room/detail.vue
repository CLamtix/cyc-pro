<template>
  <!-- 房间详情：相册、价格、某日可约时段 -->
  <view class="bk-page detail">
    <bk-navbar :title="room?.name || '房间详情'" />

    <view v-if="notOpen" class="detail__empty">
      <bk-empty :text="errorMsg || '房间不可用'" />
    </view>

    <view v-else-if="room" class="detail__body">
      <swiper
        v-if="images.length"
        class="detail__banner"
        circular
        indicator-dots
      >
        <swiper-item v-for="(url, idx) in images" :key="idx">
          <image class="detail__banner-img" :src="url" mode="aspectFill" />
        </swiper-item>
      </swiper>
      <image
        v-else
        class="detail__banner-img"
        :src="room.coverUrl || '/static/logo.png'"
        mode="aspectFill"
      />

      <view class="detail__card">
        <text class="detail__name">{{ room.name }}</text>
        <text class="detail__price">
          起 ¥{{ ((room.startingPriceFen || 0) / 100).toFixed(2) }}
        </text>
        <text v-if="room.capacity" class="detail__meta">容纳 {{ room.capacity }} 人</text>
        <view v-if="room.tags?.length" class="detail__tags">
          <text v-for="tag in room.tags" :key="tag" class="detail__tag">{{ tag }}</text>
        </view>
        <text v-if="room.description" class="detail__desc">{{ room.description }}</text>
      </view>

      <view class="detail__card">
        <text class="detail__section">选择日期</text>
        <scroll-view scroll-x class="detail__dates">
          <view
            v-for="d in dateOptions"
            :key="d.value"
            class="detail__date"
            :class="{ 'detail__date--on': d.value === selectedDate }"
            @click="onDateTap(d.value)"
          >
            <text class="detail__date-label">{{ d.label }}</text>
            <text class="detail__date-val">{{ d.short }}</text>
          </view>
        </scroll-view>
      </view>

      <view class="detail__card">
        <text class="detail__section">可约时段</text>
        <view v-if="!slots.length" class="detail__empty-inline">
          <bk-empty text="暂无可约时段" />
        </view>
        <view class="detail__slots">
          <view
            v-for="(slot, idx) in slots"
            :key="idx"
            class="detail__slot"
            :class="slotClass(slot, idx)"
            @click="onSlotTap(slot, idx)"
          >
            <text class="detail__slot-time">{{ formatHm(slot.startAt) }}</text>
            <text class="detail__slot-price">¥{{ ((slot.priceFen || 0) / 100).toFixed(0) }}</text>
            <text v-if="slot.status === 'SOLD'" class="detail__slot-flag">已满</text>
          </view>
        </view>
      </view>

      <view v-if="selectedRange" class="detail__bar bk-safe-bottom">
        <view class="detail__bar-info">
          <text>{{ selectedRange }}</text>
          <text class="detail__bar-sum">约 ¥{{ (selectedSumFen / 100).toFixed(2) }}</text>
        </view>
        <bk-button text="去下单（下批开放）" @click="onBookTap" />
      </view>
    </view>

    <bk-loading v-if="loading" text="加载中" />
  </view>
</template>

<script>
/**
 * 房间详情 + 选时段（下单在 05 批）
 */
import { getRoom, getRoomAvailability } from '@/api/room'

function pad(n) {
  return n < 10 ? `0${n}` : `${n}`
}

function toYmd(date) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

export default {
  data() {
    return {
      loading: false,
      notOpen: false,
      errorMsg: '',
      roomId: '',
      room: null,
      selectedDate: '',
      dateOptions: [],
      slots: [],
      selectedIndexes: [],
    }
  },
  computed: {
    images() {
      if (this.room?.imageUrls?.length) return this.room.imageUrls
      if (this.room?.coverUrl) return [this.room.coverUrl]
      return []
    },
    selectedRange() {
      if (!this.selectedIndexes.length) return ''
      const first = this.slots[this.selectedIndexes[0]]
      const last = this.slots[this.selectedIndexes[this.selectedIndexes.length - 1]]
      if (!first || !last) return ''
      return `${this.formatHm(first.startAt)}–${this.formatHm(last.endAt)}`
    },
    selectedSumFen() {
      return this.selectedIndexes.reduce((sum, i) => sum + (this.slots[i]?.priceFen || 0), 0)
    },
  },
  onLoad(query) {
    this.roomId = query?.id || ''
    this.dateOptions = this.buildDates()
    this.selectedDate = this.dateOptions[0]?.value || toYmd(new Date())
    if (!this.roomId) {
      this.notOpen = true
      this.errorMsg = '缺少房间编号'
      return
    }
    this.fetchAll()
  },
  methods: {
    /**
     * 拉取详情与可约
     */
    async fetchAll() {
      this.loading = true
      this.notOpen = false
      try {
        this.room = await getRoom(this.roomId)
        await this.fetchAvailability()
      } catch (err) {
        this.notOpen = true
        this.errorMsg = err?.message || '加载失败'
      } finally {
        this.loading = false
      }
    },
    /**
     * 拉取某日 availability
     */
    async fetchAvailability() {
      this.selectedIndexes = []
      const data = await getRoomAvailability(this.roomId, this.selectedDate)
      this.slots = data?.slots || []
    },
    /**
     * 近 7 天日期选项
     */
    buildDates() {
      const week = ['日', '一', '二', '三', '四', '五', '六']
      const list = []
      const now = new Date()
      for (let i = 0; i < 7; i++) {
        const d = new Date(now.getFullYear(), now.getMonth(), now.getDate() + i)
        list.push({
          value: toYmd(d),
          label: i === 0 ? '今天' : `周${week[d.getDay()]}`,
          short: `${d.getMonth() + 1}/${d.getDate()}`,
        })
      }
      return list
    },
    async onDateTap(value) {
      if (value === this.selectedDate) return
      this.selectedDate = value
      this.loading = true
      try {
        await this.fetchAvailability()
      } finally {
        this.loading = false
      }
    },
    /**
     * 仅 OPEN 可点；连续多选
     */
    onSlotTap(slot, idx) {
      if (slot.status !== 'OPEN') return
      const selected = this.selectedIndexes
      if (!selected.length) {
        this.selectedIndexes = [idx]
        return
      }
      if (selected.includes(idx)) {
        this.selectedIndexes = selected.filter((i) => i !== idx).sort((a, b) => a - b)
        return
      }
      const min = selected[0]
      const max = selected[selected.length - 1]
      if (idx === min - 1 || idx === max + 1) {
        this.selectedIndexes = [...selected, idx].sort((a, b) => a - b)
        return
      }
      this.selectedIndexes = [idx]
    },
    slotClass(slot, idx) {
      return {
        'detail__slot--sold': slot.status === 'SOLD',
        'detail__slot--closed': slot.status === 'CLOSED',
        'detail__slot--on': this.selectedIndexes.includes(idx),
      }
    },
    /**
     * 从 ISO 时间取 HH:mm
     *
     * @param {string} iso
     */
    formatHm(iso) {
      if (!iso) return ''
      const m = String(iso).match(/T(\d{2}:\d{2})/)
      return m ? m[1] : iso
    },
    onBookTap() {
      uni.showToast({ title: '下单功能下批开放', icon: 'none' })
    },
  },
}
</script>

<style lang="scss" scoped>
.detail {
  padding-bottom: 160rpx;

  &__banner,
  &__banner-img {
    width: 100%;
    height: 360rpx;
    background: #eee;
  }

  &__card {
    margin: 24rpx 32rpx 0;
    padding: 24rpx;
    background: #fff;
    border-radius: 16rpx;
  }

  &__name {
    display: block;
    font-size: 34rpx;
    font-weight: 600;
  }

  &__price {
    display: block;
    margin-top: 8rpx;
    font-size: 30rpx;
    color: #e5484d;
  }

  &__meta,
  &__desc {
    display: block;
    margin-top: 8rpx;
    font-size: 26rpx;
    color: #666;
  }

  &__tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8rpx;
    margin-top: 12rpx;
  }

  &__tag {
    padding: 4rpx 12rpx;
    font-size: 22rpx;
    color: #1f6feb;
    background: rgba(31, 111, 235, 0.08);
    border-radius: 6rpx;
  }

  &__section {
    display: block;
    margin-bottom: 16rpx;
    font-size: 28rpx;
    font-weight: 600;
  }

  &__dates {
    white-space: nowrap;
  }

  &__date {
    display: inline-flex;
    flex-direction: column;
    align-items: center;
    margin-right: 16rpx;
    padding: 12rpx 20rpx;
    border-radius: 12rpx;
    background: #f5f6f8;

    &--on {
      background: rgba(31, 111, 235, 0.12);
      color: #1f6feb;
    }
  }

  &__date-label {
    font-size: 22rpx;
  }

  &__date-val {
    font-size: 26rpx;
    font-weight: 500;
  }

  &__slots {
    display: flex;
    flex-wrap: wrap;
    gap: 12rpx;
  }

  &__slot {
    width: calc(25% - 12rpx);
    padding: 12rpx 0;
    text-align: center;
    background: #f5f6f8;
    border-radius: 10rpx;
    font-size: 22rpx;

    &--sold,
    &--closed {
      opacity: 0.4;
    }

    &--on {
      background: rgba(31, 111, 235, 0.16);
      color: #1f6feb;
    }
  }

  &__slot-time {
    display: block;
  }

  &__slot-price {
    display: block;
    color: #888;
  }

  &__slot-flag {
    display: block;
    font-size: 20rpx;
    color: #999;
  }

  &__bar {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 24rpx;
    padding: 16rpx 32rpx;
    background: #fff;
    box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.06);
  }

  &__bar-info {
    display: flex;
    flex-direction: column;
    font-size: 26rpx;
  }

  &__bar-sum {
    color: #e5484d;
    font-weight: 600;
  }

  &__empty {
    padding-top: 160rpx;
  }
}
</style>
