<template>
  <!-- 旧「企业=唯一商户」页：引导至商户/店铺层级管理 -->
  <ContentWrap>
    <el-alert
      type="warning"
      :closable="false"
      title="企业信息已拆为「商户管理 → 店铺管理」。开业/歇业与地址在店铺侧维护。"
      class="mb-16px"
    />
    <el-button type="primary" @click="router.push('/booking/merchant')">前往商户管理</el-button>
    <el-button @click="router.push('/booking/shop')">前往店铺管理</el-button>
  </ContentWrap>
</template>

<script lang="ts" setup>
defineOptions({ name: 'BookingMerchantTenant' })
const router = useRouter()
</script>
