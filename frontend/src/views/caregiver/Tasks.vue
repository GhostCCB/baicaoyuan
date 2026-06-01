<template>
  <div>
    <h1 class="text-2xl font-bold mb-6">任务管理</h1>
    <div class="bg-white rounded-lg p-6">
      <el-table :data="[]" empty-text="暂无任务">
        <el-table-column prop="elderlyName" label="老人姓名" />
        <el-table-column prop="task" label="任务内容" />
        <el-table-column prop="time" label="时间" />
        <el-table-column prop="status" label="状态" />
        <el-table-column label="操作">
          <template #default>
            <el-button size="small" type="success">完成</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>
