<template>
  <div class="health-detail">
    <section class="hero-section">
      <span class="hero-icon">📊</span>
      <h1 class="hero-title">健康趋势</h1>
      <p class="hero-subtitle">回顾历史数据，掌握健康规律</p>
    </section>
    <section class="content-section">
      <div class="chart-card">
        <h3>近30天健康数据汇总</h3>
        <div class="chart-placeholder">
          <span>健康趋势图表</span>
        </div>
      </div>
      <div class="summary-grid">
        <div class="summary-item">
          <span class="summary-icon">❤️</span>
          <span class="summary-label">平均心率</span>
          <span class="summary-value">72 次/分</span>
        </div>
        <div class="summary-item">
          <span class="summary-icon">🌡️</span>
          <span class="summary-label">平均体温</span>
          <span class="summary-value">36.5 °C</span>
        </div>
        <div class="summary-item">
          <span class="summary-icon">👟</span>
          <span class="summary-label">日均步数</span>
          <span class="summary-value">6,500 步</span>
        </div>
        <div class="summary-item">
          <span class="summary-icon">💤</span>
          <span class="summary-label">平均睡眠</span>
          <span class="summary-value">7.2 小时</span>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.health-detail {
  background: #ffffff;
  color: #1a1a1a;
  min-height: 100vh;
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
}
</style>
