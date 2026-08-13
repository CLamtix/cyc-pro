<template>
  <!-- 企业管理：电闸登记、绑定房间、指令日志只读 -->
  <ContentWrap>
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="68px"
    >
      <el-form-item label="序列号" prop="deviceSn">
        <el-input
          v-model="queryParams.deviceSn"
          placeholder="设备 SN"
          clearable
          class="!w-180px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="名称" prop="deviceName">
        <el-input
          v-model="queryParams.deviceName"
          placeholder="设备名称"
          clearable
          class="!w-160px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="在线" prop="onlineStatus">
        <el-select v-model="queryParams.onlineStatus" placeholder="全部" clearable class="!w-140px">
          <el-option label="在线" value="ONLINE" />
          <el-option label="离线" value="OFFLINE" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" />重置</el-button>
        <el-button
          type="primary"
          plain
          v-hasPermi="['booking:merchant-device:create']"
          @click="openCreate"
        >
          <Icon icon="ep:plus" class="mr-5px" />登记设备
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="序列号" align="center" prop="deviceSn" min-width="140" />
      <el-table-column label="名称" align="center" prop="deviceName" min-width="120" />
      <el-table-column label="网关" align="center" prop="gatewayType" width="90" />
      <el-table-column label="在线" align="center" width="90">
        <template #default="scope">
          <el-tag :type="scope.row.onlineStatus === 'ONLINE' ? 'success' : 'info'">
            {{ scope.row.onlineStatus === 'ONLINE' ? '在线' : '离线' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="绑定房间" align="center" min-width="120">
        <template #default="scope">
          {{ roomName(scope.row.roomId) }}
        </template>
      </el-table-column>
      <el-table-column label="心跳" align="center" prop="lastHeartbeatAt" min-width="170" />
      <el-table-column label="操作" align="center" width="200" fixed="right">
        <template #default="scope">
          <el-button
            link
            type="primary"
            v-hasPermi="['booking:merchant-device:create']"
            @click="openBind(scope.row)"
          >
            绑定房间
          </el-button>
          <el-button link type="primary" @click="openLogs(scope.row)">指令日志</el-button>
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

  <Dialog v-model="createVisible" title="登记设备" width="420px">
    <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="88px">
      <el-form-item label="序列号" prop="deviceSn">
        <el-input v-model="createForm.deviceSn" maxlength="64" placeholder="设备 SN" />
      </el-form-item>
      <el-form-item label="名称" prop="deviceName">
        <el-input v-model="createForm.deviceName" maxlength="64" />
      </el-form-item>
      <el-form-item label="网关" prop="gatewayType">
        <el-select v-model="createForm.gatewayType" class="!w-200px">
          <el-option label="HTTP" value="HTTP" />
          <el-option label="MQTT" value="MQTT" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="createVisible = false">取消</el-button>
      <el-button type="primary" :loading="createLoading" @click="submitCreate">确定</el-button>
    </template>
  </Dialog>

  <Dialog v-model="bindVisible" title="绑定房间" width="420px">
    <el-form label-width="88px">
      <el-form-item label="设备">{{ bindDevice?.deviceSn }}</el-form-item>
      <el-form-item label="房间" required>
        <el-select v-model="bindRoomId" filterable placeholder="选择房间" class="!w-240px">
          <el-option
            v-for="room in roomOptions"
            :key="room.id"
            :label="room.name"
            :value="room.id"
          />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="bindVisible = false">取消</el-button>
      <el-button type="primary" :loading="bindLoading" @click="submitBind">绑定</el-button>
    </template>
  </Dialog>

  <el-drawer v-model="logVisible" :title="logTitle" size="560px">
    <el-table v-loading="logLoading" :data="logList" size="small">
      <el-table-column label="指令" align="center" prop="command" width="110" />
      <el-table-column label="状态" align="center" prop="status" width="110" />
      <el-table-column label="重试" align="center" prop="retryCount" width="70" />
      <el-table-column label="订单" align="center" prop="orderId" width="80" />
      <el-table-column label="时间" align="center" prop="createTime" min-width="160" />
    </el-table>
    <Pagination
      :total="logTotal"
      v-model:page="logQuery.pageNo"
      v-model:limit="logQuery.pageSize"
      @pagination="loadLogs"
    />
  </el-drawer>
</template>

<script lang="ts" setup>
/**
 * 企业管理：设备列表、登记、绑定房间、指令日志只读
 */
import type { FormInstance, FormRules } from 'element-plus'
import * as DeviceApi from '@/api/booking/device'
import * as RoomApi from '@/api/booking/room'

defineOptions({ name: 'BookingMerchantDevice' })

const message = useMessage()
const loading = ref(false)
const total = ref(0)
const list = ref<DeviceApi.MerchantDeviceVO[]>([])
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  deviceSn: undefined as string | undefined,
  deviceName: undefined as string | undefined,
  onlineStatus: undefined as string | undefined
})
const roomOptions = ref<RoomApi.MerchantRoomVO[]>([])

const roomName = (roomId?: number) => {
  if (!roomId) return '-'
  return roomOptions.value.find((r) => r.id === roomId)?.name || `#${roomId}`
}

/** 加载房间下拉（绑定用） */
const loadRooms = async () => {
  const data = await RoomApi.getMerchantRoomPage({ pageNo: 1, pageSize: 100 })
  roomOptions.value = data.list || []
}

const getList = async () => {
  loading.value = true
  try {
    const data = await DeviceApi.getMerchantDevicePage(queryParams)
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

const createVisible = ref(false)
const createLoading = ref(false)
const createFormRef = ref<FormInstance>()
const createForm = reactive({
  deviceSn: '',
  deviceName: '',
  gatewayType: 'HTTP'
})
const createRules = reactive<FormRules>({
  deviceSn: [{ required: true, message: '请输入设备序列号', trigger: 'blur' }]
})

const openCreate = () => {
  createForm.deviceSn = ''
  createForm.deviceName = ''
  createForm.gatewayType = 'HTTP'
  createVisible.value = true
}

const submitCreate = async () => {
  await createFormRef.value?.validate()
  createLoading.value = true
  try {
    // 1. 登记设备
    await DeviceApi.createMerchantDevice({
      deviceSn: createForm.deviceSn.trim(),
      deviceName: createForm.deviceName.trim() || undefined,
      gatewayType: createForm.gatewayType
    })
    message.success('登记成功')
    createVisible.value = false
    await getList()
  } finally {
    createLoading.value = false
  }
}

const bindVisible = ref(false)
const bindLoading = ref(false)
const bindDevice = ref<DeviceApi.MerchantDeviceVO>()
const bindRoomId = ref<number>()

const openBind = async (row: DeviceApi.MerchantDeviceVO) => {
  bindDevice.value = row
  bindRoomId.value = row.roomId
  if (!roomOptions.value.length) {
    await loadRooms()
  }
  bindVisible.value = true
}

const submitBind = async () => {
  if (!bindDevice.value?.id || !bindRoomId.value) {
    message.warning('请选择房间')
    return
  }
  bindLoading.value = true
  try {
    await DeviceApi.bindRoomDevice({ roomId: bindRoomId.value, deviceId: bindDevice.value.id })
    message.success('绑定成功')
    bindVisible.value = false
    await getList()
  } finally {
    bindLoading.value = false
  }
}

const logVisible = ref(false)
const logLoading = ref(false)
const logList = ref<DeviceApi.MerchantIotCommandVO[]>([])
const logTotal = ref(0)
const logDevice = ref<DeviceApi.MerchantDeviceVO>()
const logQuery = reactive({
  pageNo: 1,
  pageSize: 10
})
const logTitle = computed(() =>
  logDevice.value ? `指令日志 · ${logDevice.value.deviceSn}` : '指令日志'
)

const openLogs = (row: DeviceApi.MerchantDeviceVO) => {
  logDevice.value = row
  logQuery.pageNo = 1
  logVisible.value = true
  loadLogs()
}

const loadLogs = async () => {
  if (!logDevice.value?.id) return
  logLoading.value = true
  try {
    const data = await DeviceApi.getMerchantIotCommandPage({
      pageNo: logQuery.pageNo,
      pageSize: logQuery.pageSize,
      deviceId: logDevice.value.id
    })
    logList.value = data.list
    logTotal.value = data.total
  } finally {
    logLoading.value = false
  }
}

onMounted(async () => {
  await loadRooms()
  await getList()
})
</script>
