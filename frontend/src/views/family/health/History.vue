<template>
  <div class="health-detail">
    <AuthPrompt v-if="!isLoggedIn" description="该功能需要登录后才能查看，请先登录您的账号" />

    <template v-else>
    <section class="hero-section">
      <span class="hero-icon">📊</span>
      <h1 class="hero-title">健康趋势</h1>
      <p class="hero-subtitle">回顾历史数据，掌握健康规律</p>
    </section>
    <section class="content-section">
      <div class="chart-card">
        <h3>{{ healthStatus?.name || selectedElderly?.name || '长者' }} 最新健康数据汇总</h3>
        <BaseChart v-if="healthTrend.length" :option="heartRateOption" height="300px" />
        <div v-else class="chart-placeholder">
          <span>{{ loading ? '正在同步健康数据...' : '暂无连续健康记录' }}</span>
        </div>
      </div>
      <div class="summary-grid">
        <div class="summary-item">
          <span class="summary-icon">❤️</span>
          <span class="summary-label">最新心率</span>
          <span class="summary-value">{{ formatValue(healthStatus?.heartRate, '--') }} 次/分</span>
        </div>
        <div class="summary-item">
          <span class="summary-icon">🌡️</span>
          <span class="summary-label">最新体温</span>
          <span class="summary-value">{{ formatValue(healthStatus?.temperature, '--') }} °C</span>
        </div>
        <div class="summary-item">
          <span class="summary-icon">👟</span>
          <span class="summary-label">血压</span>
          <span class="summary-value">{{ bloodPressureText }}</span>
        </div>
        <div class="summary-item">
          <span class="summary-icon">💤</span>
          <span class="summary-label">记录时间</span>
          <span class="summary-value">{{ formatRecordTime(healthStatus?.recordTime) }}</span>
        </div>
      </div>
      <div class="detail-note-panel">
        <div>
          <span class="summary-label">血压状态</span>
          <strong>{{ pressureState.label }}</strong>
          <p>{{ pressureState.note }}</p>
        </div>
        <span class="source-pill" :class="pressureState.sourceType">{{ pressureState.sourceLabel }}</span>
      </div>
      <div class="trend-table-card" v-if="trendRows.length">
        <h3>近 7 天记录</h3>
        <div class="trend-row trend-row--head">
          <span>时间</span>
          <span>心率</span>
          <span>体温</span>
          <span>血压</span>
          <span>血氧</span>
          <span>状态</span>
        </div>
        <div class="trend-row" v-for="row in trendRows" :key="row.time">
          <span>{{ row.time }}</span>
          <span>{{ row.heartRate }}</span>
          <span>{{ row.temperature }}</span>
          <span>{{ row.bloodPressure }}</span>
          <span>{{ row.bloodOxygen }}</span>
          <span>{{ row.status }}</span>
        </div>
      </div>
    </section>
    </template>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import AuthPrompt from '@/components/AuthPrompt.vue'
import BaseChart from '@/components/chart/BaseChart.vue'
import {
  formatRecordTime,
  formatValue,
  useFamilyHealthStatus,
} from './useFamilyHealthStatus'
import { buildHealthTrendRows, buildHeartRateTrendOption } from './trendChart'
import { buildMetricDetailState } from '../familyHealthOverviewViewModel'

const { isLoggedIn, loading, healthStatus, healthTrend, selectedElderly } = useFamilyHealthStatus()
const heartRateOption = computed(() => buildHeartRateTrendOption(healthTrend.value))
const trendRows = computed(() => buildHealthTrendRows(healthTrend.value))
const pressureState = computed(() => buildMetricDetailState('bloodPressure', healthStatus.value || {}))

const bloodPressureText = computed(() => {
  if (!healthStatus.value?.bloodPressureHigh || !healthStatus.value?.bloodPressureLow) {
    return '--/--'
  }
  return `${healthStatus.value.bloodPressureHigh}/${healthStatus.value.bloodPressureLow}`
})
</script>

<style scoped>
.health-detail {
  background: #ffffff;
  color: #1a1a1a;
  min-height: 100vh;
}

.auth-prompt-overlay {
  background: #ffffff;
}

.hero-section {
  height: 50vh;
  min-height: 350px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(180deg, #ffffff 0%, #f8fafb 100%);
  text-align: center;
  padding: 2rem;
}

.hero-icon {
  font-size: 5rem;
  margin-bottom: 1rem;
}

.hero-title {
  font-size: clamp(2.5rem, 6vw, 4rem);
  font-weight: 700;
  color: #1a1a1a;
  letter-spacing: -0.02em;
  margin-bottom: 0.5rem;
}

.hero-subtitle {
  font-size: 1.25rem;
  color: #666666;
}

.content-section {
  max-width: 1000px;
  margin: 0 auto;
  padding: 4rem 2rem;
}

.chart-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 0.75rem;
  padding: 1.5rem;
  margin-bottom: 2rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.chart-card h3 {
  font-size: 1.125rem;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 1rem;
}

.chart-placeholder {
  height: 300px;
  background: linear-gradient(135deg, #f8fafb 0%, #f0f4f8 100%);
  border-radius: 0.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-placeholder span {
  font-size: 0.875rem;
  color: #aaaaaa;
}

.trend-table-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 0.75rem;
  padding: 1.5rem;
  margin-top: 2rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.trend-table-card h3 {
  margin-bottom: 1rem;
  font-size: 1.125rem;
  color: #1a1a1a;
}

.trend-row {
  display: grid;
  grid-template-columns: 1.4fr repeat(5, 1fr);
  gap: 1rem;
  padding: 0.85rem 0;
  border-bottom: 1px solid #f2f2f2;
  color: #444444;
  font-size: 0.9rem;
}

.trend-row--head {
  color: #888888;
  font-size: 0.75rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1rem;
}

.summary-item {
  background: #f8fafb;
  border: 1px solid #f0f0f0;
  border-radius: 0.75rem;
  padding: 1.5rem;
  text-align: center;
}

.detail-note-panel {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
  margin-top: 1rem;
  padding: 1.5rem;
  border: 1px solid #e7ebef;
  border-radius: 0.75rem;
  background: #f8fafb;
}

.detail-note-panel strong {
  display: block;
  margin: 0.35rem 0;
  color: #171a20;
  font-size: 1.15rem;
}

.detail-note-panel p {
  margin: 0;
  color: #69727c;
  line-height: 1.7;
}

.source-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
  min-height: 24px;
  padding: 0 0.75rem;
  border-radius: 999px;
  font-size: 0.75rem;
  font-weight: 700;
}

.source-pill.success {
  color: #24594c;
  background: #e8f8ed;
}

.source-pill.info {
  color: #375a7f;
  background: #eaf2ff;
}

.source-pill.warning {
  color: #805600;
  background: #fff5d6;
}

.summary-icon {
  font-size: 2rem;
  display: block;
  margin-bottom: 0.75rem;
}

.summary-label {
  display: block;
  font-size: 0.75rem;
  color: #888888;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  margin-bottom: 0.5rem;
}

.summary-value {
  font-size: 1.25rem;
  font-weight: 600;
  color: #1a1a1a;
}

@media (max-width: 768px) {
  .summary-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .detail-note-panel {
    flex-direction: column;
  }
}
</style>
