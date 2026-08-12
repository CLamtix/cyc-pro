<template>
  <!-- 企业管理：积分人工调账（会员列表见 09 批） -->
  <ContentWrap>
    <el-alert
      class="mb-16px"
      type="info"
      :closable="false"
      title="按 C 端用户编号调账，正数为增加、负数为扣减；将写入积分流水。"
    />
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
      class="max-w-520px"
    >
      <el-form-item label="用户编号" prop="userId">
        <el-input-number
          v-model="form.userId"
          :controls="false"
          :min="1"
          class="!w-240px"
          placeholder="C 端 userId"
        />
      </el-form-item>
      <el-form-item label="变动积分" prop="changeAmount">
        <el-input-number
          v-model="form.changeAmount"
          :controls="false"
          class="!w-240px"
          placeholder="正加负减"
        />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="form.remark" maxlength="256" show-word-limit />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="saving" @click="handleSubmit">确认调账</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>
</template>

<script lang="ts" setup>
/**
 * 企业管理：积分人工调账
 */
import { reactive, ref } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { adjustMerchantPoints } from '@/api/booking/point'

defineOptions({ name: 'BookingMerchantPoint' })

const message = useMessage()
const formRef = ref<FormInstance>()
const saving = ref(false)
const form = reactive({
  userId: undefined as number | undefined,
  changeAmount: undefined as number | undefined,
  remark: ''
})
const rules = reactive<FormRules>({
  userId: [{ required: true, message: '请输入用户编号', trigger: 'blur' }],
  changeAmount: [{ required: true, message: '请输入变动积分', trigger: 'blur' }]
})

const handleSubmit = async () => {
  await formRef.value?.validate()
  if (!form.changeAmount) {
    message.warning('调账数量不能为 0')
    return
  }
  saving.value = true
  try {
    await adjustMerchantPoints({
      userId: form.userId!,
      changeAmount: form.changeAmount!,
      remark: form.remark || undefined
    })
    message.success('调账成功')
    form.changeAmount = undefined
    form.remark = ''
  } finally {
    saving.value = false
  }
}
</script>
