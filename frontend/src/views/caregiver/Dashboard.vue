<template>
  <div class="caregiver-page" v-loading="loading">
    <div class="page-heading">
      <div>
        <p class="eyebrow">Caregiver Desk</p>
        <h1>护工工作台</h1>
      </div>
      <div class="heading-actions">
        <router-link class="action-link" to="/caregiver/schedule">排班打卡</router-link>
        <el-button type="primary" plain @click="loadDashboard">刷新数据</el-button>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col v-for="stat in stats" :key="stat.label" :xs="24" :md="8">
        <el-card class="stat-card" shadow="hover">
          <p>{{ stat.label }}</p>
          <strong>{{ stat.value }}</strong>
        </el-card>
      </el-col>
    </el-row>

    <section class="today-grid">
      <article class="today-shift-panel">
        <div class="today-shift-panel__top">
          <div>
            <p class="panel-label">今日班次</p>
            <h2>{{ todaySchedule.title }}</h2>
          </div>
          <el-tag :type="todaySchedule.statusType">{{ todaySchedule.statusText }}</el-tag>
        </div>
        <strong>{{ todaySchedule.period }}</strong>
        <span>{{ todaySchedule.attendanceText }}</span>
        <p>{{ todaySchedule.actionHint }}</p>
      </article>

      <article class="activity-focus-panel">
        <div class="card-header">
          <span>今日活动任务</span>
          <router-link to="/caregiver/tasks">处理任务</router-link>
        </div>
        <div v-if="activityHighlights.length" class="activity-highlight-list">
          <div v-for="task in activityHighlights" :key="task.id" class="activity-highlight-item">
            <div>
              <strong>{{ task.title }}</strong>
              <el-tag size="small" type="success">{{ task.roleText }}</el-tag>
            </div>
            <p>{{ task.targetText }}</p>
            <span>{{ task.timeText }} · {{ task.actionHint }}</span>
          </div>
        </div>
        <el-empty v-else description="暂无待处理活动任务" />
      </article>
    </section>

    <el-card class="section-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>今日待办</span>
          <router-link to="/caregiver/tasks">查看全部</router-link>
        </div>
      </template>

      <el-table :data="pendingTasks" empty-text="暂无待办事项">
        <el-table-column prop="elderlyName" label="老人" width="120" />
        <el-table-column prop="title" label="任务" min-width="180" />
        <el-table-column label="计划时间" width="180">
          <template #default="{ row }">{{ formatDateTime(row.scheduledTime, 'YYYY-MM-DD HH:mm') }}</template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="taskStatusType(row.status)">{{ row.statusName || row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card class="section-card family-message-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>家属联系</span>
          <router-link to="/caregiver/messages">查看全部</router-link>
        </div>
      </template>

      <div v-if="latestFamilyMessages.length" class="family-message-list">
        <article v-for="message in latestFamilyMessages" :key="message.id || message.createTime" class="family-message-item">
          <div class="family-message-topline">
            <strong>{{ message.subtitle }}</strong>
            <span>{{ message.timeText }}</span>
          </div>
          <p>{{ message.content }}</p>
        </article>
      </div>
      <el-empty v-else description="暂无家属咨询" />
    </el-card>

    <el-card class="section-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>重点关注老人</span>
          <router-link to="/caregiver/monitor">进入监控</router-link>
        </div>
      </template>

      <div v-if="attentionElderly.length" class="attention-list">
        <div v-for="elderly in attentionElderly" :key="elderly.id" class="attention-item">
          <div>
            <strong>{{ elderly.name }}</strong>
            <span>{{ elderly.healthStatusName }}</span>
          </div>
          <p>最新记录：{{ formatDateTime(elderly.recordTime, 'YYYY-MM-DD HH:mm') || '暂无' }}</p>
        </div>
      </div>
      <el-empty v-else description="当前负责老人状态平稳" />
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getAssignedElderly, getFamilyMessages, getSchedule, getTaskList } from '@/api/caregiver'
import { formatDate, formatDateTime } from '@/utils/format'
import { buildFamilyMessagePreview } from '@/views/shared/familyMessageViewModel'
import {
  buildActivityTaskHighlights,
  buildCaregiverStats,
  buildTodayScheduleSummary,
  taskStatusType,
} from './caregiverViewModel'

const loading = ref(false)
const elderlyList = ref([])
const tasks = ref([])
const schedules = ref([])
const familyMessages = ref([])
const weekRange = getWeekRange()

const stats = computed(() => buildCaregiverStats(elderlyList.value, tasks.value))
const pendingTasks = computed(() => tasks.value.filter(task => task.status === 'pending').slice(0, 6))
const todaySchedule = computed(() => buildTodayScheduleSummary(schedules.value))
const activityHighlights = computed(() => buildActivityTaskHighlights(tasks.value, 3))
const latestFamilyMessages = computed(() => buildFamilyMessagePreview(familyMessages.value, 4))
const attentionElderly = computed(() =>
  elderlyList.value.filter(item => ['attention', 'warning', 'danger'].includes(item.healthStatus)),
)

function getWeekRange(date = new Date()) {
  const start = new Date(date)
  const weekday = start.getDay() || 7
  start.setDate(start.getDate() - weekday + 1)
  start.setHours(0, 0, 0, 0)

  const end = new Date(start)
  end.setDate(start.getDate() + 6)
  return {
    startDate: formatDate(start),
    endDate: formatDate(end),
  }
}

async function loadDashboard() {
  loading.value = true
  try {
    const [elderlyRes, taskRes, messageRes, scheduleRes] = await Promise.all([
      getAssignedElderly(),
      getTaskList({ current: 1, size: 20 }),
      getFamilyMessages(),
      getSchedule(weekRange.startDate, weekRange.endDate),
    ])
    elderlyList.value = Array.isArray(elderlyRes.data) ? elderlyRes.data : []
    tasks.value = taskRes.data?.records || []
    familyMessages.value = Array.isArray(messageRes.data) ? messageRes.data : []
    schedules.value = Array.isArray(scheduleRes.data) ? scheduleRes.data : []
  } catch (error) {
    ElMessage.error(error.message || '护工工作台数据加载失败')
  } finally {
    loading.value = false
  }
}

onMounted(loadDashboard)
</script>

<style scoped>
.caregiver-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-heading,
.card-header,
.heading-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.page-heading h1 {
  margin: 4px 0 0;
  color: #172622;
  font-size: 28px;
  font-weight: 760;
}

.eyebrow {
  margin: 0;
  color: #7a8b85;
  font-size: 12px;
  letter-spacing: .14em;
  text-transform: uppercase;
}

.stat-card {
  border: 0;
  border-radius: 18px;
}

.stat-card p {
  margin: 0;
  color: #687773;
}

.stat-card strong {
  display: block;
  margin-top: 10px;
  color: #17372f;
  font-size: 34px;
}

.section-card {
  border: 0;
  border-radius: 18px;
}

.today-grid {
  display: grid;
  grid-template-columns: minmax(260px, .9fr) minmax(320px, 1.1fr);
  gap: 20px;
}

.today-shift-panel,
.activity-focus-panel {
  padding: 22px;
  border: 1px solid #e1ece6;
  border-radius: 18px;
  background: #fff;
}

.today-shift-panel {
  color: #f8fffb;
  border: 0;
  background: linear-gradient(135deg, #183a32 0%, #24594c 100%);
}

.today-shift-panel__top,
.activity-highlight-item div {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.panel-label {
  margin: 0;
  color: #a6d2bf;
  font-size: 12px;
}

.today-shift-panel h2 {
  margin: 6px 0 14px;
  color: #fff;
  font-size: 28px;
}

.today-shift-panel > strong {
  display: block;
  font-size: 24px;
}

.today-shift-panel > span,
.today-shift-panel > p {
  display: block;
  margin: 10px 0 0;
  color: #d7eadf;
  line-height: 1.7;
}

.activity-focus-panel {
  display: grid;
  gap: 14px;
}

.activity-highlight-list {
  display: grid;
  gap: 12px;
}

.activity-highlight-item {
  padding: 14px 16px;
  border: 1px solid #e6efeb;
  border-radius: 16px;
  background: #fbfdfb;
}

.activity-highlight-item strong {
  color: #172622;
}

.activity-highlight-item p,
.activity-highlight-item span {
  margin: 8px 0 0;
  color: #52655e;
  line-height: 1.6;
}

.activity-highlight-item span {
  display: block;
  font-size: 13px;
}

.card-header a,
.action-link {
  color: #176b57;
  font-size: 14px;
  text-decoration: none;
}

.action-link {
  padding: 8px 12px;
  border-radius: 999px;
  background: #e8f5ef;
}

.card-header small {
  color: #8a9892;
  font-size: 12px;
}

.family-message-card :deep(.el-card__body) {
  padding-top: 6px;
}

.family-message-list {
  display: grid;
  gap: 12px;
}

.family-message-item {
  padding: 16px;
  border: 1px solid #e6efeb;
  border-radius: 16px;
  background: linear-gradient(135deg, #fbfdfb 0%, #f4faf6 100%);
}

.family-message-topline {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.family-message-topline strong {
  color: #172622;
  font-size: 15px;
}

.family-message-topline span {
  flex: none;
  color: #8a9892;
  font-size: 12px;
}

.family-message-item p {
  margin: 9px 0 0;
  color: #52655e;
  font-size: 14px;
  line-height: 1.7;
}

.attention-list {
  display: grid;
  gap: 12px;
}

.attention-item {
  padding: 14px 16px;
  border: 1px solid #eef2ef;
  border-radius: 14px;
  background: #fbfcfb;
}

.attention-item div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.attention-item strong {
  color: #172622;
}

.attention-item span {
  color: #b56a00;
  font-size: 13px;
}

.attention-item p {
  margin: 8px 0 0;
  color: #7a8b85;
  font-size: 13px;
}

@media (max-width: 860px) {
  .today-grid {
    grid-template-columns: 1fr;
  }
}
</style>
