<template>
  <view v-if="visible" class="bk-loading" :class="{ 'bk-loading--fullscreen': fullscreen }">
    <view class="bk-loading__spinner" />
    <text v-if="text" class="bk-loading__text">{{ text }}</text>
  </view>
</template>

<script>
export default {
  name: 'BkLoading',
  props: {
    visible: {
      type: Boolean,
      default: true,
    },
    text: {
      type: String,
      default: '加载中',
    },
    fullscreen: {
      type: Boolean,
      default: false,
    },
  },
}
</script>

<style lang="scss" scoped>
.bk-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40rpx;

  &--fullscreen {
    position: fixed;
    inset: 0;
    z-index: 999;
    background: rgba(255, 255, 255, 0.72);
  }

  &__spinner {
    width: 48rpx;
    height: 48rpx;
    border: 4rpx solid #e5e5e5;
    border-top-color: $uni-color-primary;
    border-radius: 50%;
    animation: bk-spin 0.8s linear infinite;
  }

  &__text {
    margin-top: 16rpx;
    font-size: 24rpx;
    color: $uni-text-color-grey;
  }
}

@keyframes bk-spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
