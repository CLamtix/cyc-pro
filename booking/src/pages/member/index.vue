<template>
  <!-- 会员与积分：等级、余额、流水 -->
  <view class="bk-page member">
    <bk-navbar title="会员与积分" />

    <view v-if="loadError" class="member__empty">
      <bk-empty :text="loadError" />
    </view>

    <view v-else class="member__body">
      <view class="member__card member__card--hero">
        <text class="member__level">{{ member?.levelName || '会员' }}</text>
        <text class="member__code">{{ member?.levelCode || '' }}</text>
        <view class="member__points">
          <text class="member__balance">{{ point?.balance ?? 0 }}</text>
          <text class="member__unit">积分</text>
        </view>
        <text v-if="point?.frozen" class="member__frozen">冻结 {{ point.frozen }}</text>
        <text v-if="discountText" class="member__discount">{{ discountText }}</text>
      </view>

      <view class="member__section">
        <text class="member__section-title">积分明细</text>
        <view v-if="!ledgers.length && !loading" class="member__empty-inline">
          <bk-empty text="暂无流水" />
        </view>
        <view v-for="row in ledgers" :key="row.id" class="member__ledger">
          <view class="member__ledger-main">
            <text class="member__biz">{{ bizLabel(row.bizType) }}</text>
            <text class="member__time">{{ formatDateTime(row.createTime) }}</text>
          </view>
          <text
            class="member__change"
            :class="row.changeAmount > 0 ? 'member__change--plus' : 'member__change--minus'"
          >
            {{ row.changeAmount > 0 ? '+' : '' }}{{ row.changeAmount }}
          </text>
        </view>
        <view v-if="ledgers.length && !finished" class="member__more">
          <bk-button type="default" size="small" text="加载更多" :loading="loadingMore" @click="loadMore" />
        </view>
      </view>
    </view>

    <bk-loading v-if="loading && !member" text="加载中" />
  </view>
</template>

<script>
/**
 * 会员页：展示当前企业等级与积分，并分页流水
 */
import { getMemberMe } from '@/api/member'
import { getPointAccount, getPointLedgers } from '@/api/point'
import { useTenantStore } from '@/store/tenant'
import { useUserStore } from '@/store/user'
import { ensureLogin } from '@/utils/auth'
import { errorMessage, formatDateTime } from '@/utils/format'

const BIZ_MAP = {
  REWARD: '消费赠送',
  DEDUCT: '下单抵扣',
  ADJUST: '人工调整',
  ROLLBACK: '抵扣回滚',
}

const PAGE_SIZE = 20

export default {
  data() {
    return {
      loading: false,
      loadingMore: false,
      member: null,
      point: null,
      ledgers: [],
      pageNo: 1,
      total: 0,
      finished: false,
      loadError: '',
    }
  },
  computed: {
    discountText() {
      const bp = this.member?.discountBp
      if (bp == null || bp >= 10000) return ''
      return `会员折扣 ${(bp / 100).toFixed(0)}%`
    },
  },
  async onLoad() {
    const ok = await ensureLogin()
    if (!ok) return
    if (!useTenantStore().tenantCode) {
      this.loadError = '请先进入企业主页'
      return
    }
    await this.reload()
  },
  async onShow() {
    if (useUserStore().isLogin && useTenantStore().tenantCode && this.member) {
      await this.reload()
    }
  },
  methods: {
    formatDateTime,
    bizLabel(type) {
      return BIZ_MAP[type] || type || '变动'
    },
    /**
     * 刷新会员、积分与流水首页
     */
    async reload() {
      this.loading = true
      this.loadError = ''
      this.pageNo = 1
      this.finished = false
      try {
        // 1. 并行拉会员与积分余额
        const tenantCode = useTenantStore().tenantCode
        const [member, point] = await Promise.all([
          getMemberMe(tenantCode),
          getPointAccount(tenantCode),
        ])
        this.member = member
        this.point = point
        // 2. 拉流水第一页
        await this.fetchLedgers(false)
      } catch (err) {
        this.loadError = errorMessage(err, '加载失败')
      } finally {
        this.loading = false
      }
    },
    /**
     * 积分流水分页
     *
     * @param {boolean} append
     */
    async fetchLedgers(append) {
      if (append) this.loadingMore = true
      try {
        const data = await getPointLedgers({
          tenantCode: useTenantStore().tenantCode,
          pageNo: this.pageNo,
          pageSize: PAGE_SIZE,
        })
        const list = data?.list || []
        this.total = data?.total || 0
        this.ledgers = append ? this.ledgers.concat(list) : list
        this.finished = this.ledgers.length >= this.total || list.length < PAGE_SIZE
      } catch (err) {
        if (!append) throw err
        uni.showToast({ title: errorMessage(err, '加载失败'), icon: 'none' })
      } finally {
        this.loadingMore = false
      }
    },
    loadMore() {
      if (this.finished || this.loadingMore) return
      this.pageNo += 1
      this.fetchLedgers(true)
    },
  },
}
</script>

<style lang="scss" scoped>
.member {
  padding-bottom: 48rpx;

  &__card {
    margin: 24rpx 32rpx 0;
    padding: 28rpx;
    background: #fff;
    border-radius: 16rpx;

    &--hero {
      background: linear-gradient(135deg, #2f6bff 0%, #1a4fd8 100%);
      color: #fff;
    }
  }

  &__level {
    display: block;
    font-size: 36rpx;
    font-weight: 600;
  }

  &__code {
    display: block;
    margin-top: 6rpx;
    font-size: 22rpx;
    opacity: 0.8;
  }

  &__points {
    display: flex;
    align-items: baseline;
    margin-top: 28rpx;
  }

  &__balance {
    font-size: 56rpx;
    font-weight: 700;
    line-height: 1;
  }

  &__unit {
    margin-left: 12rpx;
    font-size: 26rpx;
  }

  &__frozen,
  &__discount {
    display: block;
    margin-top: 12rpx;
    font-size: 24rpx;
    opacity: 0.9;
  }

  &__section {
    margin: 32rpx 32rpx 0;
  }

  &__section-title {
    display: block;
    margin-bottom: 16rpx;
    font-size: 30rpx;
    font-weight: 600;
  }

  &__ledger {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 24rpx;
    margin-bottom: 12rpx;
    background: #fff;
    border-radius: 12rpx;
  }

  &__biz {
    display: block;
    font-size: 28rpx;
  }

  &__time {
    display: block;
    margin-top: 6rpx;
    font-size: 22rpx;
    color: #999;
  }

  &__change {
    font-size: 30rpx;
    font-weight: 600;

    &--plus {
      color: $uni-color-success;
    }

    &--minus {
      color: #e5484d;
    }
  }

  &__more {
    display: flex;
    justify-content: center;
    padding: 16rpx 0 8rpx;
  }

  &__empty,
  &__empty-inline {
    padding-top: 120rpx;
  }
}
</style>
