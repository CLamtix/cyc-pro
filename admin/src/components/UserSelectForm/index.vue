<template>
  <Dialog v-model="dialogVisible" title="人员选择" width="800">
    <el-row class="gap2" v-loading="formLoading">
      <el-col :span="24">
        <el-transfer
          v-model="selectedUserIdList"
          :titles="['未选', '已选']"
          filterable
          filter-placeholder="搜索成员"
          :data="transferUserList"
          :props="{ label: 'nickname', key: 'id' }"
        />
      </el-col>
    </el-row>
    <template #footer>
      <el-button
        :disabled="formLoading || !selectedUserIdList?.length"
        type="primary"
        @click="submitForm"
      >
        确 定
      </el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script lang="ts" setup>
import * as UserApi from '@/api/system/user'

defineOptions({ name: 'UserSelectForm' })
const emit = defineEmits<{
  confirm: [id: any, userList: any[]]
}>()
const { t } = useI18n()
const message = useMessage()
const userList = ref<UserApi.UserVO[]>([])
const selectedUserIdList: any = ref([])
const dialogVisible = ref(false)
const formLoading = ref(false)
const activityId = ref()

const transferUserList = computed(() => userList.value)

const open = async (id: number, selectedList?: any[]) => {
  activityId.value = id
  resetForm()
  userList.value = await UserApi.getSimpleUserList()
  selectedUserIdList.value = selectedList?.map((item: any) => item.id) || []
  dialogVisible.value = true
}

const submitForm = async () => {
  try {
    message.success(t('common.updateSuccess'))
    dialogVisible.value = false
    const emitUserList = userList.value.filter((user: any) =>
      selectedUserIdList.value.includes(user.id)
    )
    emit('confirm', activityId.value, emitUserList)
  } finally {
  }
}

const resetForm = () => {
  userList.value = []
  selectedUserIdList.value = []
}

defineExpose({ open })
</script>

<style lang="scss" scoped>
:deep() {
  .el-transfer {
    display: flex;
  }

  .el-transfer__buttons {
    display: flex !important;
    flex-direction: column-reverse;
    justify-content: center;
    gap: 20px;

    .el-transfer__button:nth-child(2) {
      margin: 0;
    }
  }
}
</style>
