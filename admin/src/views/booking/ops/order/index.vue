<template>
  <!-- 运营：跨租户订单只读巡检（手机脱敏） -->
  <ContentWrap>
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="68px"
    >
      <el-form-item label="租户编号" prop="tenantId">
        <el-input-number
          v-model="queryParams.tenantId"
          :controls="false"
          placeholder="租户 ID"
          class="!w-140px"
        />
      </el-form-item>
      <el-form-item label="单号" prop="orderNo">
        <el-input
          v-model="queryParams.orderNo"
          placeholder="业务单号"
          clearable
          class="!w-200px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部" clearable class="!w-160px">
          <el-option label="待支付" value="CREATED" />
          <el-option label="已支付" value="PAID" />
          <el-option label="使用中" value="IN_USE" />
          <el-option label="已完成" value="COMPLETED" />
          <el-option label="已取消" value="CANCELLED" />
          <el-option label="已关闭" value="CLOSED" />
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
      <el-table-column label="企业" align="center" prop="tenantName" min-width="120" />
      <el-table-column label="code" align="center" prop="tenantCode" width="110">
        <template #default="scope">
          {{ scope.row.tenantCode || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="单号" align="center" prop="orderNo" min-width="160" />
      <el-table-column label="房间" align="center" prop="roomName" min-width="120" />
      <el-table-column label="手机" align="center" prop="mobileMasked" width="120" />
      <el-table-column label="时段" align="center" min-width="220">
        <template #default="scope">
          {{ formatRange(scope.row.startAt, scope.row.endAt) }}
        </template>
      </el-table-column>
      <el-table-column label="实付(元)" align="center" width="100">
        <template #default="scope">
          {{ fenToYuan(scope.row.payAmountFen) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag :type="statusTag(scope.row.status)">{{ statusLabel(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" min-width="170" />
      <el-table-column label="操作" align="center" width="90" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="openDetail(scope.row.id)">详情</el-button>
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

  <el-drawer v-model="detailVisible" title="订单巡检（只读）" size="420px">
    <el-descriptions v-if="detail" :column="1" border>
      <el-descriptions-item label="企业">{{ detail.tenantName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="code">{{ detail.tenantCode || '-' }}</el-descriptions-item>
      <el-descriptions-item label="单号">{{ detail.orderNo }}</el-descriptions-item>
      <el-descriptions-item label="房间">{{ detail.roomName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="时段">
        {{ formatRange(detail.startAt, detail.endAt) }}
      </el-descriptions-item>
      <el-descriptions-item label="实付">{{ fenToYuan(detail.payAmountFen) }} 元</el-descriptions-item>
      <el-descriptions-item label="状态">{{ statusLabel(detail.status) }}</el-descriptions-item>
      <el-descriptions-item label="电闸">{{ powerLabel(detail.powerStatus) }}</el-descriptions-item>
      <el-descriptions-item label="支付">{{ payLabel(detail.payStatus) }}</el-descriptions-item>
      <el-descriptions-item label="手机">{{ detail.mobileMasked || '-' }}</el-descriptions-item>
      <el-descriptions-item label="创建时间">{{ detail.createTime || '-' }}</el-descriptions-item>
    </el-descriptions>
  </el-drawer>
</template>

<script lang="ts" setup>
/**
 * 运营：跨租户订单只读巡检
 */
import { getOpsOrderPage, getOpsOrder, type OpsOrderVO } from '@/api/booking/ops'

defineOptions({ name: 'BookingOpsOrder' })

const loading = ref(false)
const total = ref(0)
const list = ref<OpsOrderVO[]>([])
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  tenantId: undefined as number | undefined,
  orderNo: undefined as string | undefined,
  status: undefined as string | undefined
})
const detailVisible = ref(false)
const detail = ref<OpsOrderVO>()

const statusLabel = (status?: string) => {
  const map: Record<string, string> = {
    CREATED: '待支付',
    PAID: '已支付',
    IN_USE: '使用中',
    COMPLETED: '已完成',
    CANCELLED: '已取消',
    CLOSED: '已关闭'
  }
  return map[status || ''] || status || '-'
}

const statusTag = (status?: string) => {
  if (status === 'PAID' || status === 'COMPLETED') return 'success'
  if (status === 'IN_USE') return 'warning'
  if (status === 'CANCELLED' || status === 'CLOSED') return 'info'
  return 'primary'
}

const payLabel = (status?: string) => {
  const map: Record<string, string> = {
    UNPAID: '未支付',
    PAID: '已支付',
    REFUNDING: '退款中',
    REFUNDED: '已退款'
  }
  return map[status || ''] || status || '-'
}

const powerLabel = (status?: string) => {
  const map: Record<string, string> = { UNKNOWN: '未知', ON: '已通电', OFF: '已断电' }
  return map[status || ''] || status || '-'
}

const fenToYuan = (fen?: number) => ((fen || 0) / 100).toFixed(2)

const formatRange = (start?: string, end?: string) => {
  if (!start && !end) return '-'
  return `${start || ''} ~ ${end || ''}`
}

/** 加载列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await getOpsOrderPage(queryParams)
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

const openDetail = async (id?: number) => {
  if (!id) return
  detail.value = await getOpsOrder(id)
  detailVisible.value = true
}

onMounted(getList)
</script>
