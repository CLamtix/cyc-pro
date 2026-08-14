<template>
  <!-- 订单详情（本批不含开闸） -->
  <view class="bk-page detail">
    <bk-navbar title="订单详情" />

    <view v-if="loadError" class="detail__empty">
      <bk-empty :text="loadError" />
    </view>

    <view v-else-if="order" class="detail__body">
      <view class="detail__card">
        <text class="detail__status">{{ statusLabel }}</text>
        <text class="detail__no">单号 {{ order.orderNo }}</text>
      </view>

      <view class="detail__card">
        <view class="detail__row">
          <text>房间</text>
          <text>{{ order.roomName }}</text>
        </view>
        <view class="detail__row">
          <text>时段</text>
          <text>{{ rangeText }}</text>
        </view>
        <view class="detail__row">
          <text>原价</text>
          <text>¥{{ fenToYuan(order.amountFen) }}</text>
        </view>
        <view v-if="order.discountFen" class="detail__row">
          <text>优惠</text>
          <text>-¥{{ fenToYuan(order.discountFen) }}</text>
        </view>
        <view v-if="order.pointDeductFen" class="detail__row">
          <text>积分抵扣</text>
          <text>-¥{{ fenToYuan(order.pointDeductFen) }}</text>
        </view>
        <view class="detail__row detail__row--sum">
          <text>实付</text>
          <text class="detail__pay">¥{{ fenToYuan(order.payAmountFen) }}</text>
        </view>
      </view>

      <view class="detail__actions">
        <bk-button
          v-if="canPay"
          text="去支付"
          block
          @click="goPay"
        />
        <bk-button
          v-if="canCancel"
          class="detail__cancel"
          type="default"
          text="取消订单"
          block
          :disabled="cancelling"
          @click="onCancel"
        />
      </view>
    </view>

    <bk-loading v-if="loading" text="加载中" />
  </view>
</template>

<script>
/**
 * 订单详情：展示状态与金额；待支付可继续支付或取消。不含开闸。
 */
import { cancelOrder, getOrder } from '@/api/order'
import { useUserStore } from '@/store/user'
import { ensureLogin } from '@/utils/auth'
import { errorMessage, fenToYuan, formatDateTime, formatHm } from '@/utils/format'

const STATUS_MAP = {
  CREATED: '待支付',
  PAID: '已支付',
  IN_USE: '使用中',
  COMPLETED: '已完成',
  CANCELLED: '已取消',
  CLOSED: '已关闭',
}

export default {
  data() {
    return {
      loading: false,
      cancelling: false,
      orderId: '',
      order: null,
      loadError: '',
      fromPay: false,
      pollTimer: null,
    }
  },
  computed: {
    statusLabel() {
      return STATUS_MAP[this.order?.status] || this.order?.status || ''
    },
    rangeText() {
      if (!this.order) return ''
      const day = formatDateTime(this.order.startAt).slice(0, 10)
      return `${day} ${formatHm(this.order.startAt)}–${formatHm(this.order.endAt)}`
    },
    canPay() {
      return this.order?.status === 'CREATED'
    },
    canCancel() {
      return this.order?.status === 'CREATED'
    },
  },
  async onLoad(query) {
    this.orderId = query?.id || ''
    this.fromPay = query?.fromPay === '1'
    const ok = await ensureLogin()
    if (!ok) return
    if (!this.orderId) {
      this.loadError = '缺少订单编号'
      return
    }
    await this.fetchOrder()
    if (this.fromPay && this.order?.status === 'CREATED') {
      this.pollPaid()
    }
  },
  async onShow() {
    if (useUserStore().isLogin && this.orderId && !this.order) {
      await this.fetchOrder()
    }
  },
  onUnload() {
    if (this.pollTimer) clearTimeout(this.pollTimer)
  },
  methods: {
    fenToYuan,
    /**
     * 拉取详情
     */
    async fetchOrder() {
      this.loading = true
      this.loadError = ''
      try {
        this.order = await getOrder(this.orderId)
      } catch (err) {
        this.loadError = errorMessage(err, '加载失败')
      } finally {
        this.loading = false
      }
    },
    /**
     * 支付回跳后短暂轮询，等待回调落账
     */
    pollPaid(left = 5) {
      if (left <= 0) return
      this.pollTimer = setTimeout(async () => {
        try {
          this.order = await getOrder(this.orderId)
          if (this.order?.status === 'CREATED') {
            this.pollPaid(left - 1)
          }
        } catch (e) {
          // 忽略轮询失败
        }
      }, 1200)
    },
    goPay() {
      uni.navigateTo({ url: `/pages/order/pay?id=${this.orderId}` })
    },
    /**
     * 取消待支付订单
     */
    async onCancel() {
      if (this.cancelling) return
      const res = await new Promise((resolve) => {
        uni.showModal({
          title: '取消订单',
          content: '确认取消该待支付订单？',
          success: (r) => resolve(r.confirm),
          fail: () => resolve(false),
        })
      })
      if (!res) return
      this.cancelling = true
      try {
        await cancelOrder(this.orderId, 'USER_CANCEL')
        uni.showToast({ title: '已取消', icon: 'none' })
        await this.fetchOrder()
      } catch (err) {
        uni.showToast({ title: errorMessage(err, '取消失败'), icon: 'none' })
      } finally {
        this.cancelling = false
      }
    },
  },
}
</script>

<style lang="scss" scoped>
.detail {
  padding-bottom: 48rpx;

  &__card {
    margin: 24rpx 32rpx 0;
    padding: 24rpx;
    background: #fff;
    border-radius: 16rpx;
  }

  &__status {
    display: block;
    font-size: 36rpx;
    font-weight: 600;
  }

  &__no {
    display: block;
    margin-top: 8rpx;
    font-size: 24rpx;
    color: #888;
  }

  &__row {
    display: flex;
    justify-content: space-between;
    padding: 12rpx 0;
    font-size: 28rpx;

    &--sum {
      margin-top: 8rpx;
      border-top: 1px solid #f0f0f0;
      padding-top: 20rpx;
      font-weight: 600;
    }
  }

  &__pay {
    color: #e5484d;
  }

  &__actions {
    margin: 40rpx 32rpx 0;
  }

  &__cancel {
    margin-top: 20rpx;
  }

  &__empty {
    padding-top: 160rpx;
  }
}
</style>
