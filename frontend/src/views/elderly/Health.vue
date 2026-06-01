<template>
  <div class="health-container">
    <div class="health-header">
      <h1 class="page-title">我的健康</h1>
      <p class="page-subtitle">实时监测 · 守护健康</p>
    </div>

    <!-- 实时数据 -->
    <section class="realtime-section">
      <div class="health-card" v-for="item in healthItems" :key="item.label">
        <div class="card-icon" :style="{ background: item.bg }">
          <span class="icon">{{ item.icon }}</span>
        </div>
        <div class="card-content">
          <p class="card-label">{{ item.label }}</p>
          <p class="card-value">
            {{ item.value }}
            <span class="card-unit">{{ item.unit }}</span>
          </p>
        </div>
      </div>
    </section>

    <!-- 趋势图表 -->
    <section class="chart-section">
      <h2 class="section-title">数据趋势</h2>
      <div class="period-tabs">
        <button
          v-for="period in periods"
          :key="period.value"
          :class="['period-tab', { active: currentPeriod === period.value }]"
          @click="currentPeriod = period.value"
        >
          {{ period.label }}
        </button>
      </div>
      <div ref="heartRateChartRef" class="chart-container"></div>
    </section>

    <!-- 健康建议 -->
    <section class="advice-section">
      <h2 class="section-title">健康建议</h2>
      <div class="advice-list">
        <div v-for="advice in healthAdvice" :key="advice.title" class="advice-card">
          <div class="advice-icon">{{ advice.icon }}</div>
          <div class="advice-content">
            <h3 class="advice-title">{{ advice.title }}</h3>
            <p class="advice-text">{{ advice.text }}</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'

const heartRateChartRef = ref(null)
const currentPeriod = ref('day')

const periods = [
  { label: '今日', value: 'day' },
  { label: '本周', value: 'week' },
  { label: '本月', value: 'month' },
]

const healthItems = ref([
  { label: '心率', value: '--', unit: '次/分', icon: '💓', bg: '#FEE2E2', key: 'heartRate' },
  { label: '体温', value: '--', unit: '°C', icon: '🌡️', bg: '#E0F2FE', key: 'temperature' },
  { label: '血氧', value: '--', unit: '%', icon: '🩸', bg: '#DCFCE7', key: 'bloodOxygen' },
  { label: '血压', value: '--', unit: 'mmHg', icon: '📊', bg: '#FEF3C7', key: 'bloodPressure' },
])

const healthAdvice = ref([
  { icon: '🚶', title: '适度运动', text: '建议每天进行30分钟的温和运动，如散步或太极拳。' },
  { icon: '🥗', title: '均衡饮食', text: '保持低盐低脂饮食，多摄入蔬菜水果和优质蛋白。' },
  { icon: '😴', title: '充足睡眠', text: '建议每晚保持7-8小时的睡眠时间。' },
])

function initChart() {
  if (!heartRateChartRef.value) return

  const chart = echarts.init(heartRateChartRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: ['08:00', '10:00', '12:00', '14:00', '16:00', '18:00'],
    },
    yAxis: {
      type: 'value',
      min: 50,
      max: 100,
    },
    series: [{
      data: [72, 75, 70, 73, 71, 68],
      type: 'line',
      smooth: true,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(220, 38, 38, 0.3)' },
          { offset: 1, color: 'rgba(220, 38, 38, 0.05)' },
        ]),
      },
      lineStyle: { color: '#DC2626', width: 2 },
      itemStyle: { color: '#DC2626' },
    }],
  }
  chart.setOption(option)
}

onMounted(() => {
  initChart()
})
</script>

<style scoped>
.health-container {
  padding: 64px 2rem 2rem;
  max-width: 800px;
  margin: 0 auto;
}

.health-header {
  text-align: center;
  padding: 2rem 0;
}

.page-title {
  font-size: 2.5rem;
  font-weight: 700;
  color: #171717;
  margin: 0;
}

.page-subtitle {
  font-size: 1.125rem;
  color: #737373;
  margin: 0.5rem 0 0;
}

.realtime-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
  margin-bottom: 2rem;
}

.health-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.25rem;
  background: #ffffff;
  border-radius: 1rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.card-icon {
  width: 56px;
  height: 56px;
  border-radius: 1rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon {
  font-size: 1.75rem;
}

.card-label {
  font-size: 0.875rem;
  color: #737373;
  margin: 0;
}

.card-value {
  font-size: 1.5rem;
  font-weight: 700;
  color: #171717;
  margin: 0.25rem 0 0;
}

.card-unit {
  font-size: 0.875rem;
  font-weight: 400;
  color: #737373;
}

.section-title {
  font-size: 1.5rem;
  font-weight: 700;
  color: #171717;
  margin: 0 0 1rem;
}

.chart-section {
  margin-bottom: 2rem;
}

.period-tabs {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1rem;
}

.period-tab {
  padding: 0.5rem 1.5rem;
  font-size: 1rem;
  color: #737373;
  background: transparent;
  border: 2px solid #E5E5E5;
  border-radius: 2rem;
  cursor: pointer;
  transition: all 0.3s;
}

.period-tab.active {
  color: #0051FF;
  border-color: #0051FF;
}

.chart-container {
  height: 250px;
  background: #ffffff;
  border-radius: 1rem;
  padding: 1rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.advice-section {
  margin-bottom: 2rem;
}

.advice-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.advice-card {
  display: flex;
  gap: 1rem;
  padding: 1.25rem;
  background: #ffffff;
  border-radius: 1rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.advice-icon {
  font-size: 2rem;
}

.advice-title {
  font-size: 1.125rem;
  font-weight: 600;
  color: #171717;
  margin: 0;
}

.advice-text {
  font-size: 1rem;
  color: #737373;
  margin: 0.5rem 0 0;
  line-height: 1.5;
}
</style>
