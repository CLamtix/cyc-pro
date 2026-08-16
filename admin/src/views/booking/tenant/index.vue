<template>
  <!-- 企业管理：资料维护、开业/歇业 -->
  <ContentWrap>
    <el-form
      ref="formRef"
      v-loading="loading"
      :model="form"
      :rules="rules"
      label-width="120px"
      class="max-w-720px"
    >
      <el-form-item label="开业状态">
        <el-tag :type="statusTagType">{{ statusLabel }}</el-tag>
        <span v-if="form.tenantCode" class="ml-12px text-gray-500">
          code：{{ form.tenantCode }}
        </span>
      </el-form-item>
      <el-form-item v-if="miniProgramPath" label="门店码">
        <div class="flex items-start gap-16px">
          <Qrcode :text="miniProgramPath" :width="132" tag="img" />
          <div>
            <div class="mb-8px break-all">{{ miniProgramPath }}</div>
            <el-button size="small" @click="copyPath">复制路径</el-button>
            <div class="mt-8px text-13px text-gray-400">
              将此 path 做成微信小程序码，用户扫码进入企业主页
            </div>
          </div>
        </div>
      </el-form-item>
      <el-form-item label="企业名称">
        <el-input v-model="form.name" disabled />
      </el-form-item>
      <el-form-item label="展示简称" prop="shortName">
        <el-input v-model="form.shortName" maxlength="32" />
      </el-form-item>
      <el-form-item label="业态" prop="category">
        <el-select v-model="form.category" clearable placeholder="请选择业态" class="!w-240px">
          <el-option label="自习室" value="STUDY" />
          <el-option label="棋牌" value="CHESS" />
          <el-option label="台球" value="BILLIARD" />
          <el-option label="会议室" value="MEETING" />
        </el-select>
      </el-form-item>
      <el-form-item label="Logo" prop="logoUrl">
        <UploadImg v-model="form.logoUrl" height="96px" width="96px" :directory="RESERVATION_TEMP_DIRECTORY" />
      </el-form-item>
      <el-form-item label="地址" prop="address">
        <el-input v-model="form.address" maxlength="256" />
      </el-form-item>
      <el-form-item label="纬度">
        <el-input-number v-model="form.latitude" :controls="false" class="!w-240px" />
      </el-form-item>
      <el-form-item label="经度">
        <el-input-number v-model="form.longitude" :controls="false" class="!w-240px" />
      </el-form-item>
      <el-form-item label="微信商户号" prop="wxMchId">
        <el-input v-model="form.wxMchId" maxlength="32" placeholder="开业前需配置" />
      </el-form-item>
      <el-form-item label="联系人">
        <el-input v-model="form.contactName" disabled />
      </el-form-item>
      <el-form-item label="联系手机">
        <el-input v-model="form.contactMobile" disabled />
      </el-form-item>
      <el-form-item label="主页公告">
        <el-input v-model="homeConfig.notice" type="textarea" :rows="2" />
      </el-form-item>
      <el-form-item label="营业时间">
        <el-input v-model="homeConfig.businessHours" placeholder="09:00-22:00" />
      </el-form-item>
      <el-form-item label="主题色">
        <el-input v-model="homeConfig.themeColor" placeholder="#1F6FEB" class="!w-240px" />
      </el-form-item>
      <el-form-item label="客服开关">
        <el-switch v-model="homeConfig.csEnabled" />
      </el-form-item>
      <el-form-item label="Banner">
        <UploadImgs v-model="homeConfig.banners" :limit="6" :directory="RESERVATION_TEMP_DIRECTORY" />
      </el-form-item>
      <el-form-item>
        <el-button
          type="primary"
          :loading="saving"
          v-hasPermi="['booking:merchant-tenant:update']"
          @click="handleSave"
        >
          保存资料
        </el-button>
        <el-button
          type="success"
          :disabled="form.bookingStatus === 'OPEN'"
          :loading="opening"
          v-hasPermi="['booking:merchant-tenant:open']"
          @click="handleOpen"
        >
          开业
        </el-button>
        <el-button
          type="warning"
          :disabled="form.bookingStatus !== 'OPEN'"
          :loading="closing"
          v-hasPermi="['booking:merchant-tenant:close']"
          @click="handleClose"
        >
          歇业
        </el-button>
      </el-form-item>
      <el-alert
        v-if="openResult"
        class="mt-12px"
        type="success"
        :closable="false"
        :title="`开业成功：code=${openResult.tenantCode}，路径 ${openResult.miniProgramPath}`"
      />
    </el-form>
  </ContentWrap>
</template>

<script lang="ts" setup>
/**
 * 企业管理：资料维护、开业/歇业
 */
import { reactive, ref, computed, onMounted } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { useClipboard } from '@vueuse/core'
import { Qrcode } from '@/components/Qrcode'
import {
  getMerchantTenant,
  updateMerchantTenantProfile,
  openMerchantTenant,
  closeMerchantTenant,
  type MerchantTenantVO,
  type MerchantTenantOpenVO
} from '@/api/booking/tenant'
import { RESERVATION_TEMP_DIRECTORY } from '@/utils/reservationFile'

defineOptions({ name: 'BookingMerchantTenant' })

const loading = ref(false)
const saving = ref(false)
const opening = ref(false)
const closing = ref(false)
const formRef = ref<FormInstance>()
const form = reactive<MerchantTenantVO>({})
const homeConfig = reactive({
  banners: [] as string[],
  notice: '',
  themeColor: '#1F6FEB',
  businessHours: '',
  csEnabled: false
})
const openResult = ref<MerchantTenantOpenVO | null>(null)
const { copy } = useClipboard({ legacy: true })

const miniProgramPath = computed(() => {
  if (form.miniProgramPath) return form.miniProgramPath
  if (form.tenantCode) return `pages/tenant/home?code=${form.tenantCode}`
  return ''
})

const rules: FormRules = {
  shortName: [{ required: true, message: '请输入展示简称', trigger: 'blur' }]
}

const statusLabel = computed(() => {
  const map: Record<string, string> = {
    DRAFT: '未开业',
    OPEN: '已开业',
    CLOSED: '已歇业'
  }
  return map[form.bookingStatus || 'DRAFT'] || form.bookingStatus || '未开业'
})

const statusTagType = computed(() => {
  if (form.bookingStatus === 'OPEN') return 'success'
  if (form.bookingStatus === 'CLOSED') return 'warning'
  return 'info'
})

/** 复制小程序主页路径 */
const copyPath = async () => {
  if (!miniProgramPath.value) return
  await copy(miniProgramPath.value)
  ElMessage.success('已复制小程序路径')
}

/** 加载企业资料 */
const load = async () => {
  loading.value = true
  try {
    const data = await getMerchantTenant()
    Object.assign(form, data || {})
    if (!form.logoUrl) {
      form.logoUrl = ''
    }
    parseConfigJson(data?.configJson)
  } finally {
    loading.value = false
  }
}

/** 解析 configJson */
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
    // ignore invalid json
  }
}

/** 组装 configJson */
const buildConfigJson = () => {
  return JSON.stringify({
    banners: (homeConfig.banners || []).filter(Boolean),
    notice: homeConfig.notice,
    themeColor: homeConfig.themeColor,
    businessHours: homeConfig.businessHours,
    csEnabled: homeConfig.csEnabled
  })
}

/** 保存资料 */
const handleSave = async () => {
  await formRef.value?.validate()
  saving.value = true
  try {
    await updateMerchantTenantProfile({
      shortName: form.shortName,
      logoUrl: form.logoUrl,
      category: form.category,
      address: form.address,
      latitude: form.latitude,
      longitude: form.longitude,
      wxMchId: form.wxMchId,
      configJson: buildConfigJson()
    })
    ElMessage.success('保存成功')
    await load()
  } finally {
    saving.value = false
  }
}

/** 开业 */
const handleOpen = async () => {
  try {
    await ElMessageBox.confirm('确认开业？需已配置商户号且至少上架 1 个房间。', '开业确认')
  } catch {
    return
  }
  opening.value = true
  try {
    // 1. 调开业接口（失败时 axios 展示 20004 缺项文案）
    openResult.value = await openMerchantTenant()
    ElMessage.success('开业成功')
    await load()
  } catch {
    // 缺项已由拦截器提示
  } finally {
    opening.value = false
  }
}

/** 歇业 */
const handleClose = async () => {
  try {
    await ElMessageBox.confirm('确认歇业？歇业后 C 端主页将不可用。', '歇业确认', {
      type: 'warning'
    })
  } catch {
    return
  }
  closing.value = true
  try {
    await closeMerchantTenant()
    ElMessage.success('已歇业')
    openResult.value = null
    await load()
  } catch {
    // 拦截器已提示
  } finally {
    closing.value = false
  }
}

onMounted(load)
</script>
