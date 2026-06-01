<template>
  <div>
    <h1 class="text-2xl font-bold mb-6">老人档案管理</h1>
    <el-button type="primary" class="mb-4">添加老人</el-button>
    <div class="bg-white rounded-lg p-6">
      <el-table :data="[]" empty-text="暂无数据">
        <el-table-column prop="realName" label="姓名" />
        <el-table-column prop="age" label="年龄" />
        <el-table-column prop="healthStatus" label="健康状况" />
        <el-table-column prop="deviceMac" label="设备MAC" />
        <el-table-column label="操作">
          <template #default>
            <el-button size="small">编辑</el-button>
            <el-button size="small" type="primary">健康档案</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>
