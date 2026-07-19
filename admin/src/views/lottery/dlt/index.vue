<template>
  <ContentWrap>
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="80px"
    >
      <el-form-item label="期号" prop="lotteryDrawNum">
        <el-input
          v-model="queryParams.lotteryDrawNum"
          placeholder="请输入期号"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="开奖日期" prop="lotteryDrawTime">
        <el-date-picker
          v-model="queryParams.lotteryDrawTime"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="期号" align="center" prop="lotteryDrawNum" width="100" />
      <el-table-column label="开奖日期" align="center" prop="lotteryDrawTime" width="120" :formatter="dateFormatter2" />
      <el-table-column label="红球" align="center" min-width="220">
        <template #default="scope">
          <template v-if="scope.row.naturalSortNumbers">
            <el-tag
              v-for="num in getRedNumbers(scope.row.naturalSortNumbers)"
              :key="'red-' + num"
              type="danger"
              class="mr-4px"
            >
              {{ formatBall(num) }}
            </el-tag>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="蓝球" align="center" width="120">
        <template #default="scope">
          <template v-if="scope.row.naturalSortNumbers">
            <el-tag
              v-for="num in getBlueNumbers(scope.row.naturalSortNumbers)"
              :key="'blue-' + num"
              type="primary"
              class="mr-4px"
            >
              {{ formatBall(num) }}
            </el-tag>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="销量" align="center" prop="totalSaleAmount" min-width="140">
        <template #default="scope">
          {{ formatAmount(scope.row.totalSaleAmount) }}
        </template>
      </el-table-column>
      <el-table-column label="奖池余额" align="center" prop="poolBalanceAfterdraw" min-width="140">
        <template #default="scope">
          {{ formatAmount(scope.row.poolBalanceAfterdraw) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="100" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="openDetail(scope.row.id)"> 查看详情 </el-button>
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

  <DltDrawDetail ref="detailRef" />
</template>

<script lang="ts" setup>
import * as DltDrawApi from '@/api/lottery/dlt'
import { dateFormatter2 } from '@/utils/formatTime'
import DltDrawDetail from './DltDrawDetail.vue'

defineOptions({ name: 'LotteryDltDraw' })

const loading = ref(true)
const total = ref(0)
const list = ref<DltDrawApi.DltDrawVO[]>([])
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  lotteryDrawNum: '',
  lotteryDrawTime: [] as string[]
})
const queryFormRef = ref()
const detailRef = ref()

const getList = async () => {
  loading.value = true
  try {
    const data = await DltDrawApi.getDltDrawPage(queryParams)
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
  queryFormRef.value.resetFields()
  handleQuery()
}

const openDetail = (id: number) => {
  detailRef.value.open(id)
}

const getRedNumbers = (numbers: DltDrawApi.DltDrawNumberVO) => {
  return [numbers.red1, numbers.red2, numbers.red3, numbers.red4, numbers.red5]
}

const getBlueNumbers = (numbers: DltDrawApi.DltDrawNumberVO) => {
  return [numbers.blue1, numbers.blue2]
}

const formatBall = (num: number) => {
  return num < 10 ? `0${num}` : `${num}`
}

const formatAmount = (amount?: number) => {
  if (amount === undefined || amount === null) {
    return '-'
  }
  return amount.toLocaleString('zh-CN', { maximumFractionDigits: 2 })
}

onMounted(() => {
  getList()
})
</script>
