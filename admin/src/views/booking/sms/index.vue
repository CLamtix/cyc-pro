<template>
  <!-- 企业管理：本企业短信发送记录（只读） -->
  <ContentWrap>
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="68px"
    >
      <el-form-item label="手机" prop="mobile">
        <el-input
          v-model="queryParams.mobile"
          placeholder="手机号"
          clearable
          class="!w-160px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="模板" prop="templateCode">
        <el-input
          v-model="queryParams.templateCode"
          placeholder="如 booking-order-paid"
          clearable
          class="!w-200px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="发送" prop="sendStatus">
        <el-select v-model="queryParams.sendStatus" placeholder="全部" clearable class="!w-140px">
          <el-option label="初始化" :value="0" />
          <el-option label="成功" :value="10" />
          <el-option label="失败" :value="20" />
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
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="手机" align="center" prop="mobileMasked" width="130" />
      <el-table-column label="用户" align="center" prop="userId" min-width="140" />
      <el-table-column label="模板" align="center" prop="templateCode" min-width="160" />
      <el-table-column label="内容" align="center" prop="templateContent" min-width="220" show-overflow-tooltip />
      <el-table-column label="发送" align="center" width="90">
        <template #default="scope">
          <el-tag :type="sendTag(scope.row.sendStatus)">{{ sendLabel(scope.row.sendStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发送时间" align="center" prop="sendTime" min-width="170" />
      <el-table-column label="失败原因" align="center" prop="apiSendMsg" min-width="160" show-overflow-tooltip />
      <el-table-column label="创建时间" align="center" prop="createTime" min-width="170" />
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
 * 企业管理：本企业 booking 短信记录只读
 */
import { getMerchantSmsLogPage, type MerchantSmsLogVO } from '@/api/booking/sms'

defineOptions({ name: 'BookingMerchantSms' })

const loading = ref(false)
const total = ref(0)
const list = ref<MerchantSmsLogVO[]>([])
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  mobile: undefined as string | undefined,
  templateCode: undefined as string | undefined,
  sendStatus: undefined as number | undefined
})

const sendLabel = (status?: number) => {
  const map: Record<number, string> = { 0: '初始化', 10: '成功', 20: '失败', 30: '忽略' }
  return status == null ? '-' : map[status] || String(status)
}

const sendTag = (status?: number) => {
  if (status === 10) return 'success'
  if (status === 20) return 'danger'
  return 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const data = await getMerchantSmsLogPage(queryParams)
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

onMounted(() => {
  getList()
})
</script>
