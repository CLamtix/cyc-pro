<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle" width="920px">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="100px"
    >
      <el-form-item v-if="formType === 'create'" label="所属店铺" prop="shopId">
        <el-select
          v-model="formData.shopId"
          filterable
          placeholder="请选择店铺"
          class="!w-100%"
        >
          <el-option
            v-for="s in shopOptions"
            :key="s.id"
            :label="`${s.name || '-'} (${s.shopCode || s.id})`"
            :value="s.id!"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="名称" prop="name">
        <el-input v-model="formData.name" maxlength="64" show-word-limit />
      </el-form-item>
      <el-form-item label="描述" prop="description">
        <el-input v-model="formData.description" type="textarea" :rows="2" />
      </el-form-item>
      <el-form-item label="容纳人数" prop="capacity">
        <el-input-number v-model="formData.capacity" :min="1" :max="999" class="!w-200px" />
      </el-form-item>
      <el-form-item label="面积㎡" prop="areaSqm">
        <el-input-number v-model="formData.areaSqm" :min="0" :precision="2" class="!w-200px" />
      </el-form-item>
      <el-form-item label="排序" prop="sortNo">
        <el-input-number v-model="formData.sortNo" :min="0" class="!w-200px" />
      </el-form-item>
      <el-form-item label="标签" prop="tagsText">
        <el-input v-model="tagsText" placeholder="逗号分隔，如：空调,白板" />
      </el-form-item>
      <el-form-item label="封面" prop="coverUrl">
        <UploadImg v-model="formData.coverUrl" height="96px" width="96px" :directory="RESERVATION_TEMP_DIRECTORY" />
      </el-form-item>
      <el-form-item label="相册" prop="imageUrls">
        <UploadImgs v-model="formData.imageUrls" :limit="9" :directory="RESERVATION_TEMP_DIRECTORY" />
      </el-form-item>
      <el-form-item label="价格规则">
        <el-button size="small" @click="addRule">添加规则</el-button>
        <el-table :data="formData.priceRules" class="mt-8px" size="small">
          <el-table-column label="类型" width="110">
            <template #default="scope">
              <el-select v-model="scope.row.ruleType" class="!w-100px">
                <el-option label="小时" value="HOURLY" />
                <el-option label="时段" value="SLOT" />
                <el-option label="套餐" value="PACKAGE" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="适用日" width="110">
            <template #default="scope">
              <el-select v-model="scope.row.dayType" class="!w-100px">
                <el-option label="全部" value="ALL" />
                <el-option label="工作日" value="WEEKDAY" />
                <el-option label="周末" value="WEEKEND" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="开始" width="120">
            <template #default="scope">
              <el-time-picker
                v-model="scope.row.startTime"
                value-format="HH:mm:ss"
                format="HH:mm"
                placeholder="可选"
                class="!w-110px"
              />
            </template>
          </el-table-column>
          <el-table-column label="结束" width="120">
            <template #default="scope">
              <el-time-picker
                v-model="scope.row.endTime"
                value-format="HH:mm:ss"
                format="HH:mm"
                placeholder="可选"
                class="!w-110px"
              />
            </template>
          </el-table-column>
          <el-table-column label="时长分" width="90">
            <template #default="scope">
              <el-input-number
                v-model="scope.row.durationMinutes"
                :min="1"
                :controls="false"
                class="!w-80px"
              />
            </template>
          </el-table-column>
          <el-table-column label="价格(分)" width="100">
            <template #default="scope">
              <el-input-number
                v-model="scope.row.priceFen"
                :min="0"
                :controls="false"
                class="!w-90px"
              />
            </template>
          </el-table-column>
          <el-table-column label="会员价" width="100">
            <template #default="scope">
              <el-input-number
                v-model="scope.row.memberPriceFen"
                :min="0"
                :controls="false"
                class="!w-90px"
              />
            </template>
          </el-table-column>
          <el-table-column label="押金" width="90">
            <template #default="scope">
              <el-input-number
                v-model="scope.row.depositFen"
                :min="0"
                :controls="false"
                class="!w-80px"
              />
            </template>
          </el-table-column>
          <el-table-column label="" width="60">
            <template #default="scope">
              <el-button link type="danger" @click="removeRule(scope.$index)">删</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button :disabled="formLoading" type="primary" @click="submitForm">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
/**
 * 房间新建 / 编辑：基础信息、相册、价格规则
 */
import * as RoomApi from '@/api/booking/room'
import * as MerchantApi from '@/api/booking/merchant'
import * as ShopApi from '@/api/booking/shop'
import { RESERVATION_TEMP_DIRECTORY } from '@/utils/reservationFile'

defineOptions({ name: 'BookingMerchantRoomForm' })

const message = useMessage()
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formRef = ref()
const tagsText = ref('')
const shopOptions = ref<ShopApi.ShopVO[]>([])

const emptyRule = (): RoomApi.MerchantRoomPriceRuleVO => ({
  ruleType: 'HOURLY',
  dayType: 'ALL',
  durationMinutes: 60,
  priceFen: 0,
  memberPriceFen: undefined,
  depositFen: 0,
  priority: 0,
  status: 'ENABLE'
})

const formData = ref<RoomApi.MerchantRoomVO>({
  shopId: undefined,
  name: '',
  description: '',
  coverUrl: '',
  imageUrls: [],
  capacity: 1,
  areaSqm: undefined,
  sortNo: 0,
  priceRules: [emptyRule()]
})

const formRules = {
  shopId: [{ required: true, message: '请选择所属店铺', trigger: 'change' }],
  name: [{ required: true, message: '请输入房间名称', trigger: 'blur' }]
}

const loadShopOptions = async () => {
  shopOptions.value = []
  try {
    const merchants = await MerchantApi.getMerchantPage({ pageNo: 1, pageSize: 100 })
    const shops: ShopApi.ShopVO[] = []
    for (const m of merchants.list || []) {
      if (!m.id) continue
      const page = await ShopApi.getShopPage({ pageNo: 1, pageSize: 100, merchantId: m.id })
      shops.push(...(page.list || []))
    }
    shopOptions.value = shops
  } catch {
    shopOptions.value = []
  }
}

const splitLines = (text: string) =>
  text
    .split(/[\n,]/)
    .map((s) => s.trim())
    .filter(Boolean)

const addRule = () => {
  formData.value.priceRules = [...(formData.value.priceRules || []), emptyRule()]
}

const removeRule = (index: number) => {
  const rules = [...(formData.value.priceRules || [])]
  rules.splice(index, 1)
  formData.value.priceRules = rules
}

const resetForm = () => {
  formData.value = {
    shopId: undefined,
    name: '',
    description: '',
    coverUrl: '',
    imageUrls: [],
    capacity: 1,
    areaSqm: undefined,
    sortNo: 0,
    priceRules: [emptyRule()]
  }
  tagsText.value = ''
  formRef.value?.resetFields()
}

const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = type === 'create' ? '新建房间' : '编辑房间'
  formType.value = type
  resetForm()
  if (type === 'create') {
    await loadShopOptions()
  }
  if (id) {
    formLoading.value = true
    try {
      const data = await RoomApi.getMerchantRoom(id)
      formData.value = {
        ...data,
        coverUrl: data.coverUrl || '',
        imageUrls: data.imageUrls || [],
        priceRules: data.priceRules?.length ? data.priceRules : [emptyRule()]
      }
      tagsText.value = (data.tags || []).join(',')
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open })

const emit = defineEmits(['success'])

const submitForm = async () => {
  const valid = await formRef.value?.validate()
  if (!valid) return
  formLoading.value = true
  try {
    // 1. 组装标签、相册、价格规则
    const tags = splitLines(tagsText.value.replace(/，/g, ','))
    const imageUrls = (formData.value.imageUrls || []).filter(Boolean)
    const priceRules = (formData.value.priceRules || []).map((r, idx) => ({
      ...r,
      priority: r.priority ?? idx,
      status: r.status || 'ENABLE'
    }))
    if (formType.value === 'create') {
      // 2. 新建（草稿，含相册与价格）
      await RoomApi.createMerchantRoom({
        shopId: formData.value.shopId,
        name: formData.value.name,
        description: formData.value.description,
        coverUrl: formData.value.coverUrl,
        capacity: formData.value.capacity,
        areaSqm: formData.value.areaSqm,
        sortNo: formData.value.sortNo,
        tags,
        imageUrls,
        priceRules
      })
      message.success('创建成功')
    } else {
      // 3. 更新基础信息 + 相册 + 价格规则
      const id = formData.value.id!
      await RoomApi.updateMerchantRoom({
        id,
        name: formData.value.name,
        description: formData.value.description,
        coverUrl: formData.value.coverUrl,
        capacity: formData.value.capacity,
        areaSqm: formData.value.areaSqm,
        sortNo: formData.value.sortNo,
        tags
      })
      await RoomApi.updateMerchantRoomImages(id, imageUrls)
      if (priceRules.length) {
        await RoomApi.updateMerchantRoomPriceRules(id, priceRules)
      }
      message.success('更新成功')
    }
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}
</script>
