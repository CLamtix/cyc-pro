<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="100px"
    >
      <el-row>
        <el-col :span="12">
          <el-form-item label="用户昵称" prop="nickname">
            <el-input v-model="formData.nickname" placeholder="请输入用户昵称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="归属部门" prop="deptId">
            <el-tree-select
              v-model="formData.deptId"
              :data="deptList"
              :props="defaultProps"
              check-strictly
              node-key="id"
              placeholder="请选择归属部门"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="手机号码" prop="mobile">
            <el-input v-model="formData.mobile" maxlength="11" placeholder="请输入手机号码" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="formData.email" maxlength="50" placeholder="请输入邮箱" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item v-if="formData.id === undefined" label="用户名称" prop="username">
            <el-input v-model="formData.username" placeholder="请输入用户名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item v-if="formData.id === undefined" label="用户密码" prop="password">
            <el-input
              v-model="formData.password"
              placeholder="请输入用户密码"
              show-password
              type="password"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="用户性别">
            <el-select v-model="formData.sex" placeholder="请选择">
              <el-option
                v-for="dict in getIntDictOptions(DICT_TYPE.SYSTEM_USER_SEX)"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="绑定商户" prop="merchantId">
            <el-select
              v-model="formData.merchantId"
              clearable
              filterable
              placeholder="商户管理员/店长必填"
              class="!w-100%"
              @change="onMerchantChange"
            >
              <el-option
                v-for="m in merchantOptions"
                :key="m.id"
                :label="`${m.shortName || '-'} (${m.merchantCode || m.id})`"
                :value="m.id!"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="绑定店铺" prop="shopId">
            <el-select
              v-model="formData.shopId"
              clearable
              filterable
              placeholder="店长必填"
              :disabled="!formData.merchantId"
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
        </el-col>
      </el-row>
      <el-alert
        class="mb-12px"
        type="info"
        :closable="false"
        title="每个租户仅允许一名租户管理员。赋 merchant_admin 须绑商户；赋 shop_manager 须绑商户+店铺。先保存绑定再「分配角色」。"
      />
      <el-row>
        <el-col :span="24">
          <el-form-item label="备注">
            <el-input v-model="formData.remark" placeholder="请输入内容" type="textarea" />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <el-button :disabled="formLoading" type="primary" @click="submitForm">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script lang="ts" setup>
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { CommonStatusEnum } from '@/utils/constants'
import { defaultProps, handleTree } from '@/utils/tree'
import * as DeptApi from '@/api/system/dept'
import * as UserApi from '@/api/system/user'
import * as MerchantApi from '@/api/booking/merchant'
import * as ShopApi from '@/api/booking/shop'
import { FormRules } from 'element-plus'

defineOptions({ name: 'SystemUserForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formData = ref({
  nickname: '',
  deptId: '',
  mobile: '',
  email: '',
  id: undefined as number | undefined,
  username: '',
  password: '',
  sex: undefined as number | undefined,
  remark: '',
  status: CommonStatusEnum.ENABLE,
  roleIds: [] as number[],
  merchantId: undefined as number | undefined,
  shopId: undefined as number | undefined
})
const formRules = reactive<FormRules>({
  username: [{ required: true, message: '用户名称不能为空', trigger: 'blur' }],
  nickname: [{ required: true, message: '用户昵称不能为空', trigger: 'blur' }],
  password: [{ required: true, message: '用户密码不能为空', trigger: 'blur' }],
  email: [
    {
      type: 'email',
      message: '请输入正确的邮箱地址',
      trigger: ['blur', 'change']
    }
  ],
  mobile: [
    {
      pattern: /^1[3-9]\d{9}$/,
      message: '请输入正确的手机号码',
      trigger: 'blur'
    }
  ]
})
const formRef = ref()
const deptList = ref<Tree[]>([])
const merchantOptions = ref<MerchantApi.MerchantVO[]>([])
const shopOptions = ref<ShopApi.ShopVO[]>([])

const loadMerchants = async () => {
  try {
    const data = await MerchantApi.getMerchantPage({ pageNo: 1, pageSize: 100 })
    merchantOptions.value = data.list || []
  } catch {
    merchantOptions.value = []
  }
}

const loadShops = async (merchantId?: number) => {
  shopOptions.value = []
  if (!merchantId) return
  try {
    const data = await ShopApi.getShopPage({ pageNo: 1, pageSize: 100, merchantId })
    shopOptions.value = data.list || []
  } catch {
    shopOptions.value = []
  }
}

const onMerchantChange = async () => {
  formData.value.shopId = undefined
  await loadShops(formData.value.merchantId)
}

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()
  await loadMerchants()
  if (id) {
    formLoading.value = true
    try {
      formData.value = {
        ...(await UserApi.getUser(id)),
        roleIds: formData.value.roleIds || []
      } as any
      await loadShops(formData.value.merchantId)
    } finally {
      formLoading.value = false
    }
  }
  deptList.value = handleTree(await DeptApi.getSimpleDeptList())
}
defineExpose({ open })

const emit = defineEmits(['success'])
const submitForm = async () => {
  if (!formRef) return
  const valid = await formRef.value.validate()
  if (!valid) return
  formLoading.value = true
  try {
    const data = formData.value as unknown as UserApi.UserVO
    if (formType.value === 'create') {
      await UserApi.createUser(data)
      message.success(t('common.createSuccess'))
    } else {
      await UserApi.updateUser(data)
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

const resetForm = () => {
  formData.value = {
    nickname: '',
    deptId: '',
    mobile: '',
    email: '',
    id: undefined,
    username: '',
    password: '',
    sex: undefined,
    remark: '',
    status: CommonStatusEnum.ENABLE,
    roleIds: [],
    merchantId: undefined,
    shopId: undefined
  }
  shopOptions.value = []
  formRef.value?.resetFields()
}
</script>
