<template>
  <div class="flex h-screen bg-gray-50">
    <aside class="w-64 bg-white border-r border-gray-200 flex flex-col">
      <div class="h-16 flex items-center px-6 border-b border-gray-200">
        <span class="text-xl font-bold text-gray-800">百草园 · 管理</span>
      </div>
      <nav class="flex-1 p-4">
        <el-menu :default-active="activeMenu" router>
          <slot name="menu" />
        </el-menu>
      </nav>
    </aside>
    <div class="flex-1 flex flex-col overflow-hidden">
      <header class="h-16 bg-white border-b border-gray-200 flex items-center justify-between px-6">
        <el-breadcrumb separator="/">
          <slot name="breadcrumb" />
        </el-breadcrumb>
        <div class="flex items-center gap-4">
          <el-badge :value="alertCount" :hidden="!alertCount">
            <el-icon :size="20"><Bell /></el-icon>
          </el-badge>
          <el-dropdown>
            <span class="text-sm cursor-pointer">管理员 ▼</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>个人设置</el-dropdown-item>
                <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <main class="flex-1 overflow-auto p-6">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const activeMenu = ref(route.path)
const alertCount = ref(0)

function logout() {
  localStorage.removeItem('token')
  router.push('/login')
}
</script>
