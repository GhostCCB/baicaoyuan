<template>
  <div>
    <h1 class="text-2xl font-bold mb-6">用户管理</h1>
    <div class="bg-white rounded-lg p-6">
      <el-table :data="[]" empty-text="暂无数据">
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="role" label="角色" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column label="操作">
          <template #default>
            <el-button size="small" type="primary">编辑</el-button>
            <el-button size="small" type="danger">禁用</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>
