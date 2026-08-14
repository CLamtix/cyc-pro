<template>
  <!-- 微信登录：Token 过期回跳，保留 tenantCode -->
  <view class="bk-page login">
    <bk-navbar title="登录" />
    <view class="login__card">
      <text class="login__title">微信授权登录</text>
      <text class="login__desc">下单与支付前需要登录。当前企业不会因重新登录而丢失。</text>
      <bk-button
        :text="loading ? '登录中' : '微信一键登录'"
        :disabled="loading"
        block
        @click="onLoginTap"
      />
    </view>
  </view>
</template>

<script>
/**
 * 登录页：wx.login 换 Token，成功后回跳 redirect
 */
import { silentWxLogin } from '@/utils/auth'
import { errorMessage } from '@/utils/format'
import { useTenantStore } from '@/store/tenant'

export default {
  data() {
    return {
      loading: false,
      redirect: '',
    }
  },
  onLoad(query) {
    this.redirect = query?.redirect ? decodeURIComponent(query.redirect) : ''
  },
  methods: {
    /**
     * 微信登录
     */
    async onLoginTap() {
      if (this.loading) return
      this.loading = true
      try {
        // 1. 调起微信 login，请求带当前 tenantCode
        await silentWxLogin()
        this.afterLogin()
      } catch (err) {
        uni.showToast({ title: errorMessage(err, '登录失败，请在微信小程序中重试'), icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    /**
     * 回跳原页面，保留 tenantCode
     */
    afterLogin() {
      const pages = getCurrentPages()
      if (pages.length > 1) {
        uni.navigateBack()
        return
      }
      const redirect = this.redirect
      if (redirect && redirect.startsWith('/pages/')) {
        uni.redirectTo({ url: redirect })
        return
      }
      const code = useTenantStore().tenantCode
      if (code) {
        uni.redirectTo({ url: `/pages/tenant/home?code=${code}` })
        return
      }
      uni.reLaunch({ url: '/pages/index/index' })
    },
  },
}
</script>

<style lang="scss" scoped>
.login {
  padding: 48rpx 32rpx;

  &__card {
    padding: 48rpx 32rpx;
    background: #fff;
    border-radius: 16rpx;
  }

  &__title {
    display: block;
    font-size: 36rpx;
    font-weight: 600;
  }

  &__desc {
    display: block;
    margin: 16rpx 0 40rpx;
    font-size: 26rpx;
    color: #888;
    line-height: 1.5;
  }
}
</style>
