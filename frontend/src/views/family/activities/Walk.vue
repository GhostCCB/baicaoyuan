<template>
  <div class="activity-detail">
    <section class="hero-section">
      <span class="hero-icon">🚶</span>
      <h1 class="hero-title">户外散步</h1>
      <p class="hero-subtitle">呼吸新鲜空气，享受阳光</p>
    </section>
    <section class="content-section">
      <div class="content-card">
        <h2>活动介绍</h2>
        <p>户外散步是一种简单而有效的锻炼方式。我们每天组织老人在公园或花园进行散步活动，呼吸新鲜空气，享受阳光，有益身心健康。</p>
      </div>
      <div class="info-grid">
        <div class="info-item">
          <span class="info-label">活动时间</span>
          <span class="info-value">每日 07:00-08:00</span>
        </div>
        <div class="info-item">
          <span class="info-label">活动地点</span>
          <span class="info-value">园区花园</span>
        </div>
        <div class="info-item">
          <span class="info-label">参与人数</span>
          <span class="info-value">自愿参加</span>
        </div>
        <div class="info-item">
          <span class="info-label">注意事项</span>
          <span class="info-value">注意安全，量力而行</span>
        </div>
      </div>
      <div class="placeholder-image">
        <span>户外散步活动照片</span>
      </div>
    </section>
  </div>
</template>

<style scoped>
.activity-detail {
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

.content-card {
  background: #f8fafb;
  border: 1px solid #f0f0f0;
  border-radius: 0.75rem;
  padding: 2rem;
  margin-bottom: 2rem;
}

.content-card h2 {
  font-size: 1.5rem;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 1rem;
}

.content-card p {
  font-size: 1rem;
  color: #666666;
  line-height: 1.8;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
  margin-bottom: 2rem;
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

.placeholder-image {
  height: 300px;
  background: linear-gradient(135deg, #f8fafb 0%, #e8f4ec 100%);
  border-radius: 0.75rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.placeholder-image span {
  font-size: 0.875rem;
  color: #aaaaaa;
}

@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
