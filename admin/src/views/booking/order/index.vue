<template>
  <!-- 企业管理：订单列表、代客开闸/关闸 -->
  <ContentWrap>
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="68px"
    >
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
      <el-table-column label="单号" align="center" prop="orderNo" min-width="160" />
      <el-table-column label="房间" align="center" prop="roomName" min-width="120" />
      <el-table-column label="手机" align="center" prop="contactMobile" width="120" />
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
      <el-table-column label="电闸" align="center" prop="powerStatus" width="90">
        <template #default="scope">
          {{ powerLabel(scope.row.powerStatus) }}
        </template>
      </el-table-column>
      <el-table-column label="支付" align="center" prop="payStatus" width="100">
        <template #default="scope">
          {{ payLabel(scope.row.payStatus) }}
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" min-width="170" />
      <el-table-column label="操作" align="center" width="200" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="openDetail(scope.row.id)">详情</el-button>
          <el-button
            v-if="canPowerOn(scope.row)"
            link
            type="success"
            v-hasPermi="['booking:merchant-order:power']"
            @click="handlePower(scope.row.id, true)"
          >
            开闸
          </el-button>
          <el-button
            v-if="canPowerOff(scope.row)"
            link
            type="warning"
            v-hasPermi="['booking:merchant-order:power']"
            @click="handlePower(scope.row.id, false)"
          >
            关闸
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

  <el-drawer v-model="detailVisible" title="订单详情" size="420px">
    <el-descriptions v-if="detail" :column="1" border>
      <el-descriptions-item label="单号">{{ detail.orderNo }}</el-descriptions-item>
      <el-descriptions-item label="房间">{{ detail.roomName }}</el-descriptions-item>
      <el-descriptions-item label="用户">{{ detail.userId }}</el-descriptions-item>
      <el-descriptions-item label="时段">
        {{ formatRange(detail.startAt, detail.endAt) }}
      </el-descriptions-item>
      <el-descriptions-item label="应付">{{ fenToYuan(detail.amountFen) }} 元</el-descriptions-item>
      <el-descriptions-item label="实付">
        {{ fenToYuan(detail.payAmountFen) }} 元
      </el-descriptions-item>
      <el-descriptions-item label="状态">{{ statusLabel(detail.status) }}</el-descriptions-item>
      <el-descriptions-item label="电闸">{{ powerLabel(detail.powerStatus) }}</el-descriptions-item>
      <el-descriptions-item label="支付状态">{{ payLabel(detail.payStatus) }}</el-descriptions-item>
      <el-descriptions-item label="联系手机">{{ detail.contactMobile || '-' }}</el-descriptions-item>
      <el-descriptions-item label="支付截止">{{ detail.payExpireAt || '-' }}</el-descriptions-item>
      <el-descriptions-item label="支付时间">{{ detail.paidAt || '-' }}</el-descriptions-item>
      <el-descriptions-item label="备注">{{ detail.remark || '-' }}</el-descriptions-item>
    </el-descriptions>
    <div v-if="detail" class="mt-16px flex justify-end">
      <el-button
        v-if="canPowerOn(detail)"
        type="success"
        v-hasPermi="['booking:merchant-order:power']"
        @click="handlePower(detail.id, true)"
      >
        开闸
      </el-button>
      <el-button
        v-if="canPowerOff(detail)"
        type="warning"
        v-hasPermi="['booking:merchant-order:power']"
        @click="handlePower(detail.id, false)"
      >
        关闸
      </el-button>
    </div>
  </el-drawer>
</template>

<script lang="ts" setup>
/**
 * 企业管理：订单列表、详情、代客开闸/关闸
 */
import { ElMessageBox } from 'element-plus'
import * as OrderApi from '@/api/booking/order'

defineOptions({ name: 'BookingMerchantOrder' })

const message = useMessage()
const loading = ref(false)
const total = ref(0)
const list = ref<OrderApi.MerchantOrderVO[]>([])
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  orderNo: undefined as string | undefined,
  status: undefined as string | undefined
})
const detailVisible = ref(false)
const detail = ref<OrderApi.MerchantOrderVO>()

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

const canPowerOn = (row?: OrderApi.MerchantOrderVO) => {
  if (!row) return false
  return (row.status === 'PAID' || row.status === 'IN_USE') && row.powerStatus !== 'ON'
}

const canPowerOff = (row?: OrderApi.MerchantOrderVO) => {
  if (!row) return false
  return row.powerStatus === 'ON' || row.status === 'IN_USE'
}

const fenToYuan = (fen?: number) => ((fen || 0) / 100).toFixed(2)

const formatRange = (start?: string, end?: string) => {
  if (!start && !end) return '-'
  return `${start || ''} ~ ${end || ''}`
}

const getList = async () => {
  loading.value = true
  try {
    const data = await OrderApi.getMerchantOrderPage(queryParams)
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
  detail.value = await OrderApi.getMerchantOrder(id)
  detailVisible.value = true
}

const handlePower = async (id?: number, on?: boolean) => {
  if (!id) return
  try {
    const { value } = await ElMessageBox.prompt(
      on ? '确认代客开闸？请填写原因' : '确认强制关闸？请填写原因',
      on ? '代客开闸' : '强制关闸',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        inputPlaceholder: '原因（必填）',
        inputValidator: (v) => (!!v && v.trim().length > 0) || '请填写原因'
      }
    )
    const reason = (value || '').trim()
    if (on) {
      await OrderApi.powerOnMerchantOrder({ orderId: id, reason })
    } else {
      await OrderApi.powerOffMerchantOrder({ orderId: id, reason })
    }
    message.success('已提交')
    await getList()
    if (detailVisible.value && detail.value?.id === id) {
      detail.value = await OrderApi.getMerchantOrder(id)
    }
  } catch {}
}

onMounted(() => {
  getList()
})
</script>
