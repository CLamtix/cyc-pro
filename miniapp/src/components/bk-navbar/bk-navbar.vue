<template>
  <view class="bk-navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
    <view class="bk-navbar__inner" :style="{ height: navBarHeight + 'px' }">
      <view v-if="showBack" class="bk-navbar__back" @click="onBack">
        <text class="bk-navbar__back-icon">‹</text>
      </view>
      <view class="bk-navbar__title">
        <slot>{{ title }}</slot>
      </view>
      <view class="bk-navbar__right">
        <slot name="right" />
      </view>
    </view>
  </view>
  <view v-if="fixed" class="bk-navbar__placeholder" :style="{ height: totalHeight + 'px' }" />
</template>

<script>
export default {
  name: 'BkNavbar',
  props: {
    title: {
      type: String,
      default: '',
    },
    showBack: {
      type: Boolean,
      default: true,
    },
    fixed: {
      type: Boolean,
      default: true,
    },
  },
  data() {
    return {
      statusBarHeight: 20,
      navBarHeight: 44,
    }
  },
  computed: {
    totalHeight() {
      return this.statusBarHeight + this.navBarHeight
    },
  },
  created() {
    try {
      const info = uni.getSystemInfoSync()
      this.statusBarHeight = info.statusBarHeight || 20
      // #ifdef MP-WEIXIN
      const menu = uni.getMenuButtonBoundingClientRect()
      if (menu && menu.height) {
        this.navBarHeight = (menu.top - this.statusBarHeight) * 2 + menu.height
      }
      // #endif
    } catch (e) {
      // ignore
    }
  },
  methods: {
    onBack() {
      const pages = getCurrentPages()
      if (pages.length > 1) {
        uni.navigateBack()
      } else {
        uni.reLaunch({ url: '/pages/merchant/shops' })
      }
    },
  },
}
</script>

<style lang="scss" scoped>
.bk-navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: #fff;

  &__inner {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0 24rpx;
  }

  &__back {
    position: absolute;
    left: 8rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 64rpx;
    height: 64rpx;
  }

  &__back-icon {
    font-size: 56rpx;
    line-height: 1;
    color: $uni-text-color;
  }

  &__title {
    max-width: 60%;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    font-size: 32rpx;
    font-weight: 600;
    color: $uni-text-color;
  }

  &__right {
    position: absolute;
    right: 24rpx;
    display: flex;
    align-items: center;
  }

  &__placeholder {
    width: 100%;
  }
}
</style>
