export function getStorage(key, defaultValue = null) {
  try {
    const value = uni.getStorageSync(key)
    return value === '' || value === undefined || value === null ? defaultValue : value
  } catch (e) {
    return defaultValue
  }
}

export function setStorage(key, value) {
  uni.setStorageSync(key, value)
}

export function removeStorage(key) {
  uni.removeStorageSync(key)
}
