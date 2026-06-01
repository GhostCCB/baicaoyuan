<template>
  <div class="family-health">
    <!-- Hero Section -->
    <section class="hero-section">
      <h1 class="hero-title">健康监测</h1>
      <p class="hero-subtitle">实时守护父母的健康状况</p>
    </section>

    <!-- Health Data Cards -->
    <section class="health-section">
      <div class="health-grid">
        <div class="health-card" v-for="item in healthData" :key="item.id">
          <div class="health-icon">{{ item.icon }}</div>
          <div class="health-info">
            <span class="health-label">{{ item.label }}</span>
            <span class="health-value">{{ item.value }}</span>
            <span class="health-unit">{{ item.unit }}</span>
          </div>
          <div class="health-status" :class="item.status">
            {{ item.statusText }}
          </div>
        </div>
      </div>

      <!-- Chart Placeholder -->
      <div class="chart-container">
        <h3 class="chart-title">近7天健康趋势</h3>
        <div class="chart-placeholder">
          <span>健康数据趋势图表</span>
        </div>
      </div>

      <!-- Alert Section -->
      <div class="alert-section" v-if="alerts.length > 0">
        <h3 class="alert-title">健康提醒</h3>
        <div class="alert-list">
          <div class="alert-item" v-for="alert in alerts" :key="alert.id" :class="alert.type">
            <span class="alert-icon">{{ alert.icon }}</span>
            <div class="alert-content">
              <span class="alert-message">{{ alert.message }}</span>
              <span class="alert-time">{{ alert.time }}</span>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
const healthData = [
  {
    id: 1,
    icon: '❤️',
    label: '心率',
    value: '72',
    unit: '次/分',
    status: 'normal',
    statusText: '正常'
  },
  {
    id: 2,
    icon: '🩸',
    label: '血压',
    value: '128/82',
    unit: 'mmHg',
    status: 'normal',
    statusText: '正常'
  },
  {
    id: 3,
    icon: '💤',
    label: '睡眠',
    value: '7.5',
    unit: '小时',
    status: 'normal',
    statusText: '良好'
  },
  {
    id: 4,
    icon: '🌡️',
    label: '体温',
    value: '36.4',
    unit: '°C',
    status: 'normal',
    statusText: '正常'
  }
]

const alerts = [
  {
    id: 1,
    icon: '✅',
    type: 'success',
    message: '今日运动目标已完成',
    time: '10:30'
  },
  {
    id: 2,
    icon: '💊',
    type: 'info',
    message: '提醒：按时服用降压药',
    time: '08:00'
  }
]
</script>

<style scoped>
.family-health {
  background: #ffffff;
  color: #1a1a1a;
  min-height: 100vh;
}

/* Hero Section */
.hero-section {
  height: 60vh;
  min-height: 400px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(180deg, #ffffff 0%, #f8fafb 100%);
  text-align: center;
  padding: 2rem;
}

.hero-title {
  font-size: clamp(2.5rem, 6vw, 4rem);
  font-weight: 700;
  color: #1a1a1a;
  letter-spacing: -0.02em;
  margin-bottom: 1rem;
}

.hero-subtitle {
  font-size: clamp(1rem, 2vw, 1.25rem);
  color: #666666;
  font-weight: 400;
}

/* Health Section */
.health-section {
  padding: 4rem 2rem;
  max-width: 1200px;
  margin: 0 auto;
}

.health-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1.5rem;
  margin-bottom: 3rem;
}

.health-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 0.75rem;
  padding: 1.5rem;
  display: flex;
  align-items: center;
  gap: 1rem;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.health-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.health-icon {
  font-size: 2.5rem;
}

.health-info {
  flex: 1;
}

.health-label {
  display: block;
  font-size: 0.75rem;
  color: #888888;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  margin-bottom: 0.25rem;
}

.health-value {
  font-size: 1.75rem;
  font-weight: 700;
  color: #1a1a1a;
  letter-spacing: -0.02em;
}

.health-unit {
  font-size: 0.875rem;
  color: #888888;
  margin-left: 0.25rem;
}

.health-status {
  padding: 0.25rem 0.75rem;
  border-radius: 1rem;
  font-size: 0.75rem;
  font-weight: 500;
}

.health-status.normal {
  background: #e8f8ed;
  color: #00b864;
}

.health-status.warning {
  background: #fff8e1;
  color: #f5a623;
}

.health-status.danger {
  background: #ffebee;
  color: #f44336;
}

/* Chart */
.chart-container {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 0.75rem;
  padding: 1.5rem;
  margin-bottom: 3rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.chart-title {
  font-size: 1.125rem;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 1.5rem;
}

.chart-placeholder {
  height: 250px;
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

/* Alert Section */
.alert-section {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 0.75rem;
  padding: 1.5rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.alert-title {
  font-size: 1.125rem;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 1rem;
}

.alert-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.alert-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  background: #f8fafb;
  border-radius: 0.5rem;
}

.alert-icon {
  font-size: 1.5rem;
}

.alert-content {
  flex: 1;
}

.alert-message {
  display: block;
  font-size: 0.875rem;
  color: #1a1a1a;
}

.alert-time {
  display: block;
  font-size: 0.75rem;
  color: #aaaaaa;
  margin-top: 0.25rem;
}

@media (max-width: 768px) {
  .health-grid {
    grid-template-columns: 1fr;
  }
}
</style>
