<template>
  <view class="bk-page page">
    <bk-navbar title="Booking" :show-back="false" />

    <view class="page__hero">
      <image class="page__logo" src="/static/logo.png" mode="aspectFit" />
      <text class="page__title">房间预约</text>
      <text class="page__desc">uni-app 脚手架已就绪，可直接开发业务页面。</text>
    </view>

    <view class="page__section">
      <bk-button text="进入企业主页（示例 code）" block @click="goTenantHome" />
    </view>

    <bk-loading v-if="loading" text="加载中" />
    <bk-empty v-else text="扫码或分享链接带 ?code= 进入企业主页" />
  </view>
</template>

<script>
/**
 * 预约首页入口
 */
import { useTenantStore } from '@/store/tenant'

export default {
  data() {
    return {
      loading: false,
    }
  },
  methods: {
    goTenantHome() {
      const code = useTenantStore().tenantCode || 'demo'
      uni.navigateTo({ url: `/pages/tenant/home?code=${code}` })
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
}
</style>
