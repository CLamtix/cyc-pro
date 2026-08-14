<template>
  <!-- 确认订单：原价 / 会员价 / 积分抵扣后创建订单 -->
  <view class="bk-page create">
    <bk-navbar title="确认订单" />

    <view v-if="!draft && !roomId" class="create__empty">
      <bk-empty text="请先选择房间时段" />
    </view>

    <view v-else class="create__body">
      <view class="create__card">
        <text class="create__room">{{ roomName }}</text>
        <text class="create__range">{{ rangeText }}</text>
      </view>

      <view class="create__card">
        <view class="create__row">
          <text>原价</text>
          <text>¥{{ fenToYuan(amountFen) }}</text>
        </view>
        <view v-if="discountFen > 0" class="create__row">
          <text>会员优惠</text>
          <text class="create__minus">-¥{{ fenToYuan(discountFen) }}</text>
        </view>
        <view v-if="pointBalance > 0" class="create__row">
          <text>积分抵扣（可用 {{ pointBalance }}）</text>
          <input
            class="create__input"
            type="number"
            :value="pointDeduct"
            @input="onPointInput"
          />
        </view>
        <view v-if="pointDeductFen > 0" class="create__row">
          <text>积分抵扣金额</text>
          <text class="create__minus">-¥{{ fenToYuan(pointDeductFen) }}</text>
        </view>
        <view class="create__row create__row--sum">
          <text>实付</text>
          <text class="create__pay">¥{{ fenToYuan(payPreviewFen) }}</text>
        </view>
      </view>

      <view class="create__card">
        <text class="create__label">联系手机（选填）</text>
        <input
          class="create__mobile"
          type="number"
          maxlength="11"
          placeholder="便于商家联系"
          :value="contactMobile"
          @input="onMobileInput"
        />
      </view>

      <view class="create__bar bk-safe-bottom">
        <view class="create__bar-info">
          <text class="create__pay">¥{{ fenToYuan(payPreviewFen) }}</text>
        </view>
        <bk-button :text="submitting ? '提交中' : '提交订单'" :disabled="submitting" @click="onSubmit" />
      </view>
    </view>

    <bk-loading v-if="loading" text="加载中" />
  </view>
</template>

<script>
/**
 * 确认订单：创建订单后进入支付页
 */
import { createOrder } from '@/api/order'
import { getPointAccount } from '@/api/point'
import { getRoom } from '@/api/room'
import { useBookingStore } from '@/store/booking'
import { useTenantStore } from '@/store/tenant'
import { useUserStore } from '@/store/user'
import { ensureLogin } from '@/utils/auth'
import { errorMessage, fenToYuan, formatHm } from '@/utils/format'

export default {
  data() {
    return {
      loading: false,
      submitting: false,
      roomId: '',
      roomName: '',
      startAt: '',
      endAt: '',
      amountFen: 0,
      memberAmountFen: 0,
      pointBalance: 0,
      fenPerPoint: 1,
      maxDeductBp: 10000,
      pointDeduct: 0,
      contactMobile: '',
      draft: null,
    }
  },
  computed: {
    discountFen() {
      return Math.max((this.amountFen || 0) - (this.memberAmountFen || this.amountFen || 0), 0)
    },
    maxPointDeduct() {
      const payable = this.memberAmountFen || this.amountFen || 0
      const fen = Math.max(1, this.fenPerPoint || 1)
      const bp = this.maxDeductBp > 0 ? this.maxDeductBp : 10000
      const byAmount = Math.floor(payable / fen)
      const byRatio = Math.floor((payable * bp) / 10000 / fen)
      return Math.max(0, Math.min(this.pointBalance || 0, byAmount, byRatio))
    },
    pointDeductFen() {
      const fen = Math.max(1, this.fenPerPoint || 1)
      return Math.min(this.pointDeduct || 0, this.maxPointDeduct) * fen
    },
    payPreviewFen() {
      const base = this.memberAmountFen || this.amountFen || 0
      return Math.max(base - this.pointDeductFen, 0)
    },
    rangeText() {
      if (!this.startAt || !this.endAt) return ''
      return `${formatHm(this.startAt)}–${formatHm(this.endAt)}`
    },
  },
  async onLoad(query) {
    // 1. 草稿或 query 还原时段
    const bookingStore = useBookingStore()
    this.draft = bookingStore.draft
    this.roomId = query?.roomId || this.draft?.roomId || ''
    this.startAt = query?.startAt ? decodeURIComponent(query.startAt) : this.draft?.startAt || ''
    this.endAt = query?.endAt ? decodeURIComponent(query.endAt) : this.draft?.endAt || ''
    this.amountFen = Number(this.draft?.amountFen || 0)
    this.memberAmountFen = Number(this.draft?.memberAmountFen || this.amountFen)
    this.roomName = this.draft?.roomName || '房间'
    if (!this.roomId || !this.startAt || !this.endAt) {
      return
    }
    // 2. 强制登录
    const ok = await ensureLogin()
    if (!ok) return
    await this.bootstrap()
  },
  async onShow() {
    if (useUserStore().isLogin && this.roomId) {
      await this.fetchPoints()
    }
  },
  methods: {
    fenToYuan,
    /**
     * 补房间名与积分
     */
    async bootstrap() {
      this.loading = true
      try {
        if (!this.draft?.roomName) {
          const room = await getRoom(this.roomId)
          this.roomName = room?.name || this.roomName
        }
        await this.fetchPoints()
      } catch (err) {
        uni.showToast({ title: errorMessage(err, '加载失败'), icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    /**
     * 登录后拉积分
     */
    async fetchPoints() {
      if (!useUserStore().isLogin) {
        this.pointBalance = 0
        return
      }
      try {
        const data = await getPointAccount(useTenantStore().tenantCode)
        this.pointBalance = data?.balance || 0
        this.fenPerPoint = data?.fenPerPoint || 1
        this.maxDeductBp = data?.maxDeductBp || 10000
      } catch (e) {
        this.pointBalance = 0
      }
    },
    onPointInput(e) {
      const raw = Number(e.detail?.value || 0)
      const n = Number.isFinite(raw) ? Math.floor(raw) : 0
      this.pointDeduct = Math.max(0, Math.min(n, this.maxPointDeduct))
    },
    onMobileInput(e) {
      this.contactMobile = String(e.detail?.value || '')
    },
    /**
     * 创建订单并进入支付
     */
    async onSubmit() {
      if (this.submitting) return
      const ok = await ensureLogin()
      if (!ok) return
      const tenantCode = useTenantStore().tenantCode
      if (!tenantCode) {
        uni.showToast({ title: '缺少企业 code', icon: 'none' })
        return
      }
      this.submitting = true
      try {
        const data = await createOrder({
          tenantCode,
          roomId: Number(this.roomId),
          startAt: this.startAt,
          endAt: this.endAt,
          pointDeduct: this.pointDeduct > 0 ? this.pointDeduct : undefined,
          contactMobile: this.contactMobile || undefined,
        })
        useBookingStore().clearDraft()
        uni.redirectTo({ url: `/pages/order/pay?id=${data.orderId}` })
      } catch (err) {
        uni.showToast({ title: errorMessage(err, '下单失败'), icon: 'none' })
      } finally {
        this.submitting = false
      }
    },
  },
}
</script>

<style lang="scss" scoped>
.create {
  padding-bottom: 160rpx;

  &__card {
    margin: 24rpx 32rpx 0;
    padding: 24rpx;
    background: #fff;
    border-radius: 16rpx;
  }

  &__room {
    display: block;
    font-size: 32rpx;
    font-weight: 600;
  }

  &__range {
    display: block;
    margin-top: 8rpx;
    font-size: 26rpx;
    color: #666;
  }

  &__row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12rpx 0;
    font-size: 28rpx;

    &--sum {
      margin-top: 8rpx;
      border-top: 1px solid #f0f0f0;
      padding-top: 20rpx;
      font-weight: 600;
    }
  }

  &__minus {
    color: #1f6feb;
  }

  &__pay {
    color: #e5484d;
    font-weight: 600;
  }

  &__input {
    width: 160rpx;
    text-align: right;
    font-size: 28rpx;
    border-bottom: 1px solid #ddd;
  }

  &__label {
    display: block;
    margin-bottom: 12rpx;
    font-size: 26rpx;
    color: #666;
  }

  &__mobile {
    width: 100%;
    font-size: 28rpx;
  }

  &__bar {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 24rpx;
    padding: 16rpx 32rpx;
    background: #fff;
    box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.06);
  }

  &__empty {
    padding-top: 160rpx;
  }
}
</style>
