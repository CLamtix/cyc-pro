<template>
  <button
    class="bk-button"
    :class="[
      `bk-button--${type}`,
      `bk-button--${size}`,
      { 'bk-button--block': block, 'bk-button--disabled': disabled || loading },
    ]"
    :disabled="disabled || loading"
    :loading="loading"
    hover-class="bk-button--hover"
    @click="onClick"
  >
    <slot>{{ text }}</slot>
  </button>
</template>

<script>
export default {
  name: 'BkButton',
  props: {
    text: {
      type: String,
      default: '',
    },
    type: {
      type: String,
      default: 'primary', // primary | default | warn
    },
    size: {
      type: String,
      default: 'medium', // small | medium | large
    },
    block: {
      type: Boolean,
      default: false,
    },
    disabled: {
      type: Boolean,
      default: false,
    },
    loading: {
      type: Boolean,
      default: false,
    },
  },
  emits: ['click'],
  methods: {
    onClick(e) {
      if (this.disabled || this.loading) return
      this.$emit('click', e)
    },
  },
}
</script>

<style lang="scss" scoped>
.bk-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin: 0;
  padding: 0 32rpx;
  border: none;
  border-radius: 12rpx;
  font-size: 28rpx;
  line-height: 1.4;

  &::after {
    border: none;
  }

  &--block {
    display: flex;
    width: 100%;
  }

  &--small {
    min-height: 56rpx;
    font-size: 24rpx;
  }

  &--medium {
    min-height: 72rpx;
  }

  &--large {
    min-height: 88rpx;
    font-size: 32rpx;
  }

  &--primary {
    background: $uni-color-primary;
    color: #fff;
  }

  &--default {
    background: #f5f5f5;
    color: $uni-text-color;
  }

  &--warn {
    background: $uni-color-error;
    color: #fff;
  }

  &--hover {
    opacity: 0.85;
  }

  &--disabled {
    opacity: $uni-opacity-disabled;
  }
}
</style>
