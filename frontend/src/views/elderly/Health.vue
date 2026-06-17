<template>
  <div v-loading="loading" class="health-page">
    <section class="page-hero">
      <p class="eyebrow">我的健康</p>
      <h1>{{ healthStatusText(realtime.status) }}</h1>
      <p>{{ healthAdvice }}</p>
      <el-tag :type="healthStatusType(realtime.status)" size="large">
        {{ realtime.recordTime ? `最近同步 ${messageTimeText(realtime.recordTime)}` : '等待护工同步数据' }}
      </el-tag>
    </section>

    <section class="metric-grid" aria-label="关键健康指标">
      <article v-for="item in healthItems" :key="item.label" class="metric-card">
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
        <small>{{ item.hint }}</small>
      </article>
    </section>

    <section class="trend-card">
      <div class="trend-card__header">
        <div>
          <p class="eyebrow">趋势记录</p>
          <h2>最近健康记录</h2>
        </div>
        <div class="period-tabs" role="tablist" aria-label="健康趋势时间范围">
          <button
            v-for="period in periods"
            :key="period.value"
            type="button"
            :class="{ active: currentPeriod === period.value }"
            @click="changePeriod(period.value)"
          >
            {{ period.label }}
          </button>
        </div>
      </div>

      <div v-if="trend.length" class="trend-list">
        <article v-for="item in trend" :key="item.id || item.recordTime" class="trend-row">
          <div>
            <strong>{{ messageTimeText(item.recordTime) }}</strong>
            <span>心率 {{ item.heartRate ?? '--' }} 次/分 · 血压 {{ formatBloodPressure(item) }}</span>
          </div>
          <el-tag :type="healthStatusType(item.status)">
            {{ healthStatusText(item.status) }}
          </el-tag>
        </article>
      </div>
      <el-empty v-else description="暂无健康趋势记录" />
    </section>

    <section class="notice-card">
      <h2>温馨提醒</h2>
      <p>如果您觉得胸闷、头晕、摔倒或明显不舒服，请不要自己处理，请立即在“求助”页面联系护工。</p>
      <router-link to="/elderly/contact">去联系护工</router-link>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyHealth, getRealtimeHealth } from '@/api/elderly'
import {
  formatBloodOxygen,
  formatBloodPressure,
  healthAdviceText,
  healthStatusText,
  healthStatusType,
  messageTimeText,
  metricText,
} from './elderlyViewModel'

const loading = ref(false)
const realtime = ref({})
const trend = ref([])
const currentPeriod = ref('week')

const periods = [
  { label: '今日', value: 'day' },
  { label: '本周', value: 'week' },
  { label: '本月', value: 'month' },
]

const healthAdvice = computed(() => healthAdviceText(realtime.value))
const healthItems = computed(() => [
  { label: '心率', value: metricText(realtime.value.heartRate, '次/分'), hint: '正常范围约 60-100 次/分' },
  { label: '体温', value: metricText(realtime.value.temperature, '℃'), hint: '如发热请及时联系护工' },
  { label: '血压', value: formatBloodPressure(realtime.value), hint: '关注收缩压和舒张压' },
  { label: '血氧', value: formatBloodOxygen(realtime.value.bloodOxygen), hint: '血氧低于 95% 需关注' },
])

onMounted(loadHealth)

async function loadHealth() {
  loading.value = true
  try {
    const [realtimeRes, trendRes] = await Promise.all([
      getRealtimeHealth(),
      getMyHealth(currentPeriod.value),
    ])
    realtime.value = realtimeRes.data || {}
    trend.value = trendRes.data || []
  } catch (error) {
    ElMessage.error(error.message || '健康数据加载失败')
  } finally {
    loading.value = false
  }
}

async function changePeriod(period) {
  currentPeriod.value = period
  await loadHealth()
}
</script>

<style scoped>
.health-page {
  display: grid;
  gap: 24px;
}

.page-hero,
.metric-card,
.trend-card,
.notice-card {
  border-radius: 28px;
  background: #ffffff;
  box-shadow: 0 16px 36px rgba(31, 122, 77, 0.08);
}

.page-hero {
  display: grid;
  gap: 14px;
  padding: clamp(30px, 5vw, 50px);
}

.eyebrow {
  margin: 0;
  color: #1f7a4d;
  font-weight: 900;
  letter-spacing: 0.14em;
}

.page-hero h1,
.trend-card h2,
.notice-card h2 {
  margin: 0;
  color: #172622;
}

.page-hero h1 {
  font-size: clamp(2.2rem, 6vw, 4rem);
}

.page-hero p,
.metric-card small,
.trend-row span,
.notice-card p {
  color: #52615b;
  line-height: 1.8;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.metric-card {
  display: grid;
  gap: 8px;
  padding: 26px;
}

.metric-card span {
  color: #52615b;
  font-weight: 900;
}

.metric-card strong {
  color: #172622;
  font-size: clamp(1.8rem, 5vw, 2.7rem);
}

.trend-card,
.notice-card {
  padding: 26px;
}

.trend-card__header {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: flex-start;
}

.period-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.period-tabs button {
  min-height: 48px;
  padding: 0 18px;
  border: 2px solid #d8e8df;
  border-radius: 999px;
  background: #ffffff;
  color: #172622;
  font: inherit;
  font-weight: 900;
  cursor: pointer;
}

.period-tabs button.active {
  border-color: #1f7a4d;
  background: #1f7a4d;
  color: #ffffff;
}

.trend-list {
  display: grid;
  gap: 12px;
  margin-top: 22px;
}

.trend-row {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: center;
  border-radius: 20px;
  background: #f7faf8;
  padding: 18px;
}

.trend-row div {
  display: grid;
  gap: 6px;
}

.notice-card a {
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

@media (max-width: 760px) {
  .trend-card__header,
  .trend-row {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
