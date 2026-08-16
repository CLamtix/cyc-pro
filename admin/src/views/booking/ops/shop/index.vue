<template>
  <!-- 运营：跨租户店铺强制开业/歇业/注销；可注销商户 -->
  <ContentWrap>
    <el-alert
      class="mb-12px"
      type="info"
      :closable="false"
      title="开业语义在店铺。本页可强制开业/歇业/注销店铺，或注销商户（级联下属店）。创建租户请走「系统管理 → 租户管理」。"
    />
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="88px"
    >
      <el-form-item label="租户编号" prop="tenantId">
        <el-input-number
          v-model="queryParams.tenantId"
          :controls="false"
          placeholder="tenantId"
          class="!w-140px"
        />
      </el-form-item>
      <el-form-item label="商户编号" prop="merchantId">
        <el-input-number
          v-model="queryParams.merchantId"
          :controls="false"
          placeholder="merchantId"
          class="!w-140px"
        />
      </el-form-item>
      <el-form-item label="shop_code" prop="shopCode">
        <el-input
          v-model="queryParams.shopCode"
          placeholder="店铺码"
          clearable
          class="!w-140px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="店铺名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="名称"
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
          <el-option label="已注销" value="CANCELLED" />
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
      <el-table-column label="店铺ID" align="center" prop="id" width="80" />
      <el-table-column label="租户" align="center" prop="tenantId" width="80" />
      <el-table-column label="商户" align="center" min-width="140">
        <template #default="scope">
          #{{ scope.row.merchantId }}
          {{ scope.row.merchantShortName || '' }}
          <div v-if="scope.row.merchantCode" class="text-12px text-gray-400">
            {{ scope.row.merchantCode }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="店铺" align="center" prop="name" min-width="120" />
      <el-table-column label="shop_code" align="center" prop="shopCode" min-width="110" />
      <el-table-column label="开业状态" align="center" prop="bookingStatus" width="100">
        <template #default="scope">
          <el-tag :type="statusTag(scope.row.bookingStatus)">
            {{ statusLabel(scope.row.bookingStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="微信商户号" align="center" prop="wxMchId" min-width="110">
        <template #default="scope">
          {{ scope.row.wxMchId || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="320" fixed="right">
        <template #default="scope">
          <el-button
            v-if="scope.row.bookingStatus !== 'OPEN' && scope.row.bookingStatus !== 'CANCELLED'"
            link
            type="success"
            v-hasPermi="['booking:ops-shop:force-open']"
            @click="handleForceOpen(scope.row)"
          >
            强制开业
          </el-button>
          <el-button
            v-if="scope.row.bookingStatus === 'OPEN'"
            link
            type="warning"
            v-hasPermi="['booking:ops-shop:force-close']"
            @click="handleForceClose(scope.row)"
          >
            强制歇业
          </el-button>
          <el-button
            v-if="scope.row.bookingStatus !== 'CANCELLED'"
            link
            type="danger"
            v-hasPermi="['booking:ops-shop:cancel']"
            @click="handleCancelShop(scope.row)"
          >
            注销店
          </el-button>
          <el-button
            link
            type="danger"
            v-hasPermi="['booking:ops-merchant:cancel']"
            @click="handleCancelMerchant(scope.row)"
          >
            注销商户
          </el-button>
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
 * 运营：店铺强制开业/歇业/注销、商户注销
 */
import { ElMessageBox } from 'element-plus'
import {
  getOpsShopPage,
  forceOpenOpsShop,
  forceCloseOpsShop,
  cancelOpsShop,
  cancelOpsMerchant,
  type OpsShopVO
} from '@/api/booking/ops'

defineOptions({ name: 'BookingOpsShop' })

const message = useMessage()
const loading = ref(false)
const total = ref(0)
const list = ref<OpsShopVO[]>([])
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  tenantId: undefined as number | undefined,
  merchantId: undefined as number | undefined,
  shopCode: undefined as string | undefined,
  name: undefined as string | undefined,
  bookingStatus: undefined as string | undefined
})

const statusLabel = (s?: string) => {
  const map: Record<string, string> = {
    DRAFT: '未开业',
    OPEN: '已开业',
    CLOSED: '已歇业',
    CANCELLED: '已注销'
  }
  return map[s || ''] || s || '-'
}

const statusTag = (s?: string) => {
  if (s === 'OPEN') return 'success'
  if (s === 'CLOSED') return 'warning'
  if (s === 'CANCELLED') return 'danger'
  return 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const data = await getOpsShopPage(queryParams)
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
  queryParams.tenantId = undefined
  queryParams.merchantId = undefined
  handleQuery()
}

const handleForceOpen = async (row: OpsShopVO) => {
  if (!row.id) return
  try {
    await ElMessageBox.confirm(`确认强制开业「${row.name || row.id}」？`, '强制开业')
  } catch {
    return
  }
  await forceOpenOpsShop({ id: row.id })
  message.success('已强制开业')
  await getList()
}

const handleForceClose = async (row: OpsShopVO) => {
  if (!row.id) return
  try {
    await ElMessageBox.confirm(`确认强制歇业「${row.name || row.id}」？`, '强制歇业', {
      type: 'warning'
    })
  } catch {
    return
  }
  await forceCloseOpsShop({ id: row.id })
  message.success('已强制歇业')
  await getList()
}

const handleCancelShop = async (row: OpsShopVO) => {
  if (!row.id) return
  try {
    await ElMessageBox.confirm(`确认注销店铺「${row.name || row.id}」？不可恢复。`, '注销店铺', {
      type: 'warning'
    })
  } catch {
    return
  }
  await cancelOpsShop({ id: row.id })
  message.success('店铺已注销')
  await getList()
}

const handleCancelMerchant = async (row: OpsShopVO) => {
  if (!row.merchantId) return
  try {
    await ElMessageBox.confirm(
      `确认注销商户 #${row.merchantId}？将级联注销其下属全部店铺。`,
      '注销商户',
      { type: 'warning' }
    )
  } catch {
    return
  }
  await cancelOpsMerchant({ merchantId: row.merchantId })
  message.success('商户已注销')
  await getList()
}

onMounted(getList)
</script>
