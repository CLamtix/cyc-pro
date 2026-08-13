<template>
  <!-- 企业管理：客服会话列表与回复 -->
  <ContentWrap>
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="68px"
    >
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部" clearable class="!w-160px">
          <el-option label="进行中" value="OPEN" />
          <el-option label="已关闭" value="CLOSED" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户" prop="userId">
        <el-input
          v-model="queryParams.userId"
          placeholder="C 端 userId"
          clearable
          class="!w-160px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" />重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="会话" align="center" prop="id" width="90" />
      <el-table-column label="用户" align="center" prop="userId" min-width="120" />
      <el-table-column label="接待员工" align="center" prop="staffId" min-width="120" />
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'OPEN' ? 'success' : 'info'">
            {{ scope.row.status === 'OPEN' ? '进行中' : '已关闭' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="最后消息" align="center" prop="lastMsgAt" min-width="170" />
      <el-table-column label="创建时间" align="center" prop="createTime" min-width="170" />
      <el-table-column label="操作" align="center" width="160" fixed="right">
        <template #default="scope">
          <el-button
            link
            type="primary"
            v-hasPermi="['booking:merchant-cs:query']"
            @click="openChat(scope.row)"
          >
            消息
          </el-button>
          <el-button
            v-if="scope.row.status === 'OPEN'"
            link
            type="warning"
            v-hasPermi="['booking:merchant-cs:reply']"
            @click="handleClose(scope.row.id)"
          >
            关闭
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

  <el-drawer v-model="chatVisible" :title="chatTitle" size="480px" @opened="loadMessages">
    <div v-loading="msgLoading" class="min-h-240px">
      <div
        v-for="item in messages"
        :key="item.id"
        class="mb-12px"
        :class="item.senderType === 'STAFF' ? 'text-right' : 'text-left'"
      >
        <div class="text-12px text-[var(--el-text-color-secondary)] mb-4px">
          {{ senderLabel(item.senderType) }} · {{ item.createTime }}
        </div>
        <el-tag v-if="item.msgType === 'IMAGE'" type="info">图片 {{ item.content }}</el-tag>
        <span v-else>{{ item.content }}</span>
      </div>
      <el-empty v-if="!msgLoading && messages.length === 0" description="暂无消息" />
    </div>
    <div v-if="current?.status === 'OPEN'" class="mt-16px">
      <el-input
        v-model="reply"
        type="textarea"
        :rows="3"
        maxlength="2000"
        show-word-limit
        placeholder="回复用户"
      />
      <div class="mt-12px flex justify-end">
        <el-button
          type="primary"
          :loading="replying"
          v-hasPermi="['booking:merchant-cs:reply']"
          @click="handleReply"
        >
          发送
        </el-button>
      </div>
    </div>
  </el-drawer>
</template>

<script lang="ts" setup>
/**
 * 企业管理：客服会话列表、拉消息、回复、关闭
 */
import * as CsApi from '@/api/booking/cs'

defineOptions({ name: 'BookingMerchantCs' })

const message = useMessage()
const loading = ref(false)
const total = ref(0)
const list = ref<CsApi.MerchantCsSessionVO[]>([])
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  status: undefined as string | undefined,
  userId: undefined as string | undefined
})
const chatVisible = ref(false)
const current = ref<CsApi.MerchantCsSessionVO>()
const messages = ref<CsApi.MerchantCsMessageVO[]>([])
const msgLoading = ref(false)
const reply = ref('')
const replying = ref(false)

const chatTitle = computed(() =>
  current.value ? `会话 #${current.value.id} · 用户 ${current.value.userId}` : '客服消息'
)

const senderLabel = (type?: string) => {
  if (type === 'STAFF') return '客服'
  if (type === 'SYSTEM') return '系统'
  return '用户'
}

const getList = async () => {
  loading.value = true
  try {
    const data = await CsApi.getMerchantCsSessionPage({
      pageNo: queryParams.pageNo,
      pageSize: queryParams.pageSize,
      status: queryParams.status,
      userId: queryParams.userId ? Number(queryParams.userId) : undefined
    })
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

const openChat = (row: CsApi.MerchantCsSessionVO) => {
  current.value = row
  reply.value = ''
  chatVisible.value = true
}

const loadMessages = async () => {
  if (!current.value?.id) return
  msgLoading.value = true
  try {
    const data = await CsApi.getMerchantCsMessagePage({
      pageNo: 1,
      pageSize: 50,
      sessionId: current.value.id
    })
    messages.value = [...(data.list || [])].reverse()
  } finally {
    msgLoading.value = false
  }
}

const handleReply = async () => {
  if (!current.value?.id || !reply.value.trim()) {
    message.warning('请输入回复内容')
    return
  }
  replying.value = true
  try {
    await CsApi.createMerchantCsMessage({
      sessionId: current.value.id,
      msgType: 'TEXT',
      content: reply.value.trim()
    })
    reply.value = ''
    message.success('已发送')
    await loadMessages()
    await getList()
  } finally {
    replying.value = false
  }
}

const handleClose = async (sessionId?: number) => {
  if (!sessionId) return
  try {
    await message.confirm('确认关闭该会话？关闭后不可再回复。')
    await CsApi.closeMerchantCsSession({ sessionId })
    message.success('已关闭')
    await getList()
    if (current.value?.id === sessionId) {
      current.value = { ...current.value, status: 'CLOSED' }
    }
  } catch {}
}

onMounted(() => {
  getList()
})
</script>
