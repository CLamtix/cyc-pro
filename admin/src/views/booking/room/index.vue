<template>
  <!-- 企业管理：房间列表、上下架 -->
  <ContentWrap>
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="68px"
    >
      <el-form-item label="名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="房间名称"
          clearable
          class="!w-200px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部" clearable class="!w-160px">
          <el-option label="草稿" value="DRAFT" />
          <el-option label="上架" value="ON_SHELF" />
          <el-option label="下架" value="OFF_SHELF" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" />重置</el-button>
        <el-button type="primary" plain @click="openForm('create')">
          <Icon icon="ep:plus" class="mr-5px" />新建
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="封面" align="center" width="80">
        <template #default="scope">
          <el-image
            v-if="scope.row.coverUrl"
            :src="scope.row.coverUrl"
            class="h-40px w-40px"
            fit="cover"
          />
        </template>
      </el-table-column>
      <el-table-column label="名称" align="center" prop="name" min-width="120" />
      <el-table-column label="容纳" align="center" prop="capacity" width="80" />
      <el-table-column label="起价(元)" align="center" width="100">
        <template #default="scope">
          {{ ((scope.row.startingPriceFen || 0) / 100).toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag :type="statusTag(scope.row.status)">{{ statusLabel(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="排序" align="center" prop="sortNo" width="80" />
      <el-table-column label="操作" align="center" width="240" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="openForm('update', scope.row.id)">编辑</el-button>
          <el-button
            v-if="scope.row.status !== 'ON_SHELF'"
            link
            type="success"
            @click="handleStatus(scope.row.id, 'ON_SHELF')"
          >
            上架
          </el-button>
          <el-button
            v-if="scope.row.status === 'ON_SHELF'"
            link
            type="warning"
            @click="handleStatus(scope.row.id, 'OFF_SHELF')"
          >
            下架
          </el-button>
          <el-button
            v-if="scope.row.status !== 'ON_SHELF'"
            link
            type="danger"
            @click="handleDelete(scope.row.id)"
          >
            删除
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

  <RoomForm ref="formRef" @success="getList" />
</template>

<script lang="ts" setup>
/**
 * 企业管理：房间列表、上下架
 */
import * as RoomApi from '@/api/booking/room'
import RoomForm from './RoomForm.vue'

defineOptions({ name: 'BookingMerchantRoom' })

const message = useMessage()
const loading = ref(false)
const total = ref(0)
const list = ref<RoomApi.MerchantRoomVO[]>([])
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: undefined as string | undefined,
  status: undefined as string | undefined
})

const statusLabel = (status?: string) => {
  const map: Record<string, string> = { DRAFT: '草稿', ON_SHELF: '上架', OFF_SHELF: '下架' }
  return map[status || ''] || status || '-'
}

const statusTag = (status?: string) => {
  if (status === 'ON_SHELF') return 'success'
  if (status === 'OFF_SHELF') return 'info'
  return 'warning'
}

const getList = async () => {
  loading.value = true
  try {
    const data = await RoomApi.getMerchantRoomPage(queryParams)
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

const formRef = ref()
const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

const handleStatus = async (id: number, status: string) => {
  try {
    await message.confirm(status === 'ON_SHELF' ? '确认上架该房间？' : '确认下架该房间？')
    await RoomApi.updateMerchantRoomStatus(id, status)
    message.success('操作成功')
    await getList()
  } catch {}
}

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await RoomApi.deleteMerchantRoom(id)
    message.success('删除成功')
    await getList()
  } catch {}
}

onMounted(() => {
  getList()
})
</script>
