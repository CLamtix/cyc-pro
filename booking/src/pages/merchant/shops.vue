<template>
  <!-- 商户选店：小程序首页，默认展示配置商户下店铺列表 -->
  <view class="bk-page shops">
    <bk-navbar :title="merchantName" :show-back="false" />

    <view v-if="errorMsg" class="shops__empty">
      <bk-empty :text="errorMsg" />
    </view>

    <view v-else-if="data" class="shops__body">
      <view class="shops__header">
        <image
          v-if="data.logoUrl"
          class="shops__logo"
          :src="data.logoUrl"
          mode="aspectFill"
        />
        <view class="shops__meta">
          <text class="shops__name">{{ merchantName }}</text>
          <text class="shops__hint">请选择门店</text>
        </view>
      </view>

      <view v-if="!shops.length" class="shops__empty-inline">
        <bk-empty text="暂无可预约门店" />
      </view>

      <view
        v-for="shop in shops"
        :key="shop.shopCode"
        class="shops__item"
        @click="onShopTap(shop)"
      >
        <image
          class="shops__cover"
          :src="shop.logoUrl || data.logoUrl || '/static/logo.png'"
          mode="aspectFill"
        />
        <view class="shops__info">
          <text class="shops__shop-name">{{ shop.name }}</text>
          <text v-if="shop.address" class="shops__addr">{{ shop.address }}</text>
          <text v-if="shop.businessHours" class="shops__hours">营业 {{ shop.businessHours }}</text>
          <text class="shops__status" :class="statusClass(shop.status)">{{ statusText(shop.status) }}</text>
        </view>
        <text class="shops__arrow">›</text>
      </view>
    </view>

    <bk-loading v-if="loading" text="加载中" />
  </view>
</template>

<script>
/**
 * 小程序首页：默认展示配置商户下的店铺列表；?code= 可覆盖（店铺 / 商户码扫码进入）
 */
import config from '@/config'
import { getMerchantShops, resolveEntry } from '@/api/shop'
import { useShopStore } from '@/store/shop'
import { enterByCode, showEntryError } from '@/utils/entry'
import { errorMessage, parseEntryCode } from '@/utils/format'

export default {
  data() {
    return {
      loading: false,
      resolving: false,
      data: null,
      errorMsg: '',
    }
  },
  computed: {
    merchantName() {
      return this.data?.name || '选择门店'
    },
    shops() {
      return this.data?.shops || []
    },
  },
  async onLoad(query) {
    const entryCode = parseEntryCode(query)
    if (entryCode) {
      await this.enterFromCode(entryCode)
      return
    }
    const merchantCode = config.defaultMerchantCode
    if (!merchantCode) {
      this.errorMsg = '未配置默认商户 code'
      return
    }
    this.fetchShops(merchantCode)
  },
  methods: {
    async enterFromCode(code) {
      if (this.resolving) return
      this.resolving = true
      try {
        const data = await resolveEntry(code)
        if (data?.type === 'MERCHANT' && data.merchantCode) {
          this.fetchShops(data.merchantCode)
          return
        }
        await enterByCode(code, { replace: true })
      } catch (err) {
        showEntryError(err)
      } finally {
        this.resolving = false
      }
    },
    statusText(status) {
      if (status === 'OPEN') return '营业中'
      if (status === 'CLOSED') return '已歇业'
      if (status === 'DRAFT') return '未开业'
      return status || ''
    },
    statusClass(status) {
      return status === 'OPEN' ? 'shops__status--open' : 'shops__status--off'
    },
    async fetchShops(code) {
      this.loading = true
      this.errorMsg = ''
      try {
        const data = await getMerchantShops(code)
        this.data = data
      } catch (err) {
        if (err && err.code === 20009) {
          this.errorMsg = err.msg || '租户已停用，店铺不可用'
        } else {
          this.errorMsg = errorMessage(err, '加载失败')
        }
      } finally {
        this.loading = false
      }
    },
    onShopTap(shop) {
      if (!shop?.shopCode) return
      if (shop.status !== 'OPEN') {
        uni.showToast({ title: this.statusText(shop.status) || '暂不可预约', icon: 'none' })
        return
      }
      this.goShop(shop)
    },
    goShop(shop) {
      const shopCode = shop?.shopCode
      if (!shopCode) return
      useShopStore().setShopCode(shopCode)
      const name = encodeURIComponent(shop.name || '')
      uni.navigateTo({ url: `/pages/room/list?code=${shopCode}&name=${name}` })
    },
  },
}
</script>

<style lang="scss" scoped>
.shops {
  padding-bottom: 48rpx;

  &__header {
    display: flex;
    gap: 20rpx;
    margin: 24rpx 32rpx;
    padding: 24rpx;
    background: #fff;
    border-radius: 16rpx;
  }

  &__logo {
    width: 96rpx;
    height: 96rpx;
    border-radius: 12rpx;
    flex-shrink: 0;
    background: #eee;
  }

  &__meta {
    display: flex;
    flex-direction: column;
    justify-content: center;
    gap: 8rpx;
  }

  &__name {
    font-size: 34rpx;
    font-weight: 600;
    color: #1a1a1a;
  }

  &__hint {
    font-size: 24rpx;
    color: #888;
  }

  &__item {
    display: flex;
    align-items: center;
    gap: 20rpx;
    margin: 0 32rpx 20rpx;
    padding: 20rpx;
    background: #fff;
    border-radius: 16rpx;
  }

  &__cover {
    width: 120rpx;
    height: 120rpx;
    border-radius: 12rpx;
    flex-shrink: 0;
    background: #eee;
  }

  &__info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 6rpx;
    min-width: 0;
  }

  &__shop-name {
    font-size: 30rpx;
    font-weight: 500;
    color: #1a1a1a;
  }

  &__addr,
  &__hours {
    font-size: 24rpx;
    color: #888;
  }

  &__status {
    font-size: 22rpx;

    &--open {
      color: #1a7f37;
    }

    &--off {
      color: #888;
    }
  }

  &__arrow {
    font-size: 40rpx;
    color: #ccc;
  }

  &__empty {
    padding-top: 160rpx;
  }

  &__empty-inline {
    padding: 48rpx 0;
  }
}
</style>
