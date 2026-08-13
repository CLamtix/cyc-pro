<template>
  <!-- 企业管理：会员列表、积分调账 -->
  <ContentWrap>
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="68px"
    >
      <el-form-item label="用户" prop="userId">
        <el-input
          v-model="queryParams.userId"
          placeholder="C 端 userId"
          clearable
          class="!w-180px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="手机" prop="mobile">
        <el-input
          v-model="queryParams.mobile"
          placeholder="订单联系手机"
          clearable
          class="!w-160px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部" clearable class="!w-140px">
          <el-option label="正常" value="ENABLE" />
          <el-option label="停用" value="DISABLE" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" />重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="用户编号" align="center" prop="userId" min-width="160" />
      <el-table-column label="昵称" align="center" prop="nickname" min-width="120" />
      <el-table-column label="手机" align="center" prop="mobileMasked" width="130" />
      <el-table-column label="等级" align="center" min-width="110">
        <template #default="scope">
          {{ scope.row.levelName || scope.row.levelCode || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="可用积分" align="center" prop="pointBalance" width="100" />
      <el-table-column label="冻结" align="center" prop="pointFrozen" width="80" />
      <el-table-column label="状态" align="center" width="90">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'ENABLE' ? 'success' : 'info'">
            {{ scope.row.status === 'ENABLE' ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="入会时间" align="center" prop="joinedAt" min-width="170" />
      <el-table-column label="操作" align="center" width="100" fixed="right">
        <template #default="scope">
          <el-button
            link
            type="primary"
            v-hasPermi="['booking:merchant-point:adjust']"
            @click="openAdjust(scope.row)"
          >
            调账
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

  <Dialog v-model="adjustVisible" title="积分调账" width="420px">
    <el-form ref="adjustFormRef" :model="adjustForm" :rules="adjustRules" label-width="100px">
      <el-form-item label="用户编号">{{ adjustForm.userId }}</el-form-item>
      <el-form-item label="当前积分">{{ currentBalance }}</el-form-item>
      <el-form-item label="变动积分" prop="changeAmount">
        <el-input-number
          v-model="adjustForm.changeAmount"
          :controls="false"
          class="!w-220px"
          placeholder="正加负减"
        />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="adjustForm.remark" maxlength="256" show-word-limit />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="adjustVisible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submitAdjust">确认调账</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
/**
 * 企业管理：会员列表、从列表调账
 */
import type { FormInstance, FormRules } from 'element-plus'
import { getMerchantMemberPage, type MerchantMemberVO } from '@/api/booking/member'
import { adjustMerchantPoints } from '@/api/booking/point'

defineOptions({ name: 'BookingMerchantPoint' })

const message = useMessage()
const loading = ref(false)
const total = ref(0)
const list = ref<MerchantMemberVO[]>([])
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  userId: undefined as string | undefined,
  mobile: undefined as string | undefined,
  status: undefined as string | undefined
})

const getList = async () => {
  loading.value = true
  try {
    const data = await getMerchantMemberPage({
      pageNo: queryParams.pageNo,
      pageSize: queryParams.pageSize,
      userId: queryParams.userId ? Number(queryParams.userId) : undefined,
      mobile: queryParams.mobile,
      status: queryParams.status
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

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

const adjustVisible = ref(false)
const saving = ref(false)
const currentBalance = ref(0)
const adjustFormRef = ref<FormInstance>()
const adjustForm = reactive({
  userId: undefined as number | undefined,
  changeAmount: undefined as number | undefined,
  remark: ''
})
const adjustRules = reactive<FormRules>({
  changeAmount: [{ required: true, message: '请输入变动积分', trigger: 'blur' }]
})

const openAdjust = (row: MerchantMemberVO) => {
  adjustForm.userId = row.userId
  adjustForm.changeAmount = undefined
  adjustForm.remark = ''
  currentBalance.value = row.pointBalance || 0
  adjustVisible.value = true
}

const submitAdjust = async () => {
  await adjustFormRef.value?.validate()
  if (!adjustForm.changeAmount) {
    message.warning('调账数量不能为 0')
    return
  }
  try {
    await message.confirm(
      `确认为用户 ${adjustForm.userId} ${adjustForm.changeAmount > 0 ? '增加' : '扣减'} ${Math.abs(adjustForm.changeAmount)} 积分？`
    )
  } catch {
    return
  }
  saving.value = true
  try {
    await adjustMerchantPoints({
      userId: adjustForm.userId!,
      changeAmount: adjustForm.changeAmount!,
      remark: adjustForm.remark || undefined
    })
    message.success('调账成功')
    adjustVisible.value = false
    await getList()
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  getList()
})
</script>
