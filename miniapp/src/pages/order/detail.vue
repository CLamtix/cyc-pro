<template>
  <!-- 订单详情：待支付 / 开闸 / 结束 -->
  <view class="bk-page detail">
    <bk-navbar title="订单详情" />

    <view v-if="loadError" class="detail__empty">
      <bk-empty :text="loadError" />
    </view>

    <view v-else-if="order" class="detail__body">
      <view class="detail__card">
        <text class="detail__status">{{ statusLabel }}</text>
        <text class="detail__no">单号 {{ order.orderNo }}</text>
        <text v-if="powerHint" class="detail__power">{{ powerHint }}</text>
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
          v-if="canStart"
          text="开启电源"
          block
          :loading="acting"
          :disabled="acting"
          @click="onStart"
        />
        <bk-button
          v-if="canFinish"
          text="结束使用"
          block
          type="warn"
          :loading="acting"
          :disabled="acting"
          @click="onFinish"
        />
        <bk-button
          v-if="canCancel"
          class="detail__secondary"
          type="default"
          text="取消订单"
          block
          :disabled="cancelling || acting"
          @click="onCancel"
        />
        <bk-button
          class="detail__secondary"
          type="default"
          text="联系客服"
          block
          @click="goCs"
        />
      </view>
    </view>

    <bk-loading v-if="loading" text="加载中" />
  </view>
</template>

<script>
/**
 * 订单详情：支付/取消；PAID 时段内开闸；IN_USE 结束；26002 引导客服
 */
import { cancelOrder, finishOrder, getOrder, startOrder } from '@/api/order'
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

/** 设备离线，引导客服 */
const IOT_OFFLINE_CODE = 26002

export default {
  data() {
    return {
      loading: false,
      cancelling: false,
      acting: false,
      orderId: '',
      order: null,
      loadError: '',
      fromPay: false,
      pollTimer: null,
      nowTick: Date.now(),
      tickTimer: null,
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
    inWindow() {
      if (!this.order?.startAt || !this.order?.endAt) return false
      const now = this.nowTick
      const start = new Date(this.order.startAt).getTime()
      const end = new Date(this.order.endAt).getTime()
      if (Number.isNaN(start) || Number.isNaN(end)) return false
      return now >= start && now <= end
    },
    canPay() {
      return this.order?.status === 'CREATED'
    },
    canCancel() {
      return this.order?.status === 'CREATED'
    },
    canStart() {
      return this.order?.status === 'PAID' && this.inWindow
    },
    canFinish() {
      return this.order?.status === 'IN_USE'
    },
    powerHint() {
      if (!this.order) return ''
      if (this.order.powerStatus === 'ON') return '电源已开'
      if (this.order.status === 'PAID' && !this.inWindow) {
        const now = this.nowTick
        const start = new Date(this.order.startAt).getTime()
        if (!Number.isNaN(start) && now < start) return '未到预约开始时间'
        return '已过预约结束时间'
      }
      return ''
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
    this.tickTimer = setInterval(() => {
      this.nowTick = Date.now()
    }, 30000)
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
    if (this.tickTimer) clearInterval(this.tickTimer)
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
    goCs() {
      uni.navigateTo({ url: '/pages/cs/chat' })
    },
    /**
     * 开闸失败：26002 引导客服
     *
     * @param {any} err
     */
    handleStartError(err) {
      const msg = errorMessage(err, '开闸失败')
      if (err && err.code === IOT_OFFLINE_CODE) {
        uni.showModal({
          title: '设备离线',
          content: `${msg}，是否联系客服？`,
          confirmText: '联系客服',
          success: (r) => {
            if (r.confirm) this.goCs()
          },
        })
        return
      }
      uni.showToast({ title: msg, icon: 'none' })
    },
    /**
     * 开启电源
     */
    async onStart() {
      if (this.acting || !this.canStart) return
      this.acting = true
      try {
        // 1. 调用开闸；成功刷新状态
        await startOrder(this.orderId)
        uni.showToast({ title: '电源已开', icon: 'none' })
        await this.fetchOrder()
      } catch (err) {
        this.handleStartError(err)
      } finally {
        this.acting = false
      }
    },
    /**
     * 提前结束
     */
    async onFinish() {
      if (this.acting || !this.canFinish) return
      const ok = await new Promise((resolve) => {
        uni.showModal({
          title: '结束使用',
          content: '确认提前结束并关闸？',
          success: (r) => resolve(r.confirm),
          fail: () => resolve(false),
        })
      })
      if (!ok) return
      this.acting = true
      try {
        await finishOrder(this.orderId)
        uni.showToast({ title: '已结束', icon: 'none' })
        await this.fetchOrder()
      } catch (err) {
        uni.showToast({ title: errorMessage(err, '结束失败'), icon: 'none' })
      } finally {
        this.acting = false
      }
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

  &__power {
    display: block;
    margin-top: 12rpx;
    font-size: 26rpx;
    color: $uni-color-primary;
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

  &__secondary {
    margin-top: 20rpx;
  }

  &__empty {
    padding-top: 160rpx;
  }
}
</style>
