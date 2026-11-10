<template>
  <!-- 店铺房间分页列表：点击店铺后进入 -->
  <view class="bk-page list">
    <bk-navbar :title="title" />

    <scroll-view
      class="list__scroll"
      scroll-y
      :style="{ height: scrollHeight }"
      @scrolltolower="loadMore"
    >
      <view v-if="!rooms.length && !loading" class="list__empty">
        <bk-empty text="暂无上架房间" />
      </view>

      <view
        v-for="room in rooms"
        :key="room.id"
        class="list__room"
        @click="onRoomTap(room)"
      >
        <image class="list__cover" :src="room.coverUrl || '/static/logo.png'" mode="aspectFill" />
        <view class="list__info">
          <text class="list__name">{{ room.name }}</text>
          <text class="list__sub">
            {{ room.capacity ? `${room.capacity}人` : '' }}
            <text v-if="room.startingPriceFen"> · 起 ¥{{ fenToYuan(room.startingPriceFen) }}</text>
          </text>
          <view v-if="room.tags?.length" class="list__tags">
            <text v-for="tag in room.tags" :key="tag" class="list__tag">{{ tag }}</text>
          </view>
        </view>
      </view>

      <view v-if="rooms.length" class="list__tip">
        <text>{{ finished ? '没有更多了' : loadingMore ? '加载中…' : '上拉加载更多' }}</text>
      </view>
    </scroll-view>

    <bk-loading v-if="loading && !rooms.length" text="加载中" />
  </view>
</template>

<script>
/**
 * 店铺房间分页列表：上拉加载，点击进详情
 */
import { getRoomPage } from '@/api/room'
import { useShopStore } from '@/store/shop'
import { errorMessage, fenToYuan, parseEntryCode } from '@/utils/format'

const PAGE_SIZE = 10

export default {
  data() {
    return {
      loading: false,
      loadingMore: false,
      rooms: [],
      pageNo: 1,
      total: 0,
      finished: false,
      scrollHeight: '100vh',
      shopCode: '',
      shopName: '',
    }
  },
  computed: {
    title() {
      return this.shopName || '房间列表'
    },
  },
  onLoad(query) {
    const code = parseEntryCode(query) || useShopStore().shopCode
    this.shopCode = code || ''
    this.shopName = query?.name ? decodeURIComponent(query.name) : ''
    if (this.shopCode) {
      useShopStore().setShopCode(this.shopCode)
    }
    try {
      const info = uni.getSystemInfoSync()
      this.scrollHeight = `${(info.windowHeight || 600) - 64}px`
    } catch (e) {
      // keep default
    }
    if (!this.shopCode) {
      uni.showToast({ title: '缺少店铺 code', icon: 'none' })
      return
    }
    this.reload()
  },
  methods: {
    fenToYuan,
    /**
     * 重新加载第一页
     */
    async reload() {
      this.pageNo = 1
      this.finished = false
      this.rooms = []
      await this.fetchPage(false)
    },
    /**
     * 拉取一页
     *
     * @param {boolean} append
     */
    async fetchPage(append) {
      if (append) {
        if (this.loadingMore || this.finished) return
        this.loadingMore = true
      } else {
        this.loading = true
      }
      try {
        const data = await getRoomPage({
          shopCode: this.shopCode,
          pageNo: this.pageNo,
          pageSize: PAGE_SIZE,
        })
        const list = data?.list || []
        this.total = data?.total || 0
        this.rooms = append ? this.rooms.concat(list) : list
        this.finished = this.rooms.length >= this.total || list.length < PAGE_SIZE
      } catch (err) {
        uni.showToast({ title: errorMessage(err, '加载失败'), icon: 'none' })
      } finally {
        this.loading = false
        this.loadingMore = false
      }
    },
    loadMore() {
      if (this.finished || this.loadingMore || this.loading) return
      this.pageNo += 1
      this.fetchPage(true)
    },
    onRoomTap(room) {
      if (!room?.id) return
      uni.navigateTo({ url: `/pages/room/detail?id=${room.id}` })
    },
  },
}
</script>

<style lang="scss" scoped>
.list {
  &__scroll {
    box-sizing: border-box;
    padding: 16rpx 32rpx 48rpx;
  }

  &__room {
    display: flex;
    gap: 20rpx;
    margin-bottom: 20rpx;
    padding: 20rpx;
    background: #fff;
    border-radius: 16rpx;
  }

  &__cover {
    width: 160rpx;
    height: 160rpx;
    border-radius: 12rpx;
    flex-shrink: 0;
    background: #eee;
  }

  &__info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 8rpx;
  }

  &__name {
    font-size: 30rpx;
    font-weight: 500;
  }

  &__sub {
    font-size: 24rpx;
    color: #888;
  }

  &__tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8rpx;
  }

  &__tag {
    padding: 4rpx 12rpx;
    font-size: 22rpx;
    color: #1f6feb;
    background: rgba(31, 111, 235, 0.08);
    border-radius: 6rpx;
  }

  &__tip {
    padding: 24rpx 0;
    text-align: center;
    font-size: 24rpx;
    color: #999;
  }

  &__empty {
    padding-top: 160rpx;
  }
}
</style>
