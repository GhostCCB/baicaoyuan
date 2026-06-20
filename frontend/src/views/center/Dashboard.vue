<template>
  <div class="admin-page">
    <PageHeader
      eyebrow="Institution Operations"
      title="今天的机构运营"
      description="优先处理健康风险，再检查人员与活动安排。所有数据仅来自你所属的养老机构。"
    >
      <template #actions>
        <el-button :loading="loading" @click="loadDashboard">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
      </template>
    </PageHeader>

    <div v-if="error" class="admin-error">
      <p>{{ error }}</p>
      <el-button type="primary" @click="loadDashboard">重新加载</el-button>
    </div>

    <template v-else>
      <section class="metric-grid" v-loading="loading">
        <article v-for="metric in metrics" :key="metric.label" class="metric-card" :style="{ '--metric-accent': metric.accent }">
          <p class="metric-label">{{ metric.label }}</p>
          <p class="metric-value">{{ metric.value }}</p>
          <p class="metric-note">{{ metric.note }}</p>
        </article>
      </section>

      <section class="admin-two-column">
        <div class="admin-panel">
          <div class="admin-panel-header">
            <div>
              <h2 class="admin-panel-title">待处理健康预警</h2>
              <p class="admin-panel-subtitle">按最新时间排列，建议先处理高风险项目</p>
            </div>
            <el-button text type="primary" @click="$router.push('/admin/management/alerts')">进入预警中心</el-button>
          </div>
          <el-table :data="dashboard.urgentAlerts || []" empty-text="当前没有待处理预警">
            <el-table-column prop="message" label="预警内容" min-width="180" />
            <el-table-column prop="alertLevel" label="级别" width="90">
              <template #default="{ row }"><StatusTag :status="row.alertLevel" /></template>
            </el-table-column>
            <el-table-column prop="createTime" label="发生时间" width="168">
              <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
            </el-table-column>
          </el-table>
        </div>

        <div class="admin-panel">
          <div class="admin-panel-header">
            <div>
              <h2 class="admin-panel-title">今日活动安排</h2>
              <p class="admin-panel-subtitle">核对场地、时间与参与人数</p>
            </div>
            <el-button text type="primary" @click="$router.push('/admin/management/activities')">管理活动</el-button>
          </div>
          <el-table :data="dashboard.todayActivities || []" empty-text="今天暂无活动">
            <el-table-column prop="title" label="活动" min-width="130" />
            <el-table-column prop="location" label="地点" min-width="100" />
            <el-table-column prop="startTime" label="开始" width="90">
              <template #default="{ row }">{{ formatClock(row.startTime) }}</template>
            </el-table-column>
          </el-table>
        </div>
      </section>

      <section class="admin-panel family-feedback-panel">
        <div class="admin-panel-header">
          <div>
            <h2 class="admin-panel-title">家属建议</h2>
            <p class="admin-panel-subtitle">集中查看家属发给管理层的服务需求、建议和反馈</p>
          </div>
          <div class="family-feedback-actions">
            <el-tag round type="success">{{ familyMessages.length }} 条</el-tag>
            <el-button text type="primary" @click="$router.push('/admin/management/messages')">处理留言</el-button>
          </div>
        </div>

        <div v-if="latestFamilyMessages.length" class="family-feedback-list">
          <article
            v-for="message in latestFamilyMessages"
            :key="message.id || message.createTime"
            class="family-feedback-item"
          >
            <div class="family-feedback-meta">
              <strong>{{ message.subtitle }}</strong>
              <span>{{ message.timeText }}</span>
            </div>
            <p>{{ message.content }}</p>
          </article>
        </div>
        <el-empty v-else description="暂无家属建议" />
      </section>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import PageHeader from '@/components/admin/PageHeader.vue'
import StatusTag from '@/components/admin/StatusTag.vue'
import { getFamilyMessages, getManagementDashboard } from '@/api/management'
import { apiErrorMessage } from '@/utils/apiError'
import { buildFamilyMessagePreview } from '@/views/shared/familyMessageViewModel'

const loading = ref(false)
const error = ref('')
const dashboard = ref({})
const familyMessages = ref([])

const metrics = computed(() => [
  { label: '在住老人', value: dashboard.value.residentCount ?? '--', note: '当前机构在册', accent: '#dcefe6' },
  { label: '在岗护理人员', value: dashboard.value.activeStaffCount ?? '--', note: '状态正常账号', accent: '#dce8f3' },
  { label: '今日活动', value: dashboard.value.todayActivityCount ?? '--', note: '今日已安排', accent: '#eee9d8' },
  { label: '待处理预警', value: dashboard.value.pendingAlertCount ?? '--', note: '需要跟进', accent: '#f3ded8' },
])

const latestFamilyMessages = computed(() => buildFamilyMessagePreview(familyMessages.value, 5))

async function loadDashboard() {
  loading.value = true
  error.value = ''
  try {
    const [dashboardRes, messageRes] = await Promise.all([
      getManagementDashboard(),
      getFamilyMessages(),
    ])
    dashboard.value = dashboardRes.data || {}
    familyMessages.value = Array.isArray(messageRes.data) ? messageRes.data : []
  } catch (e) {
    error.value = apiErrorMessage(e, '运营数据加载失败')
  } finally {
    loading.value = false
  }
}

function formatTime(value) {
  return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '--'
}

function formatClock(value) {
  return value ? new Date(value).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', hour12: false }) : '--'
}

onMounted(loadDashboard)
</script>

<style scoped>
.family-feedback-panel {
  overflow: hidden;
}

.family-feedback-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.family-feedback-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.family-feedback-item {
  padding: 18px;
  border: 1px solid #e4ece8;
  border-radius: 16px;
  background:
    radial-gradient(circle at top right, rgba(82, 150, 121, .12), transparent 34%),
    #fbfcfb;
}

.family-feedback-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.family-feedback-meta strong {
  color: #172622;
  font-size: 15px;
}

.family-feedback-meta span {
  flex: none;
  color: #879690;
  font-size: 12px;
}

.family-feedback-item p {
  margin: 10px 0 0;
  color: #53665f;
  font-size: 14px;
  line-height: 1.75;
}

@media (max-width: 980px) {
  .family-feedback-list {
    grid-template-columns: 1fr;
  }
}
</style>
