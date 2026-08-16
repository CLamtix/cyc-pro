<template>
  <view class="bk-page">
    <bk-loading text="跳转中" />
  </view>
</template>

<script>
/**
 * 兼容旧路径 pages/tenant/home?code= → 店铺主页
 */
import { parseEntryCode } from '@/utils/format'

export default {
  onLoad(query) {
    const code = parseEntryCode(query)
    const url = code
      ? `/pages/shop/home?code=${encodeURIComponent(code)}`
      : '/pages/shop/home'
    uni.redirectTo({ url })
  },
}
</script>
