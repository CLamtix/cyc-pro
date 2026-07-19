<template>
  <ContentWrap>
    <el-form :inline="true" class="-mb-15px">
      <el-form-item label="展示期数">
        <el-select v-model="limit" class="!w-120px" @change="loadData">
          <el-option v-for="item in limitOptions" :key="item" :label="`${item} 期`" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="loadData"><Icon icon="ep:refresh" class="mr-5px" /> 刷新</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap v-loading="loading">
    <div class="trend-scroll">
      <table class="trend-table">
        <thead>
          <tr>
            <th class="col-issue sticky-col" rowspan="2">期号</th>
            <th class="zone-red" :colspan="RED_MAX">红球</th>
            <th class="zone-blue" :colspan="BLUE_MAX">蓝球</th>
          </tr>
          <tr>
            <th v-for="num in redRange" :key="'rh-' + num" class="num-head zone-red">{{ formatBall(num) }}</th>
            <th v-for="num in blueRange" :key="'bh-' + num" class="num-head zone-blue">{{ formatBall(num) }}</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="(row, rowIndex) in trendRows"
            :key="row.lotteryDrawNum"
            :class="{ 'last-row': rowIndex === trendRows.length - 1 }"
          >
            <td class="col-issue sticky-col">{{ row.lotteryDrawNum }}</td>
            <td v-for="num in redRange" :key="row.lotteryDrawNum + '-r-' + num" class="cell">
              <template v-if="row.redCells[num].hit">
                <el-popover
                  v-if="rowIndex === trendRows.length - 1"
                  placement="top"
                  :width="200"
                  trigger="hover"
                  popper-class="carry-rank-popover"
                >
                  <template #reference>
                    <span class="ball red">{{ formatBall(num) }}</span>
                  </template>
                  <CarryRankPanel :items="getCarrySorted('red', num)" zone="red" :main-number="num" />
                </el-popover>
                <span v-else class="ball red">{{ formatBall(num) }}</span>
              </template>
              <span v-else class="omit">{{ row.redCells[num].omit }}</span>
            </td>
            <td v-for="num in blueRange" :key="row.lotteryDrawNum + '-b-' + num" class="cell">
              <template v-if="row.blueCells[num].hit">
                <el-popover
                  v-if="rowIndex === trendRows.length - 1"
                  placement="top"
                  :width="200"
                  trigger="hover"
                  popper-class="carry-rank-popover"
                >
                  <template #reference>
                    <span class="ball blue">{{ formatBall(num) }}</span>
                  </template>
                  <CarryRankPanel :items="getCarrySorted('blue', num)" zone="blue" :main-number="num" />
                </el-popover>
                <span v-else class="ball blue">{{ formatBall(num) }}</span>
              </template>
              <span v-else class="omit">{{ row.blueCells[num].omit }}</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div v-if="!loading && trendRows.length === 0" class="empty-tip">暂无开奖数据</div>
  </ContentWrap>
</template>

<script lang="ts" setup>
import * as DltTrendApi from '@/api/lottery/dlt/trend'
import * as DltCarryStatApi from '@/api/lottery/dlt/carryStat'
import CarryRankPanel from './CarryRankPanel.vue'

defineOptions({ name: 'LotteryDltTrend' })

const RED_MAX = 35
const BLUE_MAX = 12
const redRange = Array.from({ length: RED_MAX }, (_, i) => i + 1)
const blueRange = Array.from({ length: BLUE_MAX }, (_, i) => i + 1)
const limitOptions = [20, 30, 50, 80, 100]

interface CellState {
  hit: boolean
  omit: number
}

interface TrendRowView {
  lotteryDrawNum: string
  lotteryDrawTime: string
  redCells: Record<number, CellState>
  blueCells: Record<number, CellState>
}

const loading = ref(true)
const limit = ref(30)
const trendRows = ref<TrendRowView[]>([])
const carryMap = ref<Map<string, DltCarryStatApi.DltNumberCarryItemVO[]>>(new Map())

const formatBall = (num: number) => {
  return num < 10 ? `0${num}` : `${num}`
}

const buildTrendRows = (draws: DltTrendApi.DltTrendRowVO[]): TrendRowView[] => {
  const redOmits = Array(RED_MAX + 1).fill(0)
  const blueOmits = Array(BLUE_MAX + 1).fill(0)
  const rows: TrendRowView[] = []

  for (const draw of draws) {
    const redSet = new Set(draw.redNumbers)
    const blueSet = new Set(draw.blueNumbers)
    const redCells: Record<number, CellState> = {}
    const blueCells: Record<number, CellState> = {}

    for (let num = 1; num <= RED_MAX; num++) {
      if (redSet.has(num)) {
        redOmits[num] = 0
        redCells[num] = { hit: true, omit: 0 }
      } else {
        redOmits[num] += 1
        redCells[num] = { hit: false, omit: redOmits[num] }
      }
    }
    for (let num = 1; num <= BLUE_MAX; num++) {
      if (blueSet.has(num)) {
        blueOmits[num] = 0
        blueCells[num] = { hit: true, omit: 0 }
      } else {
        blueOmits[num] += 1
        blueCells[num] = { hit: false, omit: blueOmits[num] }
      }
    }

    rows.push({
      lotteryDrawNum: draw.lotteryDrawNum,
      lotteryDrawTime: draw.lotteryDrawTime,
      redCells,
      blueCells
    })
  }
  return rows
}

const buildCarryMap = (list: DltCarryStatApi.DltNumberCarryStatVO[]) => {
  const map = new Map<string, DltCarryStatApi.DltNumberCarryItemVO[]>()
  for (const item of list) {
    map.set(`${item.zoneType}-${item.mainNumber}`, item.carrySortedJson || [])
  }
  carryMap.value = map
}

const getCarrySorted = (zone: string, mainNumber: number) => {
  return carryMap.value.get(`${zone}-${mainNumber}`) || []
}

const loadData = async () => {
  loading.value = true
  try {
    const [draws, carryList] = await Promise.all([
      DltTrendApi.getDltTrendList({ limit: limit.value }),
      DltCarryStatApi.getDltCarryStatList()
    ])
    trendRows.value = buildTrendRows(draws)
    buildCarryMap(carryList)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.trend-scroll {
  width: 100%;
  overflow-x: auto;
  border: 1px solid #ebeef5;
  border-radius: 4px;
}

.trend-table {
  width: 100%;
  table-layout: fixed;
  border-collapse: collapse;
  font-size: 10px;
  text-align: center;
  background: #fff;

  th,
  td {
    border: 1px solid #ebeef5;
    padding: 0;
    height: 22px;
    box-sizing: border-box;
    overflow: hidden;
  }

  thead th {
    font-weight: 600;
    line-height: 22px;
  }

  .zone-red {
    background: #fde8e8;
    color: #c0392b;
  }

  .zone-blue {
    background: #e8f4fd;
    color: #2980b9;
  }

  .num-head {
    font-size: 9px;
    padding: 0;
  }

  .col-issue {
    width: 56px;
    font-weight: 600;
    font-size: 10px;
    background: #fafafa;
  }

  .sticky-col {
    position: sticky;
    left: 0;
    z-index: 2;
    box-shadow: 2px 0 4px rgba(0, 0, 0, 0.06);
  }

  tbody tr:nth-child(even) td:not(.sticky-col) {
    background: #fafbfc;
  }

  .last-row td:not(.sticky-col) {
    background: #fff8e6 !important;
  }

  .cell {
    vertical-align: middle;
  }
}

.ball {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  color: #fff;
  font-size: 9px;
  font-weight: 600;
  line-height: 1;
  cursor: default;

  &.red {
    background: #e74c3c;
  }

  &.blue {
    background: #3498db;
  }
}

.last-row .ball {
  cursor: pointer;
  box-shadow: 0 0 0 1px rgba(255, 193, 7, 0.6);
}

.omit {
  color: #bdc3c7;
  font-size: 9px;
}

.empty-tip {
  padding: 40px 0;
  text-align: center;
  color: #909399;
}
</style>
