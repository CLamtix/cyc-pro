<template>
  <div v-if="items.length" class="carry-panel">
    <div class="carry-title">{{ zoneLabel }} {{ formatBall(mainNumber) }} 带出排序</div>
    <table class="carry-table">
      <thead>
        <tr>
          <th>序号</th>
          <th>号码</th>
          <th>次数</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(item, index) in items" :key="item.number">
          <td class="col-rank">{{ index + 1 }}</td>
          <td class="col-number">
            <span class="ball" :class="zone">{{ formatBall(item.number) }}</span>
          </td>
          <td class="col-count">{{ item.count }}</td>
        </tr>
      </tbody>
    </table>
  </div>
  <div v-else class="carry-empty">暂无统计数据，请先在「号码带出统计」中计算</div>
</template>

<script lang="ts" setup>
import type { DltNumberCarryItemVO } from '@/api/lottery/dlt/carryStat'

defineOptions({ name: 'DltCarryRankPanel' })

const props = defineProps({
  items: { type: Array as PropType<DltNumberCarryItemVO[]>, default: () => [] },
  zone: { type: String, required: true },
  mainNumber: { type: Number, required: true }
})

const zoneLabel = computed(() => (props.zone === 'red' ? '红区' : '蓝区'))

const formatBall = (num: number) => {
  return num < 10 ? `0${num}` : `${num}`
}
</script>

<style scoped lang="scss">
.carry-panel {
  .carry-title {
    font-weight: 600;
    margin-bottom: 8px;
    color: #303133;
    font-size: 13px;
    line-height: 1.4;
  }
}

.carry-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 12px;

  th,
  td {
    padding: 4px 8px;
    text-align: center;
    border-bottom: 1px solid #f0f0f0;
  }

  thead th {
    color: #909399;
    font-weight: 500;
    background: #fafafa;
  }

  tbody tr:last-child td {
    border-bottom: none;
  }

  .col-rank {
    width: 36px;
    color: #909399;
  }

  .col-number {
    width: 48px;
  }

  .col-count {
    width: 48px;
    color: #606266;
    font-weight: 500;
  }
}

.ball {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  color: #fff;
  font-size: 10px;
  font-weight: 600;

  &.red {
    background: #e74c3c;
  }

  &.blue {
    background: #3498db;
  }
}

.carry-empty {
  color: #909399;
  font-size: 12px;
  line-height: 1.5;
}
</style>

<style lang="scss">
.carry-rank-popover {
  padding: 10px 12px !important;

  .carry-table tbody {
    display: block;
    max-height: 240px;
    overflow-y: auto;
  }

  .carry-table thead,
  .carry-table tbody tr {
    display: table;
    width: 100%;
    table-layout: fixed;
  }
}
</style>
