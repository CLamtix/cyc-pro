<template>
  <!-- 我的订单：分页列表 -->
  <view class="bk-page list">
    <bk-navbar title="我的订单" />

    <scroll-view
      class="list__scroll"
      scroll-y
      :style="{ height: scrollHeight }"
      @scrolltolower="loadMore"
    >
      <view v-if="!orders.length && !loading" class="list__empty">
        <bk-empty text="暂无订单" />
      </view>

      <view
        v-for="item in orders"
        :key="item.orderId"
        class="list__card"
        @click="goDetail(item)"
      >
        <view class="list__head">
          <text class="list__room">{{ item.roomName || '房间' }}</text>
          <text class="list__status">{{ statusLabel(item.status) }}</text>
        </view>
        <text class="list__time">{{ rangeText(item) }}</text>
        <view class="list__foot">
          <text class="list__no">{{ item.orderNo }}</text>
          <text class="list__pay">¥{{ fenToYuan(item.payAmountFen) }}</text>
        </view>
      </view>

      <view v-if="orders.length" class="list__tip">
        <text>{{ finished ? '没有更多了' : loadingMore ? '加载中…' : '上拉加载更多' }}</text>
      </view>
    </scroll-view>

    <bk-loading v-if="loading && !orders.length" text="加载中" />
  </view>
</template>

<script>
/**
 * 我的订单列表：分页拉取，点击进详情
 */
import { getOrderPage } from '@/api/order'
import { useTenantStore } from '@/store/tenant'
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

const PAGE_SIZE = 10

export default {
  data() {
    return {
      loading: false,
      loadingMore: false,
      orders: [],
      pageNo: 1,
      total: 0,
      finished: false,
      scrollHeight: '100vh',
      statusFilter: '',
    }
  },
  async onLoad(query) {
    this.statusFilter = query?.status || ''
    try {
      const info = uni.getSystemInfoSync()
      this.scrollHeight = `${(info.windowHeight || 600) - 64}px`
    } catch (e) {
      // keep default
    }
    const ok = await ensureLogin()
    if (!ok) return
    await this.reload()
  },
  async onShow() {
    if (useUserStore().isLogin && this.orders.length) {
      await this.reload()
    }
  },
  methods: {
    fenToYuan,
    statusLabel(status) {
      return STATUS_MAP[status] || status || ''
    },
    rangeText(item) {
      if (!item) return ''
      const day = formatDateTime(item.startAt).slice(0, 10)
      return `${day} ${formatHm(item.startAt)}–${formatHm(item.endAt)}`
    },
    /**
     * 重新加载第一页
     */
    async reload() {
      this.pageNo = 1
      this.finished = false
      this.orders = []
      await this.fetchPage(false)
    },
    /**
     * 拉取一页
     *
     * @param {boolean} append
     */
    async fetchPage(append) {
      if (append) {
        if (this.loadingMore || this.finished) return
        this.loadingMore = true
      } else {
        this.loading = true
      }
      try {
        // 1. 按当前企业筛选（可选）
        const tenantCode = useTenantStore().tenantCode || undefined
        const data = await getOrderPage({
          pageNo: this.pageNo,
          pageSize: PAGE_SIZE,
          tenantCode,
          status: this.statusFilter || undefined,
        })
        const list = data?.list || []
        this.total = data?.total || 0
        this.orders = append ? this.orders.concat(list) : list
        this.finished = this.orders.length >= this.total || list.length < PAGE_SIZE
      } catch (err) {
        uni.showToast({ title: errorMessage(err, '加载失败'), icon: 'none' })
      } finally {
        this.loading = false
        this.loadingMore = false
      }
    },
    loadMore() {
      if (this.finished || this.loadingMore || this.loading) return
      this.pageNo += 1
      this.fetchPage(true)
    },
    goDetail(item) {
      const id = item?.orderId
      if (!id) return
      uni.navigateTo({ url: `/pages/order/detail?id=${id}` })
    },
  },
}
</script>

<style lang="scss" scoped>
.list {
  &__scroll {
    box-sizing: border-box;
    padding: 16rpx 32rpx 48rpx;
  }

  &__card {
    margin-bottom: 20rpx;
    padding: 24rpx;
    background: #fff;
    border-radius: 16rpx;
  }

  &__head {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  &__room {
    font-size: 30rpx;
    font-weight: 600;
  }

  &__status {
    font-size: 24rpx;
    color: $uni-color-primary;
  }

  &__time {
    display: block;
    margin-top: 12rpx;
    font-size: 26rpx;
    color: #666;
  }

  &__foot {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 16rpx;
  }

  &__no {
    font-size: 22rpx;
    color: #999;
  }

  &__pay {
    font-size: 30rpx;
    font-weight: 600;
    color: #e5484d;
  }

  &__tip {
    padding: 24rpx 0;
    text-align: center;
    font-size: 24rpx;
    color: #999;
  }

  &__empty {
    padding-top: 160rpx;
  }
}
</style>
