<template>
  <div>
    <h1 class="text-2xl font-bold mb-6">系统管理仪表盘</h1>
    <el-row :gutter="20">
      <el-col :span="6" v-for="stat in stats" :key="stat.label">
        <el-card shadow="hover">
          <p class="text-gray-500">{{ stat.label }}</p>
          <p class="text-3xl font-bold mt-2">{{ stat.value }}</p>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
const stats = [
  { label: '活动中心', value: 12 },
  { label: '在册老人', value: 1280 },
  { label: '护工人数', value: 86 },
  { label: '今日活跃', value: 342 },
]
</script>
