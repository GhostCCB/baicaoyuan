<template>
  <div v-loading="loading" class="elderly-home">
    <section class="hero-card">
      <p class="eyebrow">老人端首页</p>
      <h1>{{ greeting }}</h1>
      <p class="hero-card__subtitle">
        今天的健康、活动和护工联系方式都在这里。看不清时可以打开顶部“大字 / 高对比 / 朗读”。
      </p>
      <div class="hero-card__actions">
        <router-link to="/elderly/health">查看健康</router-link>
        <router-link to="/elderly/contact">联系护工</router-link>
      </div>
    </section>

    <section class="stats-grid" aria-label="今日概览">
      <article v-for="item in stats" :key="item.label" class="stat-card">
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
      </article>
    </section>

    <section class="content-grid">
      <article class="panel-card">
        <div class="panel-card__header">
          <div>
            <p class="eyebrow">健康状态</p>
            <h2>{{ healthStatusText(health.status) }}</h2>
          </div>
          <el-tag :type="healthStatusType(health.status)" size="large">
            {{ latestRecordText }}
          </el-tag>
        </div>
        <p class="panel-card__body">{{ healthAdvice }}</p>
        <router-link class="panel-link" to="/elderly/health">打开健康页</router-link>
      </article>

      <article class="panel-card">
        <div class="panel-card__header">
          <div>
            <p class="eyebrow">我的护工</p>
            <h2>{{ caregiver.name || profile.caregiverName || '待确认' }}</h2>
          </div>
        </div>
        <p class="panel-card__body">
          {{ caregiverAvailabilityText(caregiver) }}
        </p>
        <p class="panel-card__meta">电话：{{ caregiver.phone || '请联系服务台' }}</p>
        <router-link class="panel-link" to="/elderly/contact">发消息或求助</router-link>
      </article>
    </section>

    <section class="list-card">
      <div class="list-card__header">
        <div>
          <p class="eyebrow">可参加活动</p>
          <h2>今天适合您的活动</h2>
        </div>
        <router-link to="/elderly/activities">查看全部</router-link>
      </div>
      <div v-if="activities.length" class="activity-list">
        <article v-for="activity in activities.slice(0, 3)" :key="activity.id" class="activity-row">
          <div>
            <strong>{{ activity.title }}</strong>
            <span>{{ compactDateTimeText(activity.startTime) }} · {{ activity.location || '地点待定' }}</span>
          </div>
          <el-tag size="large">{{ activity.participationStatusName || '未报名' }}</el-tag>
        </article>
      </div>
      <el-empty v-else description="暂时没有可参加活动" />
    </section>

    <section class="list-card">
      <div class="list-card__header">
        <div>
          <p class="eyebrow">通知公告</p>
          <h2>机构提醒</h2>
        </div>
      </div>
      <div v-if="announcements.length" class="announcement-list">
        <article v-for="item in announcements.slice(0, 3)" :key="item.id" class="announcement-row">
          <strong>{{ item.title }}</strong>
          <span>{{ item.content }}</span>
        </article>
      </div>
      <el-empty v-else description="暂无新的公告" />
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getAnnouncements,
  getMyCaregiver,
  getMyProfile,
  getRealtimeHealth,
  getTodayActivities,
} from '@/api/elderly'
import {
  buildElderlyHomeStats,
  caregiverAvailabilityText,
  compactDateTimeText,
  healthAdviceText,
  healthStatusText,
  healthStatusType,
} from './elderlyViewModel'

const loading = ref(false)
const profile = ref({})
const health = ref({})
const activities = ref([])
const caregiver = ref({})
const announcements = ref([])

const greeting = computed(() => {
  const name = profile.value.name || '您好'
  return `${name}，今天也要安心生活`
})

const stats = computed(() => buildElderlyHomeStats(profile.value, health.value, activities.value))
const healthAdvice = computed(() => healthAdviceText(health.value))
const latestRecordText = computed(() => health.value.recordTime ? '已同步' : '待同步')

onMounted(loadHome)

async function loadHome() {
  loading.value = true
  try {
    const [profileRes, healthRes, activitiesRes, caregiverRes, announcementsRes] = await Promise.all([
      getMyProfile(),
      getRealtimeHealth(),
      getTodayActivities(),
      getMyCaregiver(),
      getAnnouncements(),
    ])
    profile.value = profileRes.data || {}
    health.value = healthRes.data || {}
    activities.value = activitiesRes.data || []
    caregiver.value = caregiverRes.data || {}
    announcements.value = announcementsRes.data || []
  } catch (error) {
    ElMessage.error(error.message || '老人端数据加载失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.elderly-home {
  display: grid;
  gap: 24px;
}

.hero-card,
.stat-card,
.panel-card,
.list-card {
  border-radius: 28px;
  background: #ffffff;
  box-shadow: 0 16px 36px rgba(31, 122, 77, 0.08);
}

.hero-card {
  padding: clamp(30px, 5vw, 54px);
  background: linear-gradient(135deg, #e8f7ef, #ffffff);
}

.eyebrow {
  margin: 0 0 10px;
  color: #1f7a4d;
  font-weight: 900;
  letter-spacing: 0.14em;
}

.hero-card h1,
.panel-card h2,
.list-card h2 {
  margin: 0;
  color: #172622;
}

.hero-card h1 {
  font-size: clamp(2.4rem, 6vw, 4.2rem);
  line-height: 1.05;
}

.hero-card__subtitle,
.panel-card__body,
.panel-card__meta,
.activity-row span,
.announcement-row span {
  color: #52615b;
  line-height: 1.8;
}

.hero-card__subtitle {
  max-width: 720px;
  font-size: 1.15em;
}

.hero-card__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 28px;
}

.hero-card__actions a,
.panel-link,
.list-card__header a {
  display: inline-flex;
  align-items: center;
  min-height: 52px;
  padding: 0 24px;
  border-radius: 999px;
  background: #1f7a4d;
  color: #ffffff;
  font-weight: 900;
  text-decoration: none;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.stat-card {
  display: grid;
  gap: 8px;
  padding: 24px;
}

.stat-card span {
  color: #52615b;
  font-weight: 800;
}

.stat-card strong {
  color: #172622;
  font-size: 1.8em;
}

.content-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.panel-card,
.list-card {
  padding: 26px;
}

.panel-card__header,
.list-card__header,
.activity-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
}

.panel-card__body {
  min-height: 64px;
  margin: 18px 0;
}

.panel-card__meta {
  margin: 0 0 18px;
}

.activity-list,
.announcement-list {
  display: grid;
  gap: 14px;
  margin-top: 18px;
}

.activity-row,
.announcement-row {
  border-radius: 20px;
  background: #f7faf8;
  padding: 18px;
}

.activity-row div,
.announcement-row {
  display: grid;
  gap: 6px;
}

.announcement-row strong,
.activity-row strong {
  color: #172622;
  font-size: 1.12em;
}

@media (max-width: 760px) {
  .content-grid {
    grid-template-columns: 1fr;
  }

  .panel-card__header,
  .list-card__header,
  .activity-row {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
