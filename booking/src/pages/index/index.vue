<template>
  <view class="bk-page page">
    <bk-navbar title="Booking" :show-back="false" />

    <view class="page__hero">
      <image class="page__logo" src="/static/logo.png" mode="aspectFit" />
      <text class="page__title">房间预约</text>
      <text class="page__desc">扫码或输入店铺 / 商户 code 进入</text>
    </view>

    <view class="page__section">
      <input
        class="page__input"
        :value="code"
        placeholder="输入店铺或商户 code"
        @input="onCodeInput"
      />
      <bk-button text="进入" block @click="goEntry" />
      <bk-button class="page__user" type="default" text="个人中心" block @click="goUser" />
    </view>
  </view>
</template>

<script>
/**
 * 平台入口：?code= 解析为店铺主页或商户选店
 */
import { resolveEntry } from '@/api/shop'
import { useShopStore } from '@/store/shop'
import { errorMessage, parseEntryCode } from '@/utils/format'

export default {
  data() {
    return {
      code: '',
      resolving: false,
    }
  },
  onLoad(query) {
    const parsed = parseEntryCode(query)
    const stored = useShopStore().shopCode
    this.code = parsed || stored || ''
    if (parsed) {
      this.enterByCode(parsed, true)
    }
  },
  methods: {
    onCodeInput(e) {
      this.code = (e.detail?.value || '').trim()
    },
    goEntry() {
      const code = this.code || useShopStore().shopCode
      if (!code) {
        uni.showToast({ title: '请输入 code', icon: 'none' })
        return
      }
      this.enterByCode(code, false)
    },
    /**
     * @param {string} code
     * @param {boolean} replace 是否 redirect
     */
    async enterByCode(code, replace) {
      if (this.resolving) return
      this.resolving = true
      try {
        const data = await resolveEntry(code)
        const nav = replace ? uni.redirectTo : uni.navigateTo
        if (data?.type === 'MERCHANT' && data.merchantCode) {
          nav({ url: `/pages/merchant/shops?code=${data.merchantCode}` })
          return
        }
        const shopCode = data?.shopCode || code
        useShopStore().setShopCode(shopCode)
        nav({ url: `/pages/shop/home?code=${shopCode}` })
      } catch (err) {
        uni.showToast({ title: errorMessage(err, '入口无效'), icon: 'none' })
      } finally {
        this.resolving = false
      }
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
