<template>
  <!-- 个人中心：订单 / 会员 / 客服 / 登录态 -->
  <view class="bk-page user">
    <bk-navbar title="个人中心" :show-back="true" />

    <view class="user__profile">
      <image class="user__avatar" :src="avatar" mode="aspectFill" />
      <view class="user__meta">
        <text class="user__name">{{ displayName }}</text>
        <text class="user__tenant">{{ tenantLabel }}</text>
      </view>
      <bk-button
        v-if="!isLogin"
        size="small"
        text="登录"
        @click="onLogin"
      />
    </view>

    <view class="user__menu">
      <view class="user__item" @click="goOrders">
        <text>我的订单</text>
        <text class="user__arrow">›</text>
      </view>
      <view class="user__item" @click="goMember">
        <text>会员与积分</text>
        <text class="user__arrow">›</text>
      </view>
      <view class="user__item" @click="goCs">
        <text>在线客服</text>
        <text class="user__arrow">›</text>
      </view>
      <view v-if="tenantCode" class="user__item" @click="goHome">
        <text>企业主页</text>
        <text class="user__arrow">›</text>
      </view>
    </view>

    <view v-if="isLogin" class="user__logout">
      <bk-button type="default" block text="退出登录" @click="onLogout" />
    </view>
  </view>
</template>

<script>
/**
 * 个人中心：入口聚合订单、会员、客服
 */
import { useTenantStore } from '@/store/tenant'
import { useUserStore } from '@/store/user'
import { ensureLogin, goLogin } from '@/utils/auth'

export default {
  data() {
    return {}
  },
  computed: {
    isLogin() {
      return useUserStore().isLogin
    },
    profile() {
      return useUserStore().profile || {}
    },
    displayName() {
      if (!this.isLogin) return '未登录'
      return this.profile.nickname || this.profile.mobile || '微信用户'
    },
    avatar() {
      return this.profile.avatar || '/static/logo.png'
    },
    tenantCode() {
      return useTenantStore().tenantCode || ''
    },
    tenantLabel() {
      const home = useTenantStore().home
      const name = home?.tenant?.name
      if (name) return name
      return this.tenantCode ? `企业 ${this.tenantCode}` : '未选择企业'
    },
  },
  methods: {
    async onLogin() {
      const ok = await ensureLogin()
      if (!ok) goLogin()
    },
    onLogout() {
      useUserStore().logout()
      uni.showToast({ title: '已退出', icon: 'none' })
    },
    async goOrders() {
      const ok = await ensureLogin()
      if (!ok) return
      uni.navigateTo({ url: '/pages/order/list' })
    },
    async goMember() {
      const ok = await ensureLogin()
      if (!ok) return
      if (!this.tenantCode) {
        uni.showToast({ title: '请先进入企业主页', icon: 'none' })
        return
      }
      uni.navigateTo({ url: '/pages/member/index' })
    },
    async goCs() {
      const ok = await ensureLogin()
      if (!ok) return
      if (!this.tenantCode) {
        uni.showToast({ title: '请先进入企业主页', icon: 'none' })
        return
      }
      uni.navigateTo({ url: '/pages/cs/chat' })
    },
    goHome() {
      if (!this.tenantCode) return
      uni.navigateTo({ url: `/pages/tenant/home?code=${this.tenantCode}` })
    },
  },
}
</script>

<style lang="scss" scoped>
.user {
  padding-bottom: 48rpx;

  &__profile {
    display: flex;
    align-items: center;
    margin: 24rpx 32rpx 0;
    padding: 28rpx;
    background: #fff;
    border-radius: 16rpx;
  }

  &__avatar {
    width: 96rpx;
    height: 96rpx;
    border-radius: 48rpx;
    background: #eee;
  }

  &__meta {
    flex: 1;
    margin-left: 24rpx;
    min-width: 0;
  }

  &__name {
    display: block;
    font-size: 32rpx;
    font-weight: 600;
  }

  &__tenant {
    display: block;
    margin-top: 8rpx;
    font-size: 24rpx;
    color: #888;
  }

  &__menu {
    margin: 24rpx 32rpx 0;
    background: #fff;
    border-radius: 16rpx;
    overflow: hidden;
  }

  &__item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 32rpx 28rpx;
    font-size: 30rpx;
    border-bottom: 1px solid #f3f3f3;

    &:last-child {
      border-bottom: none;
    }
  }

  &__arrow {
    font-size: 36rpx;
    color: #ccc;
  }

  &__logout {
    margin: 48rpx 32rpx 0;
  }
}
</style>
