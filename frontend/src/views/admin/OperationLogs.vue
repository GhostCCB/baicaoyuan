<template>
  <div class="admin-page">
    <PageHeader
      eyebrow="Audit Trail"
      title="操作日志"
      description="追踪平台和机构后台的写操作。日志不保存密码、JWT、身份证号码或请求体。"
    />

    <section class="admin-panel">
      <div class="admin-toolbar">
        <el-input
          v-model="filters.keyword"
          clearable
          placeholder="搜索操作者、动作或说明"
          @keyup.enter="search"
        />
        <el-select v-model="filters.role" clearable placeholder="全部角色">
          <el-option label="系统管理员" value="admin" />
          <el-option label="机构管理者" value="center_admin" />
        </el-select>
        <el-select v-model="filters.status" clearable placeholder="全部结果">
          <el-option label="成功" value="success" />
          <el-option label="失败" value="failure" />
        </el-select>
        <el-input-number v-model="filters.centerId" :min="1" placeholder="机构 ID" />
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="records" empty-text="暂无操作日志">
        <el-table-column prop="createTime" label="时间" min-width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column prop="username" label="操作者" />
        <el-table-column prop="role" label="角色" />
        <el-table-column prop="centerId" label="机构 ID" />
        <el-table-column prop="action" label="动作" width="88" />
        <el-table-column label="风险" width="96">
          <template #default="{ row }">
            <el-tag :type="operationRiskTag(row).type" size="small">
              {{ operationRiskTag(row).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="requestPath" label="资源路径" min-width="220" show-overflow-tooltip />
        <el-table-column prop="result" label="结果" width="96">
          <template #default="{ row }"><StatusTag :status="row.result" /></template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <el-pagination
          v-model:current-page="page.current"
          :total="page.total"
          layout="total, prev, pager, next"
          @current-change="load"
        />
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import PageHeader from '@/components/admin/PageHeader.vue'
import StatusTag from '@/components/admin/StatusTag.vue'
import { getOperationLogs } from '@/api/systemOperations'
import { operationRiskTag } from './systemOperationsViewModel'

const records = ref([])
const loading = ref(false)
const filters = reactive({ keyword: '', role: '', status: '', centerId: null })
const page = reactive({ current: 1, size: 10, total: 0 })

async function load() {
  loading.value = true
  try {
    const response = await getOperationLogs({ ...filters, current: page.current, size: page.size })
    records.value = response.data?.records || []
    page.total = response.data?.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  page.current = 1
  load()
}

function reset() {
  filters.keyword = ''
  filters.role = ''
  filters.status = ''
  filters.centerId = null
  search()
}

function formatTime(value) {
  return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '--'
}

onMounted(load)
</script>
