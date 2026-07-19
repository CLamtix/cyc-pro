<template>
  <el-drawer v-model="visible" title="大乐透开奖详情" size="720px">
    <el-descriptions :column="2" border v-loading="loading">
      <el-descriptions-item label="期号">{{ detail.lotteryDrawNum }}</el-descriptions-item>
      <el-descriptions-item label="开奖日期">{{ formatDrawDate(detail.lotteryDrawTime) }}</el-descriptions-item>
      <el-descriptions-item label="游戏名称">{{ detail.lotteryGameName }}</el-descriptions-item>
      <el-descriptions-item label="开奖状态">{{ detail.lotteryDrawStatus }}</el-descriptions-item>
      <el-descriptions-item label="销量">{{ formatAmount(detail.totalSaleAmount) }}</el-descriptions-item>
      <el-descriptions-item label="奖池余额">
        {{ formatAmount(detail.poolBalanceAfterdraw) }}
      </el-descriptions-item>
    </el-descriptions>

    <div class="mt-20px">
      <div class="mb-10px font-bold">自然排序号码</div>
      <div v-if="detail.naturalSortNumbers">
        <el-tag
          v-for="num in getRedNumbers(detail.naturalSortNumbers)"
          :key="'natural-red-' + num"
          type="danger"
          class="mr-4px"
        >
          {{ formatBall(num) }}
        </el-tag>
        <el-tag
          v-for="num in getBlueNumbers(detail.naturalSortNumbers)"
          :key="'natural-blue-' + num"
          type="primary"
          class="mr-4px"
        >
          {{ formatBall(num) }}
        </el-tag>
      </div>
    </div>

    <div class="mt-20px">
      <div class="mb-10px font-bold">出球顺序号码</div>
      <div v-if="detail.drawOrderNumbers">
        <el-tag
          v-for="num in getRedNumbers(detail.drawOrderNumbers)"
          :key="'order-red-' + num"
          type="danger"
          class="mr-4px"
        >
          {{ formatBall(num) }}
        </el-tag>
        <el-tag
          v-for="num in getBlueNumbers(detail.drawOrderNumbers)"
          :key="'order-blue-' + num"
          type="primary"
          class="mr-4px"
        >
          {{ formatBall(num) }}
        </el-tag>
      </div>
    </div>

    <div class="mt-20px">
      <div class="mb-10px font-bold">奖级明细</div>
      <el-table :data="detail.prizeLevelList || []" border>
        <el-table-column label="奖级" prop="prizeLevel" min-width="120" />
        <el-table-column label="中奖注数" prop="stakeCount" width="120">
          <template #default="scope">
            {{ formatCount(scope.row.stakeCount) }}
          </template>
        </el-table-column>
        <el-table-column label="单注奖金" prop="stakeAmount" min-width="120">
          <template #default="scope">
            {{ formatAmount(scope.row.stakeAmount) }}
          </template>
        </el-table-column>
        <el-table-column label="总奖金" prop="totalPrizeAmount" min-width="120">
          <template #default="scope">
            {{ formatAmount(scope.row.totalPrizeAmount) }}
          </template>
        </el-table-column>
      </el-table>
    </div>
  </el-drawer>
</template>

<script lang="ts" setup>
import * as DltDrawApi from '@/api/lottery/dlt'
import { formatDate } from '@/utils/formatTime'

const visible = ref(false)
const loading = ref(false)
const detail = ref<DltDrawApi.DltDrawVO>({
  id: 0,
  lotteryDrawNum: '',
  lotteryDrawTime: '',
  lotteryDrawStatus: 0,
  lotteryGameName: '',
  totalSaleAmount: 0,
  poolBalance: 0,
  poolBalanceAfterdraw: 0,
  drawPdfUrl: ''
})

const open = async (id: number) => {
  visible.value = true
  loading.value = true
  try {
    detail.value = await DltDrawApi.getDltDraw(id)
  } finally {
    loading.value = false
  }
}

const getRedNumbers = (numbers: DltDrawApi.DltDrawNumberVO) => {
  return [numbers.red1, numbers.red2, numbers.red3, numbers.red4, numbers.red5]
}

const getBlueNumbers = (numbers: DltDrawApi.DltDrawNumberVO) => {
  return [numbers.blue1, numbers.blue2]
}

const formatDrawDate = (date?: string) => {
  return formatDate(date, 'YYYY-MM-DD') || '-'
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

const formatCount = (count?: number) => {
  if (count === undefined || count === null) {
    return '-'
  }
  return count.toLocaleString('zh-CN')
}

defineExpose({ open })
</script>
