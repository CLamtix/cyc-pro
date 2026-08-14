<script>
/**
 * 小程序入口：扫码/分享带来的 code 写入当前企业上下文
 */
import { useTenantStore } from '@/store/tenant'
import { parseTenantCode } from '@/utils/format'

export default {
  onLaunch(options) {
    try {
      const code = parseTenantCode(options?.query)
      if (code) {
        useTenantStore().setTenantCode(code)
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
