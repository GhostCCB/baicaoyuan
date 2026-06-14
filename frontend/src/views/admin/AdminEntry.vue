<template>
  <div class="admin-entry">
    <el-icon class="is-loading" :size="28"><Loading /></el-icon>
    <p>正在进入你的管理工作台...</p>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getAdminHome } from '@/router/adminAccess'

const router = useRouter()
const userStore = useUserStore()

onMounted(async () => {
  if (!userStore.userInfo) {
    await userStore.fetchUserInfo()
  }
  router.replace(getAdminHome(userStore.userInfo?.role) || '/family')
})
</script>

<style scoped>
.admin-entry {
  min-height: 100vh;
  display: grid;
  place-content: center;
  gap: 12px;
  color: #46675d;
  text-align: center;
  background: #f3f5f2;
}
</style>
