<script lang="ts" setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import * as TenantApi from '@/api/system/tenant'
import {
  getSwitchUsers,
  switchUser,
  type SwitchUserItemVO
} from '@/api/login'
import {
  clearVisitTenantId,
  getCurrentUserId,
  getTenantId,
  hasOriginalSession,
  restoreOriginalSession,
  setTenantId,
  setToken,
  stashOriginalSession
} from '@/utils/auth'
import { CACHE_KEY, useCache } from '@/hooks/web/useCache'
import { useMessage } from '@/hooks/web/useMessage'
import { useUserStore } from '@/store/modules/user'
import { checkRole } from '@/utils/permission'

defineOptions({ name: 'AccountSwitch' })

const message = useMessage()
const userStore = useUserStore()
const { wsCache } = useCache()

const visible = ref(false)
const tenants = ref<Pick<TenantApi.TenantVO, 'id' | 'name' | 'tenantType' | 'packageId'>[]>([])
const tenantFilter = ref('')
const hoverTenantId = ref<number | null>(null)
const usersLoading = ref(false)
const usersMap = ref<Record<number, SwitchUserItemVO[]>>({})
const switching = ref(false)
const tenantsEl = ref<HTMLElement>()
const usersEl = ref<HTMLElement>()

const currentTenantId = computed(() => Number(getTenantId()))
const currentUserId = computed(() => getCurrentUserId())

const showEntry = computed(
  () => checkRole(['super_admin']) || hasOriginalSession()
)
const showRestore = computed(() => hasOriginalSession())

const filteredTenants = computed(() => {
  const keyword = tenantFilter.value.trim().toLowerCase()
  if (!keyword) {
    return tenants.value
  }
  return tenants.value.filter((t) => t.name.toLowerCase().includes(keyword))
})

const hoverUsers = computed(() => {
  if (hoverTenantId.value == null) {
    return []
  }
  return usersMap.value[hoverTenantId.value] || []
})

const isSystemTenant = (tenant: { tenantType?: number; packageId?: number }) =>
  tenant.tenantType === 1 || tenant.packageId === 0

const isCurrentTenant = (tenantId: number) => tenantId === currentTenantId.value

const isCurrentUser = (user: SwitchUserItemVO) =>
  hoverTenantId.value === currentTenantId.value && user.id === currentUserId.value

const loadTenants = async () => {
  tenants.value = (await TenantApi.getTenantList()) || []
}

const loadUsers = async (tenantId: number) => {
  if (usersMap.value[tenantId]) {
    return
  }
  usersLoading.value = true
  try {
    const list = (await getSwitchUsers(tenantId)) || []
    usersMap.value = { ...usersMap.value, [tenantId]: list }
  } finally {
    usersLoading.value = false
  }
}

const onTenantHover = (tenantId: number) => {
  hoverTenantId.value = tenantId
  loadUsers(tenantId)
}

const clearUserCache = () => {
  wsCache.delete(CACHE_KEY.USER)
  wsCache.delete(CACHE_KEY.ROLE_ROUTERS)
  userStore.resetState()
}

const applySessionAndReload = (accessToken: string, refreshToken: string, tenantId: number) => {
  setToken({ accessToken, refreshToken } as any)
  setTenantId(tenantId)
  clearVisitTenantId()
  clearUserCache()
  visible.value = false
  window.location.href = '/'
}

const handleSwitchUser = async (tenantId: number, user: SwitchUserItemVO) => {
  if (switching.value) {
    return
  }
  const currentTenantId = Number(getTenantId())
  if (user.id === getCurrentUserId() && tenantId === currentTenantId) {
    message.warning('已是当前登录账号')
    return
  }
  switching.value = true
  try {
    stashOriginalSession()
    const res = await switchUser({ userId: user.id, tenantId })
    message.success(`已切换至：${user.nickname || user.username}`)
    applySessionAndReload(res.accessToken, res.refreshToken, tenantId)
  } catch (e) {
    switching.value = false
  }
}

const handleRestore = () => {
  if (!restoreOriginalSession()) {
    message.warning('无可切回的原账号')
    return
  }
  clearUserCache()
  message.success('已切回原账号')
  window.location.href = '/'
}

const revealCurrent = async () => {
  const tenantId = currentTenantId.value
  if (!Number.isFinite(tenantId) || tenantId <= 0) {
    return
  }
  hoverTenantId.value = tenantId
  await nextTick()
  await loadUsers(tenantId)
  await nextTick()
  tenantsEl.value
    ?.querySelector<HTMLElement>('.is-current')
    ?.scrollIntoView({ block: 'nearest' })
  usersEl.value
    ?.querySelector<HTMLElement>('.is-current')
    ?.scrollIntoView({ block: 'nearest' })
}

watch(visible, (open) => {
  if (open) {
    revealCurrent()
  }
})

onMounted(() => {
  if (showEntry.value) {
    loadTenants()
  }
})
</script>

<template>
  <el-popover
    v-if="showEntry"
    v-model:visible="visible"
    placement="bottom-end"
    :width="420"
    trigger="click"
    popper-class="account-switch-popper"
  >
    <template #reference>
      <div
        class="custom-hover flex items-center px-6px cursor-pointer"
        title="切换账号"
      >
        <Icon icon="ep:switch" :size="18" color="var(--top-header-text-color)" />
        <span class="pl-4px text-13px text-[var(--top-header-text-color)] <lg:hidden">
          切换账号
        </span>
      </div>
    </template>

    <div class="account-switch">
      <div class="flex items-center justify-between mb-8px">
        <span class="text-14px font-medium">一键切换账号</span>
        <el-button
          v-if="showRestore"
          type="primary"
          link
          size="small"
          @click="handleRestore"
        >
          切回原账号
        </el-button>
      </div>

      <el-input
        v-model="tenantFilter"
        clearable
        size="small"
        placeholder="搜索租户"
        class="mb-8px"
      />

      <div class="account-switch__body">
        <div ref="tenantsEl" class="account-switch__tenants">
          <div
            v-for="tenant in filteredTenants"
            :key="tenant.id"
            class="account-switch__tenant"
            :class="{
              'is-active': hoverTenantId === tenant.id,
              'is-current': isCurrentTenant(tenant.id)
            }"
            @mouseenter="onTenantHover(tenant.id)"
          >
            <span class="account-switch__tenant-main">
              <span class="truncate">{{ tenant.name }}</span>
              <span v-if="isSystemTenant(tenant)" class="account-switch__internal">内部</span>
            </span>
            <Icon icon="ep:arrow-right" :size="12" />
          </div>
          <el-empty
            v-if="!filteredTenants.length"
            description="暂无租户"
            :image-size="48"
          />
        </div>

        <div ref="usersEl" class="account-switch__users">
          <div v-if="hoverTenantId == null" class="account-switch__hint">
            将鼠标移到左侧租户上查看用户
          </div>
          <div v-else-if="usersLoading && !hoverUsers.length" class="account-switch__hint">
            加载中…
          </div>
          <el-empty
            v-else-if="!hoverUsers.length"
            description="暂无启用用户"
            :image-size="48"
          />
          <div
            v-for="user in hoverUsers"
            :key="user.id"
            class="account-switch__user"
            :class="{ 'is-current': isCurrentUser(user) }"
            @click="handleSwitchUser(hoverTenantId!, user)"
          >
            <div class="account-switch__user-main">
              <span class="account-switch__nickname truncate">
                {{ user.nickname || user.username }}
              </span>
              <span
                v-if="user.roleNames?.length"
                class="account-switch__roles"
                :title="user.roleNames.join('、')"
              >
                {{ user.roleNames.join('、') }}
              </span>
            </div>
            <div class="account-switch__username truncate">{{ user.username }}</div>
          </div>
        </div>
      </div>
    </div>
  </el-popover>
</template>

<style lang="scss">
.account-switch-popper {
  padding: 12px !important;
}
</style>

<style scoped lang="scss">
.account-switch {
  &__body {
    display: flex;
    gap: 8px;
    height: 280px;
  }

  &__tenants,
  &__users {
    flex: 1;
    overflow-y: auto;
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 4px;
  }

  &__tenant {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 4px;
    padding: 8px 10px;
    cursor: pointer;
    font-size: 13px;
    line-height: 1.4;

    &:hover,
    &.is-active {
      background: var(--el-fill-color-light);
      color: var(--el-color-primary);
    }

    &.is-current {
      background: var(--el-color-primary-light-9);

      &::before {
        content: '';
        position: absolute;
        top: 0;
        bottom: 0;
        left: 0;
        width: 3px;
        background: var(--el-color-primary);
      }

      &:hover,
      &.is-active {
        background: var(--el-color-primary-light-9);
      }
    }
  }

  &__tenant-main {
    display: flex;
    align-items: baseline;
    gap: 4px;
    min-width: 0;
    flex: 1;
  }

  &__internal {
    flex-shrink: 0;
    font-size: 10px;
    line-height: 1.2;
    color: var(--el-text-color-placeholder);
  }

  &__hint {
    padding: 24px 12px;
    color: var(--el-text-color-secondary);
    font-size: 12px;
    text-align: center;
  }

  &__user {
    position: relative;
    padding: 8px 10px;
    cursor: pointer;
    border-bottom: 1px solid var(--el-border-color-extra-light);

    &:hover {
      background: var(--el-fill-color-light);
    }

    &.is-current {
      background: var(--el-color-primary-light-9);

      &::before {
        content: '';
        position: absolute;
        top: 0;
        bottom: 0;
        left: 0;
        width: 3px;
        background: var(--el-color-primary);
      }

      &:hover {
        background: var(--el-color-primary-light-9);
      }
    }

    &:last-child {
      border-bottom: none;
    }
  }

  &__user-main {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 8px;
  }

  &__nickname {
    flex: 1;
    min-width: 0;
    font-size: 13px;
    color: var(--el-text-color-primary);
  }

  &__roles {
    flex-shrink: 0;
    max-width: 48%;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    font-size: 10px;
    line-height: 1.2;
    color: var(--el-text-color-secondary);
    margin-top: 1px;
  }

  &__username {
    margin-top: 2px;
    font-size: 11px;
    color: var(--el-text-color-placeholder);
  }
}
</style>
