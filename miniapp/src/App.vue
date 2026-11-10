<script>
/**
 * 小程序入口：扫码/分享带来的 code 写入店铺上下文（页面 onLoad 负责跳转）
 */
import { useShopStore } from '@/store/shop'
import { parseEntryCode } from '@/utils/format'

export default {
  onLaunch(options) {
    try {
      const code = parseEntryCode(options?.query)
      if (code) {
        useShopStore().setShopCode(code)
      }
    } catch (e) {
      // Pinia 未就绪时忽略，页面 onLoad 会再写一次
    }
  },
  onShow() {},
  onHide() {},
}
</script>

<style lang="scss">
@import '@/styles/common.scss';
</style>
