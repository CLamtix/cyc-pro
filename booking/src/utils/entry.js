/**
 * 入口码解析与页面跳转（店铺 / 商户选店）
 */
import { resolveEntry } from '@/api/shop'
import { useShopStore } from '@/store/shop'
import { errorMessage } from '@/utils/format'

/**
 * 根据入口码跳转店铺主页或商户选店
 *
 * @param {string} code
 * @param {{ replace?: boolean }} [options]
 * @returns {Promise<boolean>} 是否跳转成功
 */
export async function enterByCode(code, { replace = true } = {}) {
  const trimmed = String(code || '').trim()
  if (!trimmed) return false

  const data = await resolveEntry(trimmed)
  const nav = replace ? uni.reLaunch : uni.navigateTo

  if (data?.type === 'MERCHANT' && data.merchantCode) {
    nav({ url: `/pages/merchant/shops?code=${data.merchantCode}` })
    return true
  }

  const shopCode = data?.shopCode || trimmed
  useShopStore().setShopCode(shopCode)
  nav({ url: `/pages/shop/home?code=${shopCode}` })
  return true
}

/**
 * @param {any} err
 * @param {string} [fallback]
 */
export function showEntryError(err, fallback = '入口无效') {
  uni.showToast({ title: errorMessage(err, fallback), icon: 'none' })
}
