<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle" width="720px">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="100px"
    >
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
      <el-form-item label="封面 URL" prop="coverUrl">
        <el-input v-model="formData.coverUrl" placeholder="https://..." />
      </el-form-item>
      <el-form-item label="相册 URL" prop="imagesText">
        <el-input
          v-model="imagesText"
          type="textarea"
          :rows="3"
          placeholder="每行一个图片 URL"
        />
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

defineOptions({ name: 'BookingMerchantRoomForm' })

const message = useMessage()
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formRef = ref()
const tagsText = ref('')
const imagesText = ref('')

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
  name: '',
  description: '',
  coverUrl: '',
  capacity: 1,
  areaSqm: undefined,
  sortNo: 0,
  priceRules: [emptyRule()]
})

const formRules = {
  name: [{ required: true, message: '请输入房间名称', trigger: 'blur' }]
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
    name: '',
    description: '',
    coverUrl: '',
    capacity: 1,
    areaSqm: undefined,
    sortNo: 0,
    priceRules: [emptyRule()]
  }
  tagsText.value = ''
  imagesText.value = ''
  formRef.value?.resetFields()
}

const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = type === 'create' ? '新建房间' : '编辑房间'
  formType.value = type
  resetForm()
  if (id) {
    formLoading.value = true
    try {
      const data = await RoomApi.getMerchantRoom(id)
      formData.value = {
        ...data,
        priceRules: data.priceRules?.length ? data.priceRules : [emptyRule()]
      }
      tagsText.value = (data.tags || []).join(',')
      imagesText.value = (data.imageUrls || []).join('\n')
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
    const tags = splitLines(tagsText.value.replace(/，/g, ','))
    const imageUrls = splitLines(imagesText.value)
    const priceRules = (formData.value.priceRules || []).map((r, idx) => ({
      ...r,
      priority: r.priority ?? idx,
      status: r.status || 'ENABLE'
    }))
    if (formType.value === 'create') {
      await RoomApi.createMerchantRoom({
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
