<template>
  <!-- 运营：租户 booking 状态巡检、强制歇业。租户 CRUD 走系统管理-租户管理 -->
  <ContentWrap>
    <el-alert
      class="mb-12px"
      type="info"
      :closable="false"
      title="创建租户与管理员账号请使用「系统管理 → 租户管理」。本页仅查看 booking 开业状态并可强制歇业。"
    />
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="88px"
    >
      <el-form-item label="企业名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="企业名称"
          clearable
          class="!w-180px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="企业 code" prop="tenantCode">
        <el-input
          v-model="queryParams.tenantCode"
          placeholder="tenant_code"
          clearable
          class="!w-160px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="开业状态" prop="bookingStatus">
        <el-select v-model="queryParams.bookingStatus" placeholder="全部" clearable class="!w-140px">
          <el-option label="未开业" value="DRAFT" />
          <el-option label="已开业" value="OPEN" />
          <el-option label="已歇业" value="CLOSED" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" />重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="租户编号" align="center" prop="id" width="90" />
      <el-table-column label="企业名称" align="center" prop="name" min-width="140" />
      <el-table-column label="tenant_code" align="center" prop="tenantCode" min-width="120">
        <template #default="scope">
          {{ scope.row.tenantCode || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="小程序路径" align="center" min-width="220">
        <template #default="scope">
          <span v-if="scope.row.miniProgramPath || scope.row.tenantCode">
            {{ scope.row.miniProgramPath || `pages/tenant/home?code=${scope.row.tenantCode}` }}
          </span>
          <span v-else>-</span>
          <el-button
            v-if="scope.row.tenantCode"
            class="ml-4px"
            link
            type="primary"
            @click="copyPath(scope.row)"
          >
            复制
          </el-button>
        </template>
      </el-table-column>
      <el-table-column label="开业状态" align="center" prop="bookingStatus" width="110">
        <template #default="scope">
          <el-tag :type="statusTag(scope.row.bookingStatus)">
            {{ statusLabel(scope.row.bookingStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="开业时间" align="center" prop="openedAt" min-width="170">
        <template #default="scope">
          {{ scope.row.openedAt || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="联系人" align="center" prop="contactName" width="100">
        <template #default="scope">
          {{ scope.row.contactName || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="联系手机" align="center" prop="contactMobile" width="120">
        <template #default="scope">
          {{ scope.row.contactMobile || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="120" fixed="right">
        <template #default="scope">
          <el-button
            v-if="scope.row.bookingStatus === 'OPEN'"
            link
            type="warning"
            v-hasPermi="['booking:ops-tenant:force-close']"
            @click="handleForceClose(scope.row)"
          >
            强制歇业
          </el-button>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
    </el-table>
    <Pagination
      :total="total"
      v-model:page="queryParams.pageNo"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </ContentWrap>
</template>

<script lang="ts" setup>
/**
 * 运营：租户 booking 状态列表、强制歇业
 */
import { ElMessageBox } from 'element-plus'
import { useClipboard } from '@vueuse/core'
import {
  getOpsTenantBookingPage,
  forceCloseOpsTenant,
  type OpsTenantVO
} from '@/api/booking/ops'

defineOptions({ name: 'BookingOpsTenant' })

const message = useMessage()
const { copy } = useClipboard({ legacy: true })
const loading = ref(false)
const total = ref(0)
const list = ref<OpsTenantVO[]>([])
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: undefined as string | undefined,
  tenantCode: undefined as string | undefined,
  bookingStatus: undefined as string | undefined
})

const statusLabel = (status?: string) => {
  const map: Record<string, string> = {
    DRAFT: '未开业',
    OPEN: '已开业',
    CLOSED: '已歇业'
  }
  return map[status || 'DRAFT'] || status || '未开业'
}

const statusTag = (status?: string) => {
  if (status === 'OPEN') return 'success'
  if (status === 'CLOSED') return 'warning'
  return 'info'
}

/** 加载列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await getOpsTenantBookingPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

/** 复制小程序主页路径 */
const copyPath = async (row: OpsTenantVO) => {
  const path = row.miniProgramPath || (row.tenantCode ? `pages/tenant/home?code=${row.tenantCode}` : '')
  if (!path) return
  await copy(path)
  message.success('已复制小程序路径')
}

/** 强制歇业 */
const handleForceClose = async (row: OpsTenantVO) => {
  if (!row.id) return
  try {
    await ElMessageBox.confirm(
      `确认强制歇业「${row.name || row.id}」？小程序主页将展示歇业态。`,
      '强制歇业',
      { type: 'warning' }
    )
  } catch {
    return
  }
  await forceCloseOpsTenant({ tenantId: row.id })
  message.success('已强制歇业')
  await getList()
}

onMounted(getList)
</script>
