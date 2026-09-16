<template>
  <Dialog v-model="dialogVisible" title="数据权限" width="800">
    <el-form ref="formRef" v-loading="formLoading" :model="formData" label-width="80px">
      <el-form-item label="角色名称">
        <el-tag>{{ formData.name }}</el-tag>
      </el-form-item>
      <el-form-item label="角色标识">
        <el-tag>{{ formData.code }}</el-tag>
      </el-form-item>
      <el-form-item label="权限范围">
        <el-select v-model="formData.dataScope">
          <el-option :value="SystemDataScopeEnum.ALL" label="全部数据权限" />
          <el-option :value="SystemDataScopeEnum.DEPT_SELF" label="仅本人数据权限" />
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
import { SystemDataScopeEnum } from '@/utils/constants'
import * as RoleApi from '@/api/system/role'
import * as PermissionApi from '@/api/system/permission'

defineOptions({ name: 'SystemRoleDataPermissionForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const formLoading = ref(false)
const formData = reactive({
  id: undefined as number | undefined,
  name: '',
  code: '',
  dataScope: undefined as number | undefined
})
const formRef = ref()

const open = async (row: RoleApi.RoleVO) => {
  dialogVisible.value = true
  resetForm()
  formData.id = row.id
  formData.name = row.name
  formData.code = row.code
  formData.dataScope =
    row.dataScope === SystemDataScopeEnum.ALL
      ? SystemDataScopeEnum.ALL
      : SystemDataScopeEnum.DEPT_SELF
}
defineExpose({ open })

const emit = defineEmits(['success'])
const submitForm = async () => {
  formLoading.value = true
  try {
    await PermissionApi.assignRoleDataScope({
      roleId: formData.id!,
      dataScope: formData.dataScope!,
      dataScopeDeptIds: []
    })
    message.success(t('common.updateSuccess'))
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

const resetForm = () => {
  Object.assign(formData, {
    id: undefined,
    name: '',
    code: '',
    dataScope: undefined
  })
  formRef.value?.resetFields()
}
</script>
