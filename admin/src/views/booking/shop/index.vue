<template>
  <!-- 商户下店铺：资料、开业/歇业 -->
  <ContentWrap>
    <el-alert
      v-if="merchantId"
      class="mb-12px"
      type="info"
      :closable="false"
      :title="`商户 #${merchantId}${merchantName ? ' · ' + merchantName : ''}：地址与开业在店铺侧维护`"
    />
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="80px"
    >
      <el-form-item label="商户" prop="merchantId">
        <el-select
          v-model="queryParams.merchantId"
          placeholder="选择商户"
          filterable
          class="!w-220px"
          @change="handleMerchantChange"
        >
          <el-option
            v-for="m in merchantOptions"
            :key="m.id"
            :label="`${m.shortName || '-'} (${m.merchantCode || m.id})`"
            :value="m.id!"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="店铺名称"
          clearable
          class="!w-160px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="bookingStatus">
        <el-select v-model="queryParams.bookingStatus" placeholder="全部" clearable class="!w-140px">
          <el-option label="未开业" value="DRAFT" />
          <el-option label="已开业" value="OPEN" />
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
          :disabled="!queryParams.merchantId"
          v-hasPermi="['booking:shop:create']"
          @click="openForm('create')"
        >
          <Icon icon="ep:plus" class="mr-5px" />新建店铺
        </el-button>
        <el-button link type="primary" @click="router.push('/booking/merchant')">返回商户</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="名称" align="center" prop="name" min-width="120" />
      <el-table-column label="shop_code" align="center" prop="shopCode" min-width="110" />
      <el-table-column label="地址" align="center" prop="address" min-width="160">
        <template #default="scope">
          {{ scope.row.address || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="开业状态" align="center" prop="bookingStatus" width="100">
        <template #default="scope">
          <el-tag :type="statusTag(scope.row.bookingStatus)">
            {{ statusLabel(scope.row.bookingStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="小程序路径" align="center" min-width="200">
        <template #default="scope">
          <span v-if="scope.row.miniProgramPath || scope.row.shopCode" class="break-all">
            {{ scope.row.miniProgramPath || `pages/tenant/home?code=${scope.row.shopCode}` }}
          </span>
          <span v-else>-</span>
          <el-button
            v-if="scope.row.shopCode"
            class="ml-4px"
            link
            type="primary"
            @click="copyPath(scope.row)"
          >
            复制
          </el-button>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="280" fixed="right">
        <template #default="scope">
          <el-button
            link
            type="primary"
            v-hasPermi="['booking:shop:update']"
            @click="openForm('update', scope.row.id)"
          >
            资料
          </el-button>
          <el-button
            v-if="scope.row.bookingStatus !== 'OPEN' && scope.row.bookingStatus !== 'CANCELLED'"
            link
            type="success"
            v-hasPermi="['booking:shop:open']"
            @click="handleOpen(scope.row)"
          >
            开业
          </el-button>
          <el-button
            v-if="scope.row.bookingStatus === 'OPEN'"
            link
            type="warning"
            v-hasPermi="['booking:shop:close']"
            @click="handleClose(scope.row)"
          >
            歇业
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

  <Dialog v-model="formVisible" :title="formTitle" width="640px">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="100px"
    >
      <el-form-item label="店铺名称" prop="name">
        <el-input v-model="formData.name" maxlength="64" />
      </el-form-item>
      <el-form-item label="Logo">
        <UploadImg
          v-model="formData.logoUrl"
          height="96px"
          width="96px"
          :directory="RESERVATION_TEMP_DIRECTORY"
        />
      </el-form-item>
      <el-form-item label="地址">
        <el-input v-model="formData.address" maxlength="256" />
      </el-form-item>
      <el-form-item label="纬度">
        <el-input-number v-model="formData.latitude" :controls="false" class="!w-200px" />
      </el-form-item>
      <el-form-item label="经度">
        <el-input-number v-model="formData.longitude" :controls="false" class="!w-200px" />
      </el-form-item>
      <el-form-item label="主页公告">
        <el-input v-model="homeConfig.notice" type="textarea" :rows="2" />
      </el-form-item>
      <el-form-item label="营业时间">
        <el-input v-model="homeConfig.businessHours" placeholder="09:00-22:00" />
      </el-form-item>
      <el-form-item label="主题色">
        <el-input v-model="homeConfig.themeColor" placeholder="#1F6FEB" class="!w-200px" />
      </el-form-item>
      <el-form-item label="客服开关">
        <el-switch v-model="homeConfig.csEnabled" />
      </el-form-item>
      <el-form-item label="Banner">
        <UploadImgs v-model="homeConfig.banners" :limit="6" :directory="RESERVATION_TEMP_DIRECTORY" />
      </el-form-item>
      <el-form-item v-if="formType === 'update' && formData.shopCode" label="门店码">
        <div class="flex items-start gap-16px">
          <Qrcode :text="miniProgramPath" :width="120" tag="img" />
          <div>
            <div class="mb-8px break-all">{{ miniProgramPath }}</div>
            <el-button size="small" @click="copyPath(formData)">复制路径</el-button>
          </div>
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="formVisible = false">取消</el-button>
      <el-button type="primary" :loading="formLoading" @click="submitForm">保存</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
/**
 * 店铺管理：资料维护、开业/歇业
 */
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessageBox } from 'element-plus'
import { useClipboard } from '@vueuse/core'
import { Qrcode } from '@/components/Qrcode'
import * as MerchantApi from '@/api/booking/merchant'
import * as ShopApi from '@/api/booking/shop'
import { RESERVATION_TEMP_DIRECTORY } from '@/utils/reservationFile'

defineOptions({ name: 'BookingShop' })

const route = useRoute()
const router = useRouter()
const message = useMessage()
const { copy } = useClipboard({ legacy: true })

const loading = ref(false)
const total = ref(0)
const list = ref<ShopApi.ShopVO[]>([])
const merchantOptions = ref<MerchantApi.MerchantVO[]>([])
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  merchantId: undefined as number | undefined,
  name: undefined as string | undefined,
  bookingStatus: undefined as string | undefined
})

const merchantId = computed(() => queryParams.merchantId)
const merchantName = computed(() => {
  const m = merchantOptions.value.find((x) => x.id === queryParams.merchantId)
  return m?.shortName || ''
})

const formVisible = ref(false)
const formLoading = ref(false)
const formType = ref<'create' | 'update'>('create')
const formRef = ref<FormInstance>()
const formData = reactive<ShopApi.ShopVO>({
  name: '',
  logoUrl: '',
  address: '',
  latitude: undefined,
  longitude: undefined
})
const homeConfig = reactive({
  banners: [] as string[],
  notice: '',
  themeColor: '#1F6FEB',
  businessHours: '',
  csEnabled: false
})
const formRules: FormRules = {
  name: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }]
}
const formTitle = computed(() => (formType.value === 'create' ? '新建店铺' : '店铺资料'))
const miniProgramPath = computed(() => {
  if (formData.miniProgramPath) return formData.miniProgramPath
  if (formData.shopCode) return `pages/tenant/home?code=${formData.shopCode}`
  return ''
})

const statusLabel = (s?: string) => {
  const map: Record<string, string> = {
    DRAFT: '未开业',
    OPEN: '已开业',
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

const loadMerchants = async () => {
  const data = await MerchantApi.getMerchantPage({ pageNo: 1, pageSize: 100 })
  merchantOptions.value = data.list || []
}

const getList = async () => {
  if (!queryParams.merchantId) {
    list.value = []
    total.value = 0
    return
  }
  loading.value = true
  try {
    const data = await ShopApi.getShopPage({
      pageNo: queryParams.pageNo,
      pageSize: queryParams.pageSize,
      merchantId: queryParams.merchantId,
      name: queryParams.name,
      bookingStatus: queryParams.bookingStatus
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

const handleMerchantChange = () => {
  handleQuery()
}

const resetQuery = () => {
  queryParams.name = undefined
  queryParams.bookingStatus = undefined
  handleQuery()
}

const copyPath = async (row: ShopApi.ShopVO) => {
  const path = row.miniProgramPath || (row.shopCode ? `pages/tenant/home?code=${row.shopCode}` : '')
  if (!path) return
  await copy(path)
  message.success('已复制小程序路径')
}

const parseConfigJson = (configJson?: string) => {
  homeConfig.banners = []
  homeConfig.notice = ''
  homeConfig.themeColor = '#1F6FEB'
  homeConfig.businessHours = ''
  homeConfig.csEnabled = false
  if (!configJson) return
  try {
    const parsed = JSON.parse(configJson)
    homeConfig.banners = parsed.banners || []
    homeConfig.notice = parsed.notice || ''
    homeConfig.themeColor = parsed.themeColor || '#1F6FEB'
    homeConfig.businessHours = parsed.businessHours || ''
    homeConfig.csEnabled = !!parsed.csEnabled
  } catch {
    // ignore
  }
}

const buildConfigJson = () =>
  JSON.stringify({
    banners: (homeConfig.banners || []).filter(Boolean),
    notice: homeConfig.notice,
    themeColor: homeConfig.themeColor,
    businessHours: homeConfig.businessHours,
    csEnabled: homeConfig.csEnabled
  })

const resetForm = () => {
  formData.id = undefined
  formData.shopCode = undefined
  formData.miniProgramPath = undefined
  formData.name = ''
  formData.logoUrl = ''
  formData.address = ''
  formData.latitude = undefined
  formData.longitude = undefined
  parseConfigJson()
  formRef.value?.resetFields()
}

const openForm = async (type: 'create' | 'update', id?: number) => {
  if (type === 'create' && !queryParams.merchantId) {
    message.warning('请先选择商户')
    return
  }
  formType.value = type
  formVisible.value = true
  resetForm()
  if (type === 'update' && id) {
    formLoading.value = true
    try {
      const data = await ShopApi.getShop(id)
      Object.assign(formData, data)
      if (!formData.logoUrl) formData.logoUrl = ''
      parseConfigJson(data.configJson)
    } finally {
      formLoading.value = false
    }
  }
}

const submitForm = async () => {
  await formRef.value?.validate()
  formLoading.value = true
  try {
    const payload = {
      name: formData.name,
      logoUrl: formData.logoUrl,
      address: formData.address,
      latitude: formData.latitude,
      longitude: formData.longitude,
      configJson: buildConfigJson()
    }
    if (formType.value === 'create') {
      await ShopApi.createShop({
        ...payload,
        merchantId: queryParams.merchantId!
      })
      message.success('创建成功')
    } else {
      await ShopApi.updateShop({ id: formData.id, ...payload })
      message.success('保存成功')
    }
    formVisible.value = false
    await getList()
  } finally {
    formLoading.value = false
  }
}

const handleOpen = async (row: ShopApi.ShopVO) => {
  if (!row.id) return
  try {
    await ElMessageBox.confirm('确认开业？需商户已配置微信商户号，且本店至少上架 1 个房间。', '开业确认')
  } catch {
    return
  }
  const result = await ShopApi.openShop({ id: row.id })
  message.success(`开业成功：code=${result.shopCode || row.shopCode}`)
  await getList()
}

const handleClose = async (row: ShopApi.ShopVO) => {
  if (!row.id) return
  try {
    await ElMessageBox.confirm('确认歇业？歇业后 C 端主页将不可用。', '歇业确认', { type: 'warning' })
  } catch {
    return
  }
  await ShopApi.closeShop({ id: row.id })
  message.success('已歇业')
  await getList()
}

onMounted(async () => {
  await loadMerchants()
  const q = route.query.merchantId
  if (q) {
    queryParams.merchantId = Number(q)
  } else if (merchantOptions.value.length === 1) {
    queryParams.merchantId = merchantOptions.value[0].id
  }
  await getList()
})
</script>
