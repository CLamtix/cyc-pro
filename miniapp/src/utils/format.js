/**
 * 金额分转元（展示用）
 *
 * @param {number} [fen]
 * @param {number} [digits=2]
 * @returns {string}
 */
export function fenToYuan(fen, digits = 2) {
  return ((Number(fen) || 0) / 100).toFixed(digits)
}

/**
 * 从 ISO-8601 取 HH:mm
 *
 * @param {string} [iso]
 * @returns {string}
 */
export function formatHm(iso) {
  if (!iso) return ''
  const m = String(iso).match(/T(\d{2}:\d{2})/)
  return m ? m[1] : iso
}

/**
 * 展示用日期时间
 *
 * @param {string} [iso]
 * @returns {string}
 */
export function formatDateTime(iso) {
  if (!iso) return ''
  return String(iso).replace('T', ' ').replace(/\+08:00$/, '').replace(/\.\d+$/, '').slice(0, 16)
}

/**
 * 接口错误文案（芋道字段为 msg）
 *
 * @param {any} err
 * @param {string} [fallback]
 * @returns {string}
 */
export function errorMessage(err, fallback = '请求失败') {
  if (!err) return fallback
  return err.msg || err.message || fallback
}

/**
 * 从页面 query / 扫码 scene 解析入口 code（shop / merchant）
 *
 * @param {Record<string, string>} [query]
 * @returns {string}
 */
export function parseEntryCode(query) {
  if (!query) return ''
  if (query.code) return String(query.code)
  if (query.scene) {
    let scene = String(query.scene)
    try {
      scene = decodeURIComponent(scene)
    } catch (e) {
      // 保持原值
    }
    const m = scene.match(/(?:^|&)?code=([^&]+)/)
    return m ? m[1] : scene
  }
  return ''
}

/**
 * @deprecated 请用 parseEntryCode
 * @param {Record<string, string>} [query]
 * @returns {string}
 */
export function parseTenantCode(query) {
  return parseEntryCode(query)
}
