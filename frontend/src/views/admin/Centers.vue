<template>
  <div>
    <h1 class="text-2xl font-bold mb-6">活动中心管理</h1>
    <div class="bg-white rounded-lg p-6">
      <el-table :data="[]" empty-text="暂无数据">
        <el-table-column prop="name" label="中心名称" />
        <el-table-column prop="address" label="地址" />
        <el-table-column prop="contact" label="联系电话" />
        <el-table-column label="操作">
          <template #default>
            <el-button size="small">编辑</el-button>
            <el-button size="small" type="danger">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>
