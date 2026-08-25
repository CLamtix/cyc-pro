<template>
  <!-- 运营：手动触发定时任务（仅系统租户 super_admin） -->
  <ContentWrap>
    <el-alert
      class="mb-12px"
      type="info"
      :closable="false"
      title="定时任务仅在生产环境自动执行。本页可在任意环境手动触发，便于联调与运维。"
    />
    <el-form class="-mb-15px" :inline="true" label-width="88px">
      <el-form-item label="任务类型">
        <el-select
          v-model="selectedJobType"
          placeholder="请选择任务"
          clearable
          filterable
          class="!w-320px"
        >
          <el-option
            v-for="item in jobTypes"
            :key="item.type"
            :label="item.name"
            :value="item.type"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button
          type="primary"
          :loading="triggerLoading"
          :disabled="!selectedJobType"
          v-hasPermi="['infra:scheduled-job:trigger']"
          @click="handleTrigger"
        >
          <Icon icon="ep:video-play" class="mr-5px" />
          立即执行
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>
</template>

<script setup lang="ts">
import { ElMessageBox } from 'element-plus'
import {
  getScheduledJobTypes,
  triggerScheduledJob,
  type ScheduledJobTypeVO
} from '@/api/infra/scheduledJob'

defineOptions({ name: 'BookingOpsScheduledJob' })

const message = useMessage()

const jobTypes = ref<ScheduledJobTypeVO[]>([])
const selectedJobType = ref<string>()
const triggerLoading = ref(false)

/** 加载任务类型 */
const loadJobTypes = async () => {
  jobTypes.value = await getScheduledJobTypes()
}

/** 手动触发 */
const handleTrigger = async () => {
  if (!selectedJobType.value) {
    return
  }
  const job = jobTypes.value.find((item) => item.type === selectedJobType.value)
  const jobName = job?.name || selectedJobType.value
  try {
    await ElMessageBox.confirm(`确认立即执行「${jobName}」？任务可能耗时较长。`, '手动触发', {
      type: 'warning'
    })
  } catch {
    return
  }
  triggerLoading.value = true
  try {
    await triggerScheduledJob({ jobType: selectedJobType.value })
    message.success('执行完成')
  } finally {
    triggerLoading.value = false
  }
}

onMounted(() => {
  loadJobTypes()
})
</script>
