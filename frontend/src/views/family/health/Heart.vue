<template>
  <div class="health-detail">
    <AuthPrompt v-if="!isLoggedIn" description="该功能需要登录后才能查看，请先登录您的账号" />

    <template v-else>
    <section class="hero-section">
      <span class="hero-icon">❤️</span>
      <h1 class="hero-title">实时心率</h1>
      <p class="hero-subtitle">全天候守护您的心脏健康</p>
    </section>
    <section class="content-section">
      <div class="current-value">
        <span class="value-label">当前心率</span>
        <div class="value-display">
          <span class="value-number">{{ formatValue(healthStatus?.heartRate, '--') }}</span>
          <span class="value-unit">次/分</span>
        </div>
        <span class="value-status normal">{{ loading ? '加载中' : formatHealthLabel(healthStatus?.healthStatus) }}</span>
      </div>
      <div class="chart-card">
        <h3>{{ healthStatus?.name || selectedElderly?.name || '长者' }} 今日心率趋势</h3>
        <BaseChart v-if="healthTrend.length" :option="heartRateOption" height="240px" />
        <div v-else class="chart-placeholder">
          <span>{{ loading ? '正在同步健康趋势...' : '暂无心率记录' }}</span>
        </div>
      </div>
      <div class="info-grid">
        <div class="info-item">
          <span class="info-label">测量时间</span>
          <span class="info-value">{{ formatRecordTime(healthStatus?.recordTime) }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">正常范围</span>
          <span class="info-value">60-100 次/分</span>
        </div>
        <div class="info-item">
          <span class="info-label">血压</span>
          <span class="info-value">{{ bloodPressureText }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">血氧</span>
          <span class="info-value">{{ formatPercent(healthStatus?.bloodOxygen) }}</span>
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
  formatHealthLabel,
  formatPercent,
  formatRecordTime,
  formatValue,
  useFamilyHealthStatus,
} from './useFamilyHealthStatus'
import { buildHeartRateTrendOption } from './trendChart'

const { isLoggedIn, loading, healthStatus, healthTrend, selectedElderly } = useFamilyHealthStatus()
const heartRateOption = computed(() => buildHeartRateTrendOption(healthTrend.value))

const bloodPressureText = computed(() => {
  if (!healthStatus.value?.bloodPressureHigh || !healthStatus.value?.bloodPressureLow) {
    return '--/-- mmHg'
  }
  return `${healthStatus.value.bloodPressureHigh}/${healthStatus.value.bloodPressureLow} mmHg`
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
  max-width: 800px;
  margin: 0 auto;
  padding: 4rem 2rem;
}

.current-value {
  background: #f8fafb;
  border: 1px solid #f0f0f0;
  border-radius: 1rem;
  padding: 2.5rem;
  text-align: center;
  margin-bottom: 2rem;
}

.value-label {
  display: block;
  font-size: 0.875rem;
  color: #888888;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  margin-bottom: 1rem;
}

.value-display {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 0.5rem;
}

.value-number {
  font-size: 5rem;
  font-weight: 700;
  color: #1a1a1a;
  letter-spacing: -0.02em;
}

.value-unit {
  font-size: 1.5rem;
  color: #888888;
}

.value-status {
  display: inline-block;
  padding: 0.25rem 1rem;
  border-radius: 1rem;
  font-size: 0.875rem;
  font-weight: 500;
  margin-top: 1rem;
}

.value-status.normal {
  background: #e8f8ed;
  color: #00b864;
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
  height: 200px;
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

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
}

.info-item {
  background: #f8fafb;
  border: 1px solid #f0f0f0;
  border-radius: 0.5rem;
  padding: 1.25rem;
}

.info-label {
  display: block;
  font-size: 0.75rem;
  color: #888888;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  margin-bottom: 0.5rem;
}

.info-value {
  font-size: 1.125rem;
  font-weight: 600;
  color: #1a1a1a;
}

@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
