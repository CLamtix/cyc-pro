<template>
  <ContentWrap>
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="80px"
    >
      <el-form-item label="主号码" prop="mainNumber">
        <el-input-number
          v-model="queryParams.mainNumber"
          :min="1"
          :max="35"
          controls-position="right"
          placeholder="主号码"
          class="!w-160px"
        />
      </el-form-item>
      <el-form-item label="分区" prop="zoneType">
        <el-select v-model="queryParams.zoneType" placeholder="全部" clearable class="!w-160px">
          <el-option label="红区" value="red" />
          <el-option label="蓝区" value="blue" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
        <el-button
          type="primary"
          plain
          :loading="computing"
          @click="handleCompute"
          v-hasPermi="['lottery:dlt-carry-stat:compute']"
        >
          <Icon icon="ep:data-analysis" class="mr-5px" /> 重新计算
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="分区" align="center" prop="zoneType" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.zoneType === 'red' ? 'danger' : 'primary'">
            {{ scope.row.zoneType === 'red' ? '红区' : '蓝区' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="主号码" align="center" prop="mainNumber" width="90">
        <template #default="scope">
          <el-tag :type="scope.row.zoneType === 'red' ? 'danger' : 'primary'">
            {{ formatBall(scope.row.mainNumber) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="带出次数 Top10" align="left" min-width="360">
        <template #default="scope">
          <el-tag
            v-for="item in getTopCarryItems(scope.row.carrySortedJson)"
            :key="scope.row.id + '-' + item.number"
            :type="scope.row.zoneType === 'red' ? 'danger' : 'primary'"
            class="mr-6px mb-4px"
          >
            {{ formatBall(item.number) }} × {{ item.count }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="带出号码数" align="center" width="110">
        <template #default="scope">
          {{ scope.row.carrySortedJson?.length ?? 0 }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="100" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="openDetail(scope.row)"> 查看全部 </el-button>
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

  <el-dialog v-model="detailVisible" :title="detailTitle" width="640px">
    <el-table :data="detailList" max-height="480">
      <el-table-column label="带出号码" align="center" prop="number" width="120">
        <template #default="scope">
          {{ formatBall(scope.row.number) }}
        </template>
      </el-table-column>
      <el-table-column label="带出次数" align="center" prop="count" />
    </el-table>
  </el-dialog>
</template>

<script lang="ts" setup>
import * as DltCarryStatApi from '@/api/lottery/dlt/carryStat'

defineOptions({ name: 'LotteryDltCarryStat' })

const message = useMessage()

const loading = ref(true)
const computing = ref(false)
const total = ref(0)
const list = ref<DltCarryStatApi.DltNumberCarryStatVO[]>([])
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  mainNumber: undefined as number | undefined,
  zoneType: undefined as string | undefined
})
const queryFormRef = ref()

const detailVisible = ref(false)
const detailTitle = ref('')
const detailList = ref<DltCarryStatApi.DltNumberCarryItemVO[]>([])

const getList = async () => {
  loading.value = true
  try {
    const data = await DltCarryStatApi.getDltCarryStatPage(queryParams)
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
  queryParams.mainNumber = undefined
  queryParams.zoneType = undefined
  handleQuery()
}

const handleCompute = async () => {
  try {
    await message.confirm('将清空现有统计数据并基于全部开奖期次重新计算，是否继续？')
    computing.value = true
    const result = await DltCarryStatApi.computeDltCarryStat()
    message.success(
      `计算完成：相邻期对 ${result.pairCount} 组，写入 ${result.rowCount} 行，耗时 ${result.durationMs} ms`
    )
    await getList()
  } finally {
    computing.value = false
  }
}

const openDetail = (row: DltCarryStatApi.DltNumberCarryStatVO) => {
  detailTitle.value = `${row.zoneType === 'red' ? '红区' : '蓝区'} ${formatBall(row.mainNumber)} 带出明细`
  detailList.value = row.carrySortedJson || []
  detailVisible.value = true
}

const getTopCarryItems = (items?: DltCarryStatApi.DltNumberCarryItemVO[]) => {
  return (items || []).slice(0, 10)
}

const formatBall = (num: number) => {
  return num < 10 ? `0${num}` : `${num}`
}

onMounted(() => {
  getList()
})
</script>
