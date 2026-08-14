<template>
  <!-- 企业主页：展示资料、公告与上架房间摘要 -->
  <view class="bk-page home">
    <bk-navbar :title="tenantName" />

    <view v-if="closed" class="home__closed">
      <image
        v-if="home?.tenant?.logoUrl"
        class="home__closed-logo"
        :src="home.tenant.logoUrl"
        mode="aspectFill"
      />
      <text class="home__closed-name">{{ tenantName }}</text>
      <text class="home__closed-title">本店已歇业</text>
      <text class="home__closed-desc">暂时无法预约，请稍后再来</text>
    </view>

    <view v-else-if="notOpen" class="home__empty">
      <bk-empty :text="errorMsg || '企业未开业'" />
    </view>

    <view v-else-if="home" class="home__body">
      <swiper
        v-if="banners.length"
        class="home__banner"
        circular
        autoplay
        indicator-dots
      >
        <swiper-item v-for="(url, idx) in banners" :key="idx">
          <image class="home__banner-img" :src="url" mode="aspectFill" />
        </swiper-item>
      </swiper>

      <view class="home__card">
        <view class="home__title-row">
          <image
            v-if="home.tenant?.logoUrl"
            class="home__logo"
            :src="home.tenant.logoUrl"
            mode="aspectFill"
          />
          <view class="home__meta">
            <text class="home__name">{{ tenantName }}</text>
            <text v-if="home.home?.businessHours" class="home__hours">
              营业 {{ home.home.businessHours }}
            </text>
            <text v-if="home.tenant?.address" class="home__addr">{{ home.tenant.address }}</text>
          </view>
        </view>
        <view v-if="home.home?.notice" class="home__notice">{{ home.home.notice }}</view>
      </view>

      <view class="home__section">
        <text class="home__section-title">房间</text>
        <view v-if="!rooms.length" class="home__empty-inline">
          <bk-empty text="暂无上架房间" />
        </view>
        <view
          v-for="room in rooms"
          :key="room.id"
          class="home__room"
          @click="onRoomTap(room)"
        >
          <image class="home__room-cover" :src="room.coverUrl || '/static/logo.png'" mode="aspectFill" />
          <view class="home__room-info">
            <text class="home__room-name">{{ room.name }}</text>
            <text class="home__room-sub">
              {{ room.capacity ? `${room.capacity}人` : '' }}
              <text v-if="room.startingPriceFen"> · 起 ¥{{ fenToYuan(room.startingPriceFen) }}</text>
            </text>
            <view v-if="room.tags?.length" class="home__tags">
              <text v-for="tag in room.tags" :key="tag" class="home__tag">{{ tag }}</text>
            </view>
          </view>
        </view>
      </view>

      <view class="home__footer">
        <bk-button
          v-if="csEnabled"
          class="home__footer-btn"
          type="default"
          block
          text="在线客服"
          @click="goCs"
        />
        <bk-button
          class="home__footer-btn"
          type="default"
          block
          text="个人中心"
          @click="goUser"
        />
        <bk-button
          v-if="home.tenant?.contactMobile"
          type="default"
          block
          :text="`联系 ${home.tenant.contactMobile}`"
          @click="onCall"
        />
      </view>
    </view>

    <bk-loading v-if="loading" text="加载中" />
  </view>
</template>

<script>
/**
 * 企业主页：扫码/分享 ?code= 进入
 */
import { getTenantHome } from '@/api/tenant'
import { useTenantStore } from '@/store/tenant'
import { errorMessage, fenToYuan, parseTenantCode } from '@/utils/format'

export default {
  data() {
    return {
      loading: false,
      notOpen: false,
      closed: false,
      home: null,
      errorMsg: '',
    }
  },
  computed: {
    tenantName() {
      return this.home?.tenant?.name || (this.closed ? '本店' : '企业主页')
    },
    banners() {
      return this.home?.home?.banners || []
    },
    rooms() {
      return this.home?.rooms || []
    },
    csEnabled() {
      return !!this.home?.home?.csEnabled
    },
  },
  onLoad(query) {
    // 1. 解析 code / scene 并缓存
    const code = parseTenantCode(query)
    const tenantStore = useTenantStore()
    if (code) {
      tenantStore.setTenantCode(code)
    }
    const tenantCode = code || tenantStore.tenantCode
    if (!tenantCode) {
      this.notOpen = true
      this.errorMsg = '缺少企业 code'
      return
    }
    // 2. 拉取主页
    this.fetchHome(tenantCode)
  },
  onShareAppMessage() {
    const code = useTenantStore().tenantCode
    return {
      title: this.tenantName,
      path: `pages/tenant/home?code=${code || ''}`,
      imageUrl: this.home?.tenant?.logoUrl || '',
    }
  },
  onShareTimeline() {
    const code = useTenantStore().tenantCode
    return {
      title: this.tenantName,
      query: `code=${code || ''}`,
      imageUrl: this.home?.tenant?.logoUrl || '',
    }
  },
  methods: {
    fenToYuan,
    /**
     * 拉取企业主页
     *
     * @param {string} code
     */
    async fetchHome(code) {
      this.loading = true
      this.notOpen = false
      this.closed = false
      this.errorMsg = ''
      try {
        // 1. 拉取主页；CLOSED 时后端仍返回企业信息
        const data = await getTenantHome(code)
        this.home = data
        useTenantStore().setHome(data)
        if (data?.tenant?.status === 'CLOSED') {
          this.closed = true
        }
      } catch (err) {
        // 2. 20003 歇业；20002 未开业
        if (err && err.code === 20003) {
          this.closed = true
        } else if (err && err.code === 20002) {
          this.notOpen = true
          this.errorMsg = '企业未开业'
        } else {
          this.notOpen = true
          this.errorMsg = errorMessage(err, '加载失败')
        }
      } finally {
        this.loading = false
      }
    },
    onRoomTap(room) {
      uni.navigateTo({ url: `/pages/room/detail?id=${room.id}` })
    },
    onCall() {
      const phone = this.home?.tenant?.contactMobile
      if (!phone) return
      uni.makePhoneCall({ phoneNumber: phone })
    },
    goCs() {
      uni.navigateTo({ url: '/pages/cs/chat' })
    },
    goUser() {
      uni.navigateTo({ url: '/pages/user/index' })
    },
  },
}
</script>

<style lang="scss" scoped>
.home {
  padding-bottom: 48rpx;

  &__banner {
    height: 320rpx;
  }

  &__banner-img {
    width: 100%;
    height: 320rpx;
  }

  &__card {
    margin: 24rpx 32rpx;
    padding: 24rpx;
    background: #fff;
    border-radius: 16rpx;
  }

  &__title-row {
    display: flex;
    gap: 20rpx;
  }

  &__logo {
    width: 96rpx;
    height: 96rpx;
    border-radius: 12rpx;
    flex-shrink: 0;
  }

  &__meta {
    display: flex;
    flex-direction: column;
    gap: 8rpx;
  }

  &__name {
    font-size: 34rpx;
    font-weight: 600;
    color: #1a1a1a;
  }

  &__hours,
  &__addr {
    font-size: 24rpx;
    color: #888;
  }

  &__notice {
    margin-top: 16rpx;
    padding: 16rpx;
    font-size: 26rpx;
    color: #555;
    background: #f7f8fa;
    border-radius: 8rpx;
  }

  &__section {
    margin: 8rpx 32rpx 0;
  }

  &__section-title {
    display: block;
    margin-bottom: 16rpx;
    font-size: 30rpx;
    font-weight: 600;
  }

  &__room {
    display: flex;
    gap: 20rpx;
    margin-bottom: 20rpx;
    padding: 20rpx;
    background: #fff;
    border-radius: 16rpx;
  }

  &__room-cover {
    width: 160rpx;
    height: 160rpx;
    border-radius: 12rpx;
    flex-shrink: 0;
    background: #eee;
  }

  &__room-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 8rpx;
  }

  &__room-name {
    font-size: 30rpx;
    font-weight: 500;
  }

  &__room-sub {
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

  &__empty {
    padding-top: 160rpx;
  }

  &__footer {
    margin: 24rpx 32rpx 0;
  }

  &__footer-btn {
    margin-bottom: 16rpx;
  }

  &__closed {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 160rpx 48rpx 0;
  }

  &__closed-logo {
    width: 144rpx;
    height: 144rpx;
    border-radius: 24rpx;
    margin-bottom: 24rpx;
    background: #eee;
  }

  &__closed-name {
    font-size: 32rpx;
    font-weight: 600;
    color: #1a1a1a;
  }

  &__closed-title {
    margin-top: 24rpx;
    font-size: 40rpx;
    font-weight: 600;
    color: #333;
  }

  &__closed-desc {
    margin-top: 12rpx;
    font-size: 26rpx;
    color: #888;
  }
}
</style>
