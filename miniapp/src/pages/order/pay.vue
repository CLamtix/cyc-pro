<template>
  <!-- 支付：prepay → 微信支付 / mock 确认 → 订单详情 -->
  <view class="bk-page pay">
    <bk-navbar title="支付" />

    <view v-if="loadError" class="pay__empty">
      <bk-empty :text="loadError" />
    </view>

    <view v-else-if="order" class="pay__body">
      <view class="pay__card">
        <text class="pay__label">待支付</text>
        <text class="pay__amount">¥{{ fenToYuan(order.payAmountFen) }}</text>
        <text class="pay__meta">{{ order.roomName }} · {{ rangeText }}</text>
        <text v-if="expireText" class="pay__expire">{{ expireText }}</text>
      </view>

      <view class="pay__bar bk-safe-bottom">
        <bk-button
          :text="paying ? '支付中' : '立即支付'"
          :disabled="paying || expired"
          block
          @click="onPayTap"
        />
      </view>
    </view>

    <bk-loading v-if="loading" text="加载中" />
  </view>
</template>

<script>
/**
 * 支付页：拉起 wx.requestPayment；mock 时走 mock-confirm
 */
import { getOrder } from '@/api/order'
import { mockConfirmPay, prepay } from '@/api/payment'
import { useUserStore } from '@/store/user'
import { ensureLogin } from '@/utils/auth'
import { errorMessage, fenToYuan, formatHm } from '@/utils/format'

export default {
  data() {
    return {
      loading: false,
      paying: false,
      orderId: '',
      order: null,
      loadError: '',
      now: Date.now(),
      timer: null,
    }
  },
  computed: {
    rangeText() {
      if (!this.order) return ''
      return `${formatHm(this.order.startAt)}–${formatHm(this.order.endAt)}`
    },
    expireAtMs() {
      if (!this.order?.payExpireAt) return 0
      const t = Date.parse(this.order.payExpireAt)
      return Number.isFinite(t) ? t : 0
    },
    expired() {
      return this.expireAtMs > 0 && this.now >= this.expireAtMs
    },
    expireText() {
      if (!this.expireAtMs) return ''
      if (this.expired) return '订单已超时，请重新下单'
      const sec = Math.max(0, Math.floor((this.expireAtMs - this.now) / 1000))
      const m = Math.floor(sec / 60)
      const s = sec % 60
      return `剩余 ${m}:${s < 10 ? '0' : ''}${s} 请完成支付`
    },
  },
  async onLoad(query) {
    this.orderId = query?.id || ''
    this.timer = setInterval(() => {
      this.now = Date.now()
    }, 1000)
    const ok = await ensureLogin()
    if (!ok) return
    if (!this.orderId) {
      this.loadError = '缺少订单编号'
      return
    }
    await this.fetchOrder()
  },
  async onShow() {
    if (useUserStore().isLogin && this.orderId && !this.order) {
      await this.fetchOrder()
    }
  },
  onUnload() {
    if (this.timer) clearInterval(this.timer)
  },
  methods: {
    fenToYuan,
    /**
     * 拉取订单
     */
    async fetchOrder() {
      this.loading = true
      this.loadError = ''
      try {
        this.order = await getOrder(this.orderId)
        if (this.order?.status && this.order.status !== 'CREATED') {
          uni.redirectTo({ url: `/pages/order/detail?id=${this.orderId}` })
        }
      } catch (err) {
        this.loadError = errorMessage(err, '订单加载失败')
      } finally {
        this.loading = false
      }
    },
    /**
     * 预下单并调起支付
     */
    async onPayTap() {
      if (this.paying || this.expired) return
      const ok = await ensureLogin()
      if (!ok) return
      this.paying = true
      try {
        // 1. 预下单
        const params = await prepay(this.orderId)
        // 2. mock 环境无法调起微信，走确认接口
        if (params?.mock || params?.paySign === 'MOCK') {
          await mockConfirmPay(this.orderId)
          this.goDetail()
          return
        }
        // 3. 调起微信支付
        await this.requestWxPay(params)
        this.goDetail()
      } catch (err) {
        const msg = errorMessage(err, '')
        if (msg && !String(err?.errMsg || '').includes('cancel')) {
          uni.showToast({ title: msg || '支付未完成', icon: 'none' })
        } else if (String(err?.errMsg || '').includes('cancel')) {
          uni.showToast({ title: '已取消支付', icon: 'none' })
        }
      } finally {
        this.paying = false
      }
    },
    /**
     * uni.requestPayment
     *
     * @param {object} params
     */
    requestWxPay(params) {
      const pkg = params.package || params.packageValue
      return new Promise((resolve, reject) => {
        uni.requestPayment({
          provider: 'wxpay',
          timeStamp: String(params.timeStamp),
          nonceStr: params.nonceStr,
          package: pkg,
          signType: params.signType || 'RSA',
          paySign: params.paySign,
          success: resolve,
          fail: reject,
        })
      })
    },
    goDetail() {
      uni.redirectTo({ url: `/pages/order/detail?id=${this.orderId}&fromPay=1` })
    },
  },
}
</script>

<style lang="scss" scoped>
.pay {
  padding-bottom: 160rpx;

  &__card {
    margin: 48rpx 32rpx 0;
    padding: 48rpx 24rpx;
    background: #fff;
    border-radius: 16rpx;
    text-align: center;
  }

  &__label {
    display: block;
    font-size: 26rpx;
    color: #888;
  }

  &__amount {
    display: block;
    margin: 16rpx 0;
    font-size: 56rpx;
    font-weight: 600;
    color: #e5484d;
  }

  &__meta,
  &__expire {
    display: block;
    margin-top: 8rpx;
    font-size: 26rpx;
    color: #666;
  }

  &__bar {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    padding: 16rpx 32rpx;
    background: #fff;
  }

  &__empty {
    padding-top: 160rpx;
  }
}
</style>
