<template>
  <div class="admin-page">
    <PageHeader
      eyebrow="Service Availability"
      title="系统健康"
      description="查看应用、前端构建、数据库和 Redis 的非敏感可用状态。页面不会展示连接串、密码或密钥。"
    >
      <template #actions>
        <el-button :loading="loading" @click="load">重新检测</el-button>
      </template>
    </PageHeader>

    <section class="health-summary">
      <div>
        <p>全局状态</p>
        <strong>{{ overall.label }}</strong>
      </div>
      <el-tag :type="overall.type" size="large">{{ overall.status }}</el-tag>
    </section>

    <section class="metric-grid">
      <article
        v-for="item in rows"
        :key="item.name"
        class="metric-card"
        :style="{ '--metric-accent': item.status === 'UP' ? '#dcefe6' : '#f3ded8' }"
      >
        <p class="metric-label">{{ item.name }}</p>
        <p class="metric-value metric-value--tag">
          <StatusTag :status="item.status" />
        </p>
        <p class="metric-note">{{ item.description }}</p>
      </article>
    </section>

    <section class="admin-panel">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="最近检测时间">{{ formatTime(health.checkedAt) }}</el-descriptions-item>
        <el-descriptions-item label="说明">
          若数据库或 Redis 异常，请检查服务进程和本地配置；敏感连接信息不会在此页面返回。
        </el-descriptions-item>
      </el-descriptions>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import PageHeader from '@/components/admin/PageHeader.vue'
import StatusTag from '@/components/admin/StatusTag.vue'
import { getSystemHealth } from '@/api/systemOperations'
import { buildHealthCards, overallHealthStatus } from './systemOperationsViewModel'

const health = ref({})
const loading = ref(false)
const frontendVersion = import.meta.env.VITE_APP_VERSION || import.meta.env.MODE || 'dev'

const rows = computed(() => buildHealthCards(health.value, frontendVersion))
const overall = computed(() => overallHealthStatus(rows.value))

async function load() {
  loading.value = true
  try {
    const response = await getSystemHealth()
    health.value = response.data || {}
  } finally {
    loading.value = false
  }
}

function formatTime(value) {
  return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '--'
}

onMounted(load)
</script>

<style scoped>
.health-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 20px;
  border: 1px solid #d7e6df;
  border-radius: 18px;
  background: #fbfcfa;
}

.health-summary p,
.health-summary strong {
  margin: 0;
}

.health-summary p {
  color: #6f7e78;
  font-size: 12px;
}

.health-summary strong {
  display: block;
  margin-top: 4px;
  color: #172622;
  font-size: 22px;
}

.metric-value--tag {
  font-size: 22px;
}
</style>
