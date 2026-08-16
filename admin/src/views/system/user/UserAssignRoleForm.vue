<template>
  <Dialog v-model="dialogVisible" title="分配角色">
    <el-alert
      class="mb-12px"
      type="warning"
      :closable="false"
      title="每个租户只能有一名租户管理员。赋商户管理员须已绑定商户；赋店长须已绑定商户+店铺（请先在用户编辑中保存绑定）。"
    />
    <el-form ref="formRef" v-loading="formLoading" :model="formData" label-width="100px">
      <el-form-item label="用户名称">
        <el-input v-model="formData.username" :disabled="true" />
      </el-form-item>
      <el-form-item label="用户昵称">
        <el-input v-model="formData.nickname" :disabled="true" />
      </el-form-item>
      <el-form-item label="当前绑定">
        <span>
          商户 {{ formData.merchantId || '-' }} / 店铺 {{ formData.shopId || '-' }}
        </span>
      </el-form-item>
      <el-form-item label="角色">
        <el-select v-model="formData.roleIds" multiple placeholder="请选择角色" class="!w-100%">
          <el-option
            v-for="item in roleList"
            :key="item.id"
            :label="`${item.name} (${item.code})`"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button :disabled="formLoading" type="primary" @click="submitForm">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script lang="ts" setup>
import * as PermissionApi from '@/api/system/permission'
import * as UserApi from '@/api/system/user'
import * as RoleApi from '@/api/system/role'

defineOptions({ name: 'SystemUserAssignRoleForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const formLoading = ref(false)
const formData = ref({
  id: -1,
  nickname: '',
  username: '',
  roleIds: [] as number[],
  merchantId: undefined as number | undefined,
  shopId: undefined as number | undefined
})
const formRef = ref()
const roleList = ref([] as RoleApi.RoleVO[])

const open = async (row: UserApi.UserVO) => {
  dialogVisible.value = true
  resetForm()
  formData.value.id = row.id
  formData.value.username = row.username
  formData.value.nickname = row.nickname
  formData.value.merchantId = row.merchantId
  formData.value.shopId = row.shopId
  formLoading.value = true
  try {
    // 拉最新用户绑定 + 已有角色
    const user = await UserApi.getUser(row.id)
    formData.value.merchantId = user.merchantId
    formData.value.shopId = user.shopId
    formData.value.roleIds = await PermissionApi.getUserRoleList(row.id)
  } finally {
    formLoading.value = false
  }
  roleList.value = await RoleApi.getSimpleRoleList()
}
defineExpose({ open })

const emit = defineEmits(['success'])
const submitForm = async () => {
  if (!formRef) return
  const valid = await formRef.value.validate()
  if (!valid) return
  const selected = roleList.value.filter((r) => formData.value.roleIds.includes(r.id))
  const needMerchant = selected.some((r) => r.code === 'merchant_admin' || r.code === 'shop_manager')
  const needShop = selected.some((r) => r.code === 'shop_manager')
  if (needMerchant && !formData.value.merchantId) {
    message.warning('请先编辑用户绑定商户，再分配商户管理员/店长角色')
    return
  }
  if (needShop && !formData.value.shopId) {
    message.warning('请先编辑用户绑定店铺，再分配店长角色')
    return
  }
  formLoading.value = true
  try {
    await PermissionApi.assignUserRole({
      userId: formData.value.id,
      roleIds: formData.value.roleIds
    })
    message.success(t('common.updateSuccess'))
    dialogVisible.value = false
    emit('success', true)
  } finally {
    formLoading.value = false
  }
}

const resetForm = () => {
  formData.value = {
    id: -1,
    nickname: '',
    username: '',
    roleIds: [],
    merchantId: undefined,
    shopId: undefined
  }
  formRef.value?.resetFields()
}
</script>
