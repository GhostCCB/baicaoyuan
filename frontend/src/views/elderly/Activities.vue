<template>
  <div v-loading="loading" class="activities-page">
    <section class="page-hero">
      <p class="eyebrow">活动协助</p>
      <h1>想参加什么活动？</h1>
      <p>看到喜欢的活动，可以点击“请护工帮我参加”。护工端会收到任务，后续由护工协助您报名、到场或签到。</p>
    </section>

    <section v-if="activities.length" class="activity-grid">
      <article v-for="activity in activities" :key="activity.id" class="activity-card">
        <div class="activity-card__time">{{ compactDateTimeText(activity.startTime) }}</div>
        <h2>{{ activity.title }}</h2>
        <p>{{ activity.description || '活动说明待补充，护工会在活动前为您说明。' }}</p>
        <dl class="activity-meta">
          <div>
            <dt>地点</dt>
            <dd>{{ activity.location || '地点待定' }}</dd>
          </div>
          <div>
            <dt>人数</dt>
            <dd>{{ activity.currentParticipants ?? 0 }} / {{ activity.maxParticipants || '不限' }}</dd>
          </div>
          <div>
            <dt>状态</dt>
            <dd>{{ activity.participationStatusName || '未报名' }}</dd>
          </div>
        </dl>
        <button
          type="button"
          :disabled="activityAssistDisabled(activity) || requestingId === activity.id"
          @click="requestAssist(activity)"
        >
          {{ requestingId === activity.id ? '正在通知护工...' : activityAssistActionText(activity) }}
        </button>
      </article>
    </section>

    <el-empty v-else description="目前暂无可参加活动" />

    <section class="assist-card">
      <h2>护工协助说明</h2>
      <p>对于行动不便、视力不佳或不会操作的老人，活动参与应由护工协助完成。系统会把请求记录为护工任务，便于后续排班和服务追踪。</p>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getTodayActivities, requestActivityAssist } from '@/api/elderly'
import {
  activityAssistActionText,
  activityAssistDisabled,
  compactDateTimeText,
} from './elderlyViewModel'

const loading = ref(false)
const requestingId = ref(null)
const activities = ref([])

onMounted(loadActivities)

async function loadActivities() {
  loading.value = true
  try {
    const res = await getTodayActivities()
    activities.value = res.data || []
  } catch (error) {
    ElMessage.error(error.message || '活动列表加载失败')
  } finally {
    loading.value = false
  }
}

async function requestAssist(activity) {
  requestingId.value = activity.id
  try {
    const res = await requestActivityAssist(activity.id)
    ElMessage.success(res.data?.message || '已通知护工协助您参加活动')
    activity.participationStatus = 'assist_requested'
    activity.participationStatusName = '已通知护工'
  } catch (error) {
    ElMessage.error(error.message || '发送协助请求失败')
  } finally {
    requestingId.value = null
  }
}
</script>

<style scoped>
.activities-page {
  display: grid;
  gap: 24px;
}

.page-hero,
.assist-card,
.activity-card {
  border-radius: 28px;
  background: #ffffff;
  box-shadow: 0 16px 36px rgba(31, 122, 77, 0.08);
}

.page-hero,
.assist-card {
  padding: clamp(28px, 5vw, 48px);
}

.eyebrow {
  margin: 0 0 10px;
  color: #1f7a4d;
  font-weight: 900;
  letter-spacing: 0.14em;
}

.page-hero h1,
.activity-card h2,
.assist-card h2 {
  margin: 0;
  color: #172622;
}

.page-hero h1 {
  font-size: clamp(2.4rem, 6vw, 4.2rem);
  line-height: 1.05;
}

.page-hero p,
.assist-card p,
.activity-card p,
.activity-meta dd {
  color: #52615b;
  line-height: 1.8;
}

.activity-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 18px;
}

.activity-card {
  display: grid;
  gap: 16px;
  padding: 26px;
}

.activity-card__time {
  color: #1f7a4d;
  font-size: 1.35em;
  font-weight: 900;
}

.activity-meta {
  display: grid;
  gap: 10px;
  margin: 0;
  padding: 0;
}

.activity-meta div {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  border-radius: 16px;
  background: #f7faf8;
  padding: 12px 14px;
}

.activity-meta dt {
  color: #172622;
  font-weight: 900;
}

.activity-meta dd {
  margin: 0;
  text-align: right;
}

.activity-card button {
  min-height: 58px;
  border: 0;
  border-radius: 18px;
  background: #1f7a4d;
  color: #ffffff;
  font: inherit;
  font-weight: 900;
  cursor: pointer;
}

.activity-card button:disabled {
  cursor: not-allowed;
  background: #a9b8af;
}
</style>
