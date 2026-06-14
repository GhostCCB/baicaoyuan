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
        <span class="value-status normal">{{ loading ? '加载中' : temperatureStatus }}</span>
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

const { isLoggedIn, loading, healthStatus, selectedElderly } = useFamilyHealthStatus()

const temperatureStatus = computed(() => {
  const value = healthStatus.value?.temperature
  if (value === null || value === undefined) {
    return '暂无记录'
  }
  return value >= 36.1 && value <= 37.2 ? '正常' : '需关注'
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
