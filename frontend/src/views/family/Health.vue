<template>
  <div class="family-health">
    <section class="hero-section">
      <p class="eyebrow">Health Overview</p>
      <h1 class="hero-title">健康监测</h1>
      <p class="hero-subtitle">
        {{ isLoggedIn ? '查看已绑定长者的最新健康数据、趋势和预警提醒。' : '登录家属账号后，可查看父母的实时健康状态与阶段趋势。' }}
      </p>
      <router-link v-if="!isLoggedIn" class="login-link" :to="{ path: '/login', query: { redirect: '/family/health' } }">
        点击登录
      </router-link>
    </section>

    <section class="health-section" v-loading="loading">
      <template v-if="isLoggedIn">
        <div class="overview-top">
          <div>
            <span class="section-label">已绑定老人</span>
            <h2>{{ selectedElderly?.name || '请选择老人' }}</h2>
            <p>{{ selectedElderly ? `${selectedElderly.relation} · ${healthStatusText(selectedElderly.healthStatus)}` : '当前账号暂无绑定老人' }}</p>
          </div>
          <div v-if="elderlyList.length" class="elderly-selector">
            <button
              v-for="elderly in elderlyList"
              :key="elderly.id"
              type="button"
              class="elderly-chip"
              :class="{ active: elderly.id === selectedElderlyId }"
              @click="selectElderly(elderly.id)"
            >
              {{ elderly.name }}
            </button>
          </div>
        </div>

        <el-empty v-if="!elderlyList.length && !loading" description="当前账号还没有绑定老人" />
      </template>

      <div class="health-grid">
        <router-link
          v-for="item in healthCards"
          :key="item.id"
          class="health-card"
          :to="isLoggedIn ? healthDetailRoute(item.detailPath, selectedElderlyId) : '/family/health'"
        >
          <div class="health-info">
            <span class="health-label">{{ item.label }}</span>
            <span class="health-value">{{ item.value }}</span>
            <span class="health-unit">{{ item.unit }}</span>
          </div>
          <div class="health-status" :class="item.status">
            {{ item.statusText }}
          </div>
        </router-link>
      </div>

      <section class="explain-panel">
        <div class="panel-heading">
          <div>
            <span class="section-label">异常解释</span>
            <h3>家属可关注的下一步</h3>
          </div>
          <span>{{ healthConcernAdvice.length }} 项</span>
        </div>
        <div class="advice-list">
          <article
            v-for="item in healthConcernAdvice"
            :key="`${item.metric}-${item.title}`"
            class="advice-item"
            :class="`advice-item--${item.level}`"
          >
            <strong>{{ item.metric }} · {{ item.title }}</strong>
            <p>{{ item.action }}</p>
          </article>
        </div>
      </section>

      <div class="insight-grid">
        <section class="chart-container">
          <div class="panel-heading">
            <div>
              <span class="section-label">近7天趋势</span>
              <h3>{{ selectedElderly?.name || '健康数据' }}心率趋势</h3>
            </div>
            <span>{{ latestRecordSummary(healthStatus?.recordTime) }}</span>
          </div>
          <BaseChart v-if="isLoggedIn && healthTrend.length" :option="heartRateOption" height="260px" />
          <div v-else class="chart-placeholder">
            <span>{{ isLoggedIn ? '暂无健康趋势记录' : '登录后展示真实趋势图表' }}</span>
          </div>
        </section>

        <section class="alert-section">
          <div class="panel-heading">
            <div>
              <span class="section-label">健康提醒</span>
              <h3>待关注事项</h3>
            </div>
            <el-tag v-if="isLoggedIn" round type="warning">{{ selectedNotifications.length }} 条</el-tag>
          </div>

          <div v-if="isLoggedIn && selectedNotifications.length" class="alert-list">
            <article
              v-for="alert in selectedNotifications"
              :key="alert.id"
              class="alert-item"
              :class="{ unread: !alert.read }"
            >
              <div class="alert-content">
                <div class="alert-title-row">
                  <strong>{{ alert.title }}</strong>
                  <el-tag size="small" :type="notificationLevelType(alert.level)">{{ alert.read ? '已读' : '未读' }}</el-tag>
                </div>
                <p>{{ alert.message }}</p>
                <span>{{ notificationTimeText(alert.createTime) }}</span>
              </div>
              <el-button v-if="!alert.read" link type="primary" @click.prevent="readNotification(alert)">标记已读</el-button>
            </article>
          </div>
          <div v-else class="empty-hint">
            {{ isLoggedIn ? '当前老人暂无健康提醒' : '登录后可查看异常提醒和处理状态' }}
          </div>
        </section>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import BaseChart from '@/components/chart/BaseChart.vue'
import { useUserStore } from '@/stores/user'
import {
  getElderlyStatus,
  getHealthTrend,
  getMyElderly,
  getNotifications,
  markNotificationRead,
} from '@/api/family'
import { notificationLevelType, notificationTimeText } from './familyNotificationsViewModel'
import { buildHeartRateTrendOption } from './health/trendChart'
import {
  buildHealthConcernAdvice,
  buildHealthMetricCards,
  filterNotificationsByElderly,
  healthDetailRoute,
  healthStatusText,
  latestRecordSummary,
} from './familyHealthOverviewViewModel'

const userStore = useUserStore()
const isLoggedIn = computed(() => !!localStorage.getItem('token') || !!userStore.token)
const loading = ref(false)
const elderlyList = ref([])
const selectedElderlyId = ref(null)
const healthStatus = ref(null)
const healthTrend = ref([])
const notifications = ref([])

const selectedElderly = computed(() =>
  elderlyList.value.find(item => item.id === selectedElderlyId.value) || null,
)
const healthCards = computed(() => buildHealthMetricCards(isLoggedIn.value ? healthStatus.value || {} : sampleHealthStatus))
const healthConcernAdvice = computed(() =>
  buildHealthConcernAdvice(isLoggedIn.value ? healthStatus.value || {} : sampleHealthStatus),
)
const heartRateOption = computed(() => buildHeartRateTrendOption(healthTrend.value))
const selectedNotifications = computed(() =>
  filterNotificationsByElderly(notifications.value, selectedElderlyId.value).slice(0, 4),
)

const sampleHealthStatus = {
  heartRate: 72,
  temperature: 36.4,
  bloodPressureHigh: 128,
  bloodPressureLow: 82,
  bloodOxygen: 98,
}

onMounted(() => {
  if (isLoggedIn.value) {
    loadInitialData()
  }
})

async function loadInitialData() {
  loading.value = true
  try {
    const [elderlyRes, notificationRes] = await Promise.all([
      getMyElderly(),
      getNotifications(),
    ])
    elderlyList.value = Array.isArray(elderlyRes.data) ? elderlyRes.data : []
    notifications.value = Array.isArray(notificationRes.data) ? notificationRes.data : []
    selectedElderlyId.value = elderlyList.value[0]?.id ?? null
    if (selectedElderlyId.value) {
      await loadSelectedHealth()
    }
  } catch (error) {
    ElMessage.error(error.message || '健康总览加载失败')
  } finally {
    loading.value = false
  }
}

async function loadSelectedHealth() {
  if (!selectedElderlyId.value) {
    healthStatus.value = null
    healthTrend.value = []
    return
  }
  const [statusRes, trendRes] = await Promise.all([
    getElderlyStatus(selectedElderlyId.value),
    getHealthTrend(selectedElderlyId.value, 'week'),
  ])
  healthStatus.value = statusRes.data || null
  healthTrend.value = Array.isArray(trendRes.data) ? trendRes.data : []
}

async function selectElderly(elderlyId) {
  if (elderlyId === selectedElderlyId.value) {
    return
  }
  selectedElderlyId.value = elderlyId
  loading.value = true
  try {
    await loadSelectedHealth()
  } catch (error) {
    ElMessage.error(error.message || '健康数据加载失败')
  } finally {
    loading.value = false
  }
}

async function readNotification(alert) {
  try {
    await markNotificationRead(alert.id)
    alert.read = true
    ElMessage.success('已标记为已读')
  } catch (error) {
    ElMessage.error(error.message || '通知状态更新失败')
  }
}
</script>

<style scoped>
.family-health {
  min-height: 100vh;
  color: #1a1a1a;
  background: #ffffff;
}

.hero-section {
  min-height: 420px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 6rem 2rem 4rem;
  text-align: center;
  background: linear-gradient(180deg, #ffffff 0%, #f7faf8 100%);
}

.eyebrow,
.section-label {
  margin: 0;
  color: #7a7a7a;
  font-size: 12px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
}

.hero-title {
  margin: 0.75rem 0 1rem;
  color: #1a1a1a;
  font-size: clamp(2.8rem, 6vw, 4.4rem);
  font-weight: 760;
  letter-spacing: -0.04em;
}

.hero-subtitle {
  max-width: 680px;
  margin: 0;
  color: #5f6672;
  font-size: clamp(1rem, 2vw, 1.2rem);
  line-height: 1.8;
}

.login-link {
  display: inline-flex;
  margin-top: 1.8rem;
  padding: 0.8rem 1.6rem;
  border-radius: 999px;
  color: #ffffff;
  background: #171a20;
  font-weight: 650;
  text-decoration: none;
}

.health-section {
  width: min(1180px, calc(100% - 48px));
  margin: 0 auto;
  padding: 4rem 0 6rem;
}

.overview-top {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 2rem;
}

.overview-top h2 {
  margin: 0.45rem 0;
  color: #171a20;
  font-size: clamp(2rem, 4vw, 3rem);
  letter-spacing: -0.03em;
}

.overview-top p {
  margin: 0;
  color: #6b7280;
}

.elderly-selector {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 0.75rem;
}

.elderly-chip {
  padding: 0.65rem 1rem;
  border: 1px solid #e1e8e4;
  border-radius: 999px;
  color: #43514c;
  background: #ffffff;
  cursor: pointer;
}

.elderly-chip.active {
  border-color: #171a20;
  color: #ffffff;
  background: #171a20;
}

.health-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 1rem;
  margin-bottom: 1.25rem;
}

.health-card {
  min-height: 150px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 1.5rem;
  padding: 1.35rem;
  border: 1px solid #edf1ee;
  border-radius: 1.1rem;
  color: inherit;
  background: #ffffff;
  text-decoration: none;
  box-shadow: 0 14px 36px rgba(23, 26, 32, 0.06);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.health-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 20px 42px rgba(23, 26, 32, 0.1);
}

.health-label {
  display: block;
  margin-bottom: 0.4rem;
  color: #7b8580;
  font-size: 13px;
}

.health-value {
  color: #171a20;
  font-size: clamp(1.8rem, 3vw, 2.5rem);
  font-weight: 760;
  letter-spacing: -0.04em;
}

.health-unit {
  margin-left: 0.3rem;
  color: #7b8580;
  font-size: 13px;
}

.health-status {
  width: fit-content;
  padding: 0.3rem 0.75rem;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 650;
}

.health-status.normal {
  color: #167347;
  background: #e8f7ef;
}

.health-status.warning {
  color: #9a5b00;
  background: #fff4dc;
}

.health-status.info {
  color: #59656f;
  background: #eef2f5;
}

.explain-panel {
  padding: 1.5rem;
  border: 1px solid #edf1ee;
  border-radius: 1.25rem;
  margin-bottom: 1.25rem;
  background: #ffffff;
  box-shadow: 0 14px 36px rgba(23, 26, 32, 0.06);
}

.advice-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1rem;
}

.advice-item {
  padding: 1rem;
  border: 1px solid #eceff2;
  border-radius: 0.75rem;
  background: #f8fafb;
}

.advice-item--warning {
  border-color: #f1d2bf;
  background: #fff8f3;
}

.advice-item strong {
  color: #1a1a1a;
}

.advice-item p {
  margin: 0.5rem 0 0;
  color: #626a73;
  line-height: 1.7;
}

.insight-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.3fr) minmax(320px, 0.7fr);
  gap: 1.25rem;
}

.chart-container,
.alert-section {
  padding: 1.5rem;
  border: 1px solid #edf1ee;
  border-radius: 1.25rem;
  background: #ffffff;
  box-shadow: 0 14px 36px rgba(23, 26, 32, 0.06);
}

.panel-heading {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1.25rem;
}

.panel-heading h3 {
  margin: 0.35rem 0 0;
  color: #171a20;
  font-size: 1.25rem;
}

.panel-heading > span {
  color: #7b8580;
  font-size: 13px;
}

.chart-placeholder,
.empty-hint {
  min-height: 220px;
  display: grid;
  place-items: center;
  border-radius: 0.9rem;
  color: #8a9691;
  background: linear-gradient(135deg, #f8fafb 0%, #eff5f1 100%);
}

.alert-list {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
}

.alert-item {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
  padding: 1rem;
  border: 1px solid #edf1ee;
  border-radius: 0.9rem;
  background: #fbfcfb;
}

.alert-item.unread {
  border-color: #f0d8a6;
  background: #fffaf0;
}

.alert-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
}

.alert-content {
  flex: 1;
}

.alert-content strong {
  color: #171a20;
}

.alert-content p {
  margin: 0.55rem 0;
  color: #4f5d57;
  line-height: 1.7;
}

.alert-content span {
  color: #8b9691;
  font-size: 12px;
}

@media (max-width: 1100px) {
  .health-grid,
  .insight-grid {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 768px) {
  .overview-top,
  .panel-heading {
    align-items: flex-start;
    flex-direction: column;
  }

  .elderly-selector {
    justify-content: flex-start;
  }

  .health-grid,
  .insight-grid {
    grid-template-columns: 1fr;
  }
}
</style>
