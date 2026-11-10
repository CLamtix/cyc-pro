<template>
  <view class="bk-empty">
    <image v-if="image" class="bk-empty__image" :src="image" mode="aspectFit" />
    <text class="bk-empty__text">{{ text }}</text>
    <view v-if="showAction" class="bk-empty__action" @click="$emit('action')">
      <text class="bk-empty__action-text">{{ actionText }}</text>
    </view>
  </view>
</template>

<script>
export default {
  name: 'BkEmpty',
  props: {
    text: {
      type: String,
      default: '暂无数据',
    },
    image: {
      type: String,
      default: '',
    },
    showAction: {
      type: Boolean,
      default: false,
    },
    actionText: {
      type: String,
      default: '重试',
    },
  },
  emits: ['action'],
}
</script>

<style lang="scss" scoped>
.bk-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80rpx 40rpx;

  &__image {
    width: 240rpx;
    height: 240rpx;
    margin-bottom: 24rpx;
  }

  &__text {
    font-size: 28rpx;
    color: $uni-text-color-grey;
  }

  &__action {
    margin-top: 32rpx;
    padding: 12rpx 40rpx;
    border: 1px solid $uni-color-primary;
    border-radius: 8rpx;
  }

  &__action-text {
    font-size: 26rpx;
    color: $uni-color-primary;
  }
}
</style>
