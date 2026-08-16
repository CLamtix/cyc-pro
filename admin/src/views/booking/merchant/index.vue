<template>
  <!-- 租户内商户列表：建商户 → 进店铺 -->
  <ContentWrap>
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="80px"
    >
      <el-form-item label="简称" prop="shortName">
        <el-input
          v-model="queryParams.shortName"
          placeholder="展示简称"
          clearable
          class="!w-180px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部" clearable class="!w-140px">
          <el-option label="草稿" value="DRAFT" />
          <el-option label="营业中" value="OPEN" />
          <el-option label="已歇业" value="CLOSED" />
          <el-option label="已注销" value="CANCELLED" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" />重置</el-button>
        <el-button
          type="primary"
          plain
          v-hasPermi="['booking:merchant:create']"
          @click="openForm('create')"
        >
          <Icon icon="ep:plus" class="mr-5px" />新建商户
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="Logo" align="center" width="80">
        <template #default="scope">
          <el-image
            v-if="scope.row.logoUrl"
            :src="scope.row.logoUrl"
            class="h-40px w-40px"
            fit="cover"
          />
        </template>
      </el-table-column>
      <el-table-column label="简称" align="center" prop="shortName" min-width="120" />
      <el-table-column label="merchant_code" align="center" prop="merchantCode" min-width="120" />
      <el-table-column label="业态" align="center" prop="category" width="100">
        <template #default="scope">
          {{ categoryLabel(scope.row.category) }}
        </template>
      </el-table-column>
      <el-table-column label="微信商户号" align="center" prop="wxMchId" min-width="120">
        <template #default="scope">
          {{ scope.row.wxMchId || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag :type="statusTag(scope.row.status)">{{ statusLabel(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="220" fixed="right">
        <template #default="scope">
          <el-button
            link
            type="primary"
            v-hasPermi="['booking:shop:query']"
            @click="goShops(scope.row)"
          >
            店铺
          </el-button>
          <el-button
            link
            type="primary"
            v-hasPermi="['booking:merchant:update']"
            @click="openForm('update', scope.row.id)"
          >
            编辑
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

  <Dialog v-model="formVisible" :title="formTitle" width="520px">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="110px"
    >
      <el-form-item label="展示简称" prop="shortName">
        <el-input v-model="formData.shortName" maxlength="32" />
      </el-form-item>
      <el-form-item label="业态" prop="category">
        <el-select v-model="formData.category" clearable class="!w-240px">
          <el-option label="自习室" value="STUDY" />
          <el-option label="棋牌" value="CHESS" />
          <el-option label="台球" value="BILLIARD" />
          <el-option label="会议室" value="MEETING" />
        </el-select>
      </el-form-item>
      <el-form-item label="Logo" prop="logoUrl">
        <UploadImg
          v-model="formData.logoUrl"
          height="96px"
          width="96px"
          :directory="RESERVATION_TEMP_DIRECTORY"
        />
      </el-form-item>
      <el-form-item label="微信商户号" prop="wxMchId">
        <el-input v-model="formData.wxMchId" maxlength="32" placeholder="开业前需配置" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="formVisible = false">取消</el-button>
      <el-button type="primary" :loading="formLoading" @click="submitForm">确定</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
/**
 * 商户管理：租户内多商户 CRUD，进入店铺列表
 */
import type { FormInstance, FormRules } from 'element-plus'
import * as MerchantApi from '@/api/booking/merchant'
import { RESERVATION_TEMP_DIRECTORY } from '@/utils/reservationFile'

defineOptions({ name: 'BookingMerchant' })

const router = useRouter()
const message = useMessage()
const loading = ref(false)
const total = ref(0)
const list = ref<MerchantApi.MerchantVO[]>([])
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  shortName: undefined as string | undefined,
  status: undefined as string | undefined
})

const formVisible = ref(false)
const formLoading = ref(false)
const formType = ref<'create' | 'update'>('create')
const formRef = ref<FormInstance>()
const formData = reactive<MerchantApi.MerchantVO>({
  shortName: '',
  logoUrl: '',
  category: '',
  wxMchId: ''
})
const formRules: FormRules = {
  shortName: [{ required: true, message: '请输入展示简称', trigger: 'blur' }]
}
const formTitle = computed(() => (formType.value === 'create' ? '新建商户' : '编辑商户'))

const categoryLabel = (c?: string) => {
  const map: Record<string, string> = {
    STUDY: '自习室',
    CHESS: '棋牌',
    BILLIARD: '台球',
    MEETING: '会议室'
  }
  return map[c || ''] || c || '-'
}

const statusLabel = (s?: string) => {
  const map: Record<string, string> = {
    DRAFT: '草稿',
    OPEN: '营业中',
    CLOSED: '已歇业',
    CANCELLED: '已注销'
  }
  return map[s || ''] || s || '-'
}

const statusTag = (s?: string) => {
  if (s === 'OPEN') return 'success'
  if (s === 'CLOSED') return 'warning'
  if (s === 'CANCELLED') return 'danger'
  return 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const data = await MerchantApi.getMerchantPage(queryParams)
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

const goShops = (row: MerchantApi.MerchantVO) => {
  if (!row.id) return
  router.push({ path: '/booking/shop', query: { merchantId: String(row.id) } })
}

const resetForm = () => {
  formData.id = undefined
  formData.shortName = ''
  formData.logoUrl = ''
  formData.category = ''
  formData.wxMchId = ''
  formRef.value?.resetFields()
}

const openForm = async (type: 'create' | 'update', id?: number) => {
  formType.value = type
  formVisible.value = true
  resetForm()
  if (type === 'update' && id) {
    formLoading.value = true
    try {
      const data = await MerchantApi.getMerchant(id)
      Object.assign(formData, data)
      if (!formData.logoUrl) formData.logoUrl = ''
    } finally {
      formLoading.value = false
    }
  }
}

const submitForm = async () => {
  await formRef.value?.validate()
  formLoading.value = true
  try {
    if (formType.value === 'create') {
      await MerchantApi.createMerchant({
        shortName: formData.shortName,
        logoUrl: formData.logoUrl,
        category: formData.category,
        wxMchId: formData.wxMchId
      })
      message.success('创建成功')
    } else {
      await MerchantApi.updateMerchant({
        id: formData.id,
        shortName: formData.shortName,
        logoUrl: formData.logoUrl,
        category: formData.category,
        wxMchId: formData.wxMchId
      })
      message.success('保存成功')
    }
    formVisible.value = false
    await getList()
  } finally {
    formLoading.value = false
  }
}

onMounted(getList)
</script>
