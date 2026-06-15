<template>
  <div class="health-detail">
    <AuthPrompt v-if="!isLoggedIn" description="该功能需要登录后才能查看，请先登录您的账号" />

    <template v-else>
    <section class="hero-section">
      <span class="hero-icon">👟</span>
      <h1 class="hero-title">步数统计</h1>
      <p class="hero-subtitle">每日运动量一目了然</p>
    </section>
    <section class="content-section">
      <div class="current-value">
        <span class="value-label">{{ healthStatus?.name || selectedElderly?.name || '长者' }} 今日步数</span>
        <span class="demo-pill">{{ stepSummary.sourceLabel }}</span>
        <div class="value-display">
          <span class="value-number">{{ stepSummary.value }}</span>
          <span class="value-unit">步</span>
        </div>
        <span class="value-status normal">{{ stepSummary.statusText }}</span>
        <p class="step-note">{{ stepSummary.note }}</p>
      </div>
      <div class="progress-card">
        <div class="progress-item">
          <span class="progress-label">距离</span>
          <span class="progress-value">{{ stepSummary.distanceText }}</span>
        </div>
        <div class="progress-item">
          <span class="progress-label">消耗热量</span>
          <span class="progress-value">{{ stepSummary.caloriesText }}</span>
        </div>
        <div class="progress-item">
          <span class="progress-label">活动时长</span>
          <span class="progress-value">{{ stepSummary.durationText }}</span>
        </div>
      </div>
      <div class="info-grid">
        <div class="info-item">
          <span class="info-label">日目标</span>
          <span class="info-value">8,000 步</span>
        </div>
        <div class="info-item">
          <span class="info-label">数据更新</span>
          <span class="info-value">{{ loading ? '加载中' : '等待设备接入' }}</span>
        </div>
      </div>
    </section>
    </template>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import AuthPrompt from '@/components/AuthPrompt.vue'
import { useFamilyHealthStatus } from './useFamilyHealthStatus'
import { buildStepDemoSummary } from '../familyHealthOverviewViewModel'

const { isLoggedIn, loading, healthStatus, selectedElderly } = useFamilyHealthStatus()
const stepSummary = computed(() => buildStepDemoSummary(healthStatus.value || {}))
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

.demo-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 24px;
  padding: 0 0.75rem;
  border-radius: 999px;
  color: #24594c;
  background: #e8f8ed;
  font-size: 0.75rem;
  font-weight: 700;
}

.value-number {
  font-size: 4rem;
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

.step-note {
  max-width: 480px;
  margin: 1rem auto 0;
  color: #69727c;
  line-height: 1.7;
}

.progress-card {
  background: #f8fafb;
  border: 1px solid #f0f0f0;
  border-radius: 0.75rem;
  padding: 1.5rem;
  display: flex;
  justify-content: space-around;
  margin-bottom: 2rem;
}

.progress-item {
  text-align: center;
}

.progress-label {
  display: block;
  font-size: 0.75rem;
  color: #888888;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  margin-bottom: 0.5rem;
}

.progress-value {
  font-size: 1.25rem;
  font-weight: 600;
  color: #1a1a1a;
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
  .progress-card {
    flex-direction: column;
    gap: 1rem;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
