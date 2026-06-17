<template>
  <div class="health-detail">
    <AuthPrompt v-if="!isLoggedIn" description="该功能需要登录后才能查看，请先登录您的账号" />

    <template v-else>
    <section class="hero-section">
      <span class="hero-icon">🌡️</span>
      <h1 class="hero-title">体温监测</h1>
      <p class="hero-subtitle">精准测量，守护健康</p>
    </section>
    <section class="content-section">
      <div class="current-value">
        <span class="value-label">当前体温</span>
        <div class="value-display">
          <span class="value-number">{{ formatValue(healthStatus?.temperature, '--') }}</span>
          <span class="value-unit">°C</span>
        </div>
        <span class="value-status" :class="metricState.level">{{ loading ? '加载中' : temperatureStatus }}</span>
        <div class="detail-meta">
          <span class="source-pill" :class="metricState.sourceType">{{ metricState.sourceLabel }}</span>
          <p>{{ metricState.note }}</p>
        </div>
      </div>
      <div class="info-grid">
        <div class="info-item">
          <span class="info-label">测量时间</span>
          <span class="info-value">{{ formatRecordTime(healthStatus?.recordTime) }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">正常范围</span>
          <span class="info-value">36.1-37.2 °C</span>
        </div>
        <div class="info-item">
          <span class="info-label">长者</span>
          <span class="info-value">{{ healthStatus?.name || selectedElderly?.name || '暂无' }}</span>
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
import {
  formatPercent,
  formatRecordTime,
  formatValue,
  useFamilyHealthStatus,
} from './useFamilyHealthStatus'
import { buildMetricDetailState } from '../familyHealthOverviewViewModel'

const { isLoggedIn, loading, healthStatus, selectedElderly } = useFamilyHealthStatus()
const metricState = computed(() => buildMetricDetailState('temperature', healthStatus.value || {}))

const temperatureStatus = computed(() => {
  return metricState.value.label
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
  gap: 0.25rem;
}

.value-number {
  font-size: 5rem;
  font-weight: 700;
  color: #1a1a1a;
  letter-spacing: -0.02em;
}

.value-unit {
  font-size: 2rem;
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

.value-status.warning {
  background: #fff3e0;
  color: #c46a00;
}

.value-status.info {
  background: #eef2f7;
  color: #69727c;
}

.detail-meta {
  max-width: 520px;
  margin: 1rem auto 0;
  color: #69727c;
  line-height: 1.7;
}

.detail-meta p {
  margin: 0.75rem 0 0;
}

.source-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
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
