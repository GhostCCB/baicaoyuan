<template>
  <div>
    <h1 class="text-2xl font-bold mb-6">活动管理</h1>
    <div class="bg-white rounded-lg p-6">
      <el-table :data="[]" empty-text="暂无数据">
        <el-table-column prop="title" label="活动名称" />
        <el-table-column prop="type" label="类型" />
        <el-table-column prop="dangerLevel" label="风险等级" />
        <el-table-column prop="energyCost" label="体能消耗" />
        <el-table-column label="操作">
          <template #default>
            <el-button size="small">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>
