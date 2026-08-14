<template>
  <view class="bk-page page">
    <bk-navbar title="Booking" :show-back="false" />

    <view class="page__hero">
      <image class="page__logo" src="/static/logo.png" mode="aspectFit" />
      <text class="page__title">房间预约</text>
      <text class="page__desc">扫码或输入企业 code 进入主页</text>
    </view>

    <view class="page__section">
      <input
        class="page__input"
        :value="code"
        placeholder="输入企业 code"
        @input="onCodeInput"
      />
      <bk-button text="进入企业主页" block @click="goTenantHome" />
      <bk-button class="page__user" type="default" text="个人中心" block @click="goUser" />
    </view>
  </view>
</template>

<script>
/**
 * 平台入口：?code= 直接进企业主页；也可手动输入 code
 */
import { useTenantStore } from '@/store/tenant'
import { parseTenantCode } from '@/utils/format'

export default {
  data() {
    return {
      code: '',
    }
  },
  onLoad(query) {
    const parsed = parseTenantCode(query)
    const stored = useTenantStore().tenantCode
    this.code = parsed || stored || ''
    if (parsed) {
      useTenantStore().setTenantCode(parsed)
      uni.redirectTo({ url: `/pages/tenant/home?code=${parsed}` })
    }
  },
  methods: {
    onCodeInput(e) {
      this.code = (e.detail?.value || '').trim()
    },
    goTenantHome() {
      const code = this.code || useTenantStore().tenantCode
      if (!code) {
        uni.showToast({ title: '请输入企业 code', icon: 'none' })
        return
      }
      useTenantStore().setTenantCode(code)
      uni.navigateTo({ url: `/pages/tenant/home?code=${code}` })
    },
    goUser() {
      uni.navigateTo({ url: '/pages/user/index' })
    },
  },
}
</script>

<style lang="scss" scoped>
.page {
  padding: 0 32rpx 48rpx;

  &__hero {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 48rpx 0 32rpx;
  }

  &__logo {
    width: 160rpx;
    height: 160rpx;
    margin-bottom: 24rpx;
  }

  &__title {
    font-size: 40rpx;
    font-weight: 600;
    color: $uni-text-color;
  }

  &__desc {
    margin-top: 12rpx;
    font-size: 26rpx;
    color: $uni-text-color-grey;
    text-align: center;
  }

  &__section {
    margin: 24rpx 0 8rpx;
  }

  &__input {
    margin-bottom: 24rpx;
    padding: 20rpx 24rpx;
    background: #fff;
    border-radius: 12rpx;
    font-size: 28rpx;
  }

  &__user {
    margin-top: 20rpx;
  }
}
</style>
