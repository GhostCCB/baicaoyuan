<template>
  <div>
    <h1 class="text-2xl font-bold mb-6">护工工作台</h1>
    <el-row :gutter="20">
      <el-col :span="8" v-for="stat in stats" :key="stat.label">
        <el-card shadow="hover">
          <p class="text-gray-500">{{ stat.label }}</p>
          <p class="text-3xl font-bold mt-2">{{ stat.value }}</p>
        </el-card>
      </el-col>
    </el-row>
    <el-card class="mt-6" header="今日待办">
      <p class="text-gray-400">暂无待办事项</p>
    </el-card>
  </div>
</template>

<script setup>
const stats = [
  { label: '负责老人', value: 18 },
  { label: '今日签到', value: 15 },
  { label: '异常告警', value: 0 },
]
</script>
