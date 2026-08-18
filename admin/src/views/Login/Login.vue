<template>
  <div
    :class="[prefixCls, isDarkBg ? 'is-dark-bg' : 'is-light-bg']"
    class="relative h-full min-h-100vh overflow-auto"
    :style="{ backgroundColor: bgColor }"
  >
    <!-- 右上角：背景色切换 -->
    <div class="absolute right-24px top-24px z-10 flex items-center gap-16px">
      <div class="flex items-center gap-8px rounded-full bg-black/10 px-10px py-6px backdrop-blur-sm">
        <button
          v-for="color in bgColors"
          :key="color"
          type="button"
          class="h-18px w-18px cursor-pointer rounded-full border-2 border-solid transition-transform hover:scale-110"
          :class="bgColor === color ? 'border-[#409eff] scale-110' : 'border-white/80'"
          :style="{ backgroundColor: color }"
          :aria-label="`背景 ${color}`"
          @click="setBgColor(color)"
        />
      </div>
    </div>

    <!-- 居中登录表单 -->
    <div class="relative flex min-h-100vh items-center justify-center p-24px">
      <Transition appear enter-active-class="animate__animated animate__fadeInUp">
        <div class="w-full max-w-420px">
          <div class="mb-24px flex items-center justify-center">
<!--            <img alt="" class="mr-10px h-40px w-40px" src="@/assets/imgs/logo.png" />-->
            <span class="text-20px font-bold">{{ underlineToHump(appStore.getTitle) }}</span>
          </div>
          <div class="login-form-card rounded-16px bg-white p-28px shadow-lg">
            <LoginForm class="m-auto h-auto" />
            <MobileForm class="m-auto h-auto" />
            <RegisterForm class="m-auto h-auto" />
          </div>
        </div>
      </Transition>
    </div>
  </div>
</template>
<script lang="ts" setup>
import { underlineToHump } from '@/utils'
import { useCache } from '@/hooks/web/useCache'
import { useDesign } from '@/hooks/web/useDesign'
import { useAppStore } from '@/store/modules/app'
import { LoginForm, MobileForm, RegisterForm } from './components'

defineOptions({ name: 'Login' })

const LOGIN_BG_CACHE_KEY = 'loginBgColor'

/** 可选纯色背景 */
const BG_COLORS = [
  '#e8eef5',
  '#d4e4f7',
  '#dceee6',
  '#f3e8dc',
  '#e2e8f0',
  '#cfd8e3',
  '#94a3b8',
  '#64748b'
] as const

const appStore = useAppStore()
const { wsCache } = useCache()
const { getPrefixCls } = useDesign()
const prefixCls = getPrefixCls('login')

const bgColors = BG_COLORS
const cached = wsCache.get(LOGIN_BG_CACHE_KEY)
const bgColor = ref<string>(
  typeof cached === 'string' && (BG_COLORS as readonly string[]).includes(cached)
    ? cached
    : BG_COLORS[0]
)

const isDarkBg = computed(() => {
  const hex = bgColor.value.replace('#', '')
  if (hex.length !== 6) return false
  const r = parseInt(hex.slice(0, 2), 16)
  const g = parseInt(hex.slice(2, 4), 16)
  const b = parseInt(hex.slice(4, 6), 16)
  // 相对亮度（简化）
  return (r * 299 + g * 587 + b * 114) / 1000 < 150
})

const setBgColor = (color: string) => {
  bgColor.value = color
  wsCache.set(LOGIN_BG_CACHE_KEY, color)
}
</script>

<style lang="scss" scoped>
$prefix-cls: #{$namespace}-login;

.#{$prefix-cls} {
  color: #303133;

  &.is-dark-bg {
    color: #fff;
  }

  :deep(.login-form) {
    width: 100%;
  }
}

.login-form-card {
  color: var(--el-text-color-primary);

  :deep(.el-divider__text) {
    background-color: #fff;
  }
}
</style>
