<template>
  <div class="family-about">
    <!-- Hero Section -->
    <section class="hero-section">
      <h1 class="hero-title">关于我们</h1>
      <p class="hero-subtitle">用科技传递爱，用守护温暖家</p>
    </section>

    <!-- About Content -->
    <section class="about-section">
      <div class="about-content">
        <h2 class="section-title">百草园的使命</h2>
        <p class="section-text">
          百草园是一家专注于社区养老服务的创新型科技公司。我们致力于通过智能化手段，
          为老年人提供更加便捷、温馨的服务体验，让每一位老人都能安享幸福晚年。
        </p>
      </div>

      <!-- Values -->
      <div class="values-grid">
        <div class="value-card" v-for="value in values" :key="value.id">
          <div class="value-icon">{{ value.icon }}</div>
          <h3 class="value-title">{{ value.title }}</h3>
          <p class="value-desc">{{ value.description }}</p>
        </div>
      </div>

      <!-- Stats -->
      <div class="stats-row">
        <div class="stat-item">
          <span class="stat-number">{{ stats.served }}+</span>
          <span class="stat-label">服务老人</span>
        </div>
        <div class="stat-item">
          <span class="stat-number">{{ stats.centers }}+</span>
          <span class="stat-label">合作机构</span>
        </div>
        <div class="stat-item">
          <span class="stat-number">{{ stats.cities }}+</span>
          <span class="stat-label">覆盖城市</span>
        </div>
        <div class="stat-item">
          <span class="stat-number">{{ stats.satisfaction }}%</span>
          <span class="stat-label">满意度</span>
        </div>
      </div>

      <!-- Contact -->
      <div class="contact-section">
        <h2 class="section-title">联系我们</h2>
        <div class="contact-list">
          <div class="contact-item">
            <span class="contact-icon">📍</span>
            <span class="contact-text">北京市朝阳区百草园路88号</span>
          </div>
          <div class="contact-item">
            <span class="contact-icon">📞</span>
            <span class="contact-text">400-888-8888</span>
          </div>
          <div class="contact-item">
            <span class="contact-icon">✉️</span>
            <span class="contact-text">contact@baicaoyuan.com</span>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
const values = [
  {
    id: 1,
    icon: '💚',
    title: '用心守护',
    description: '每一个细节都倾注我们的爱心与关怀'
  },
  {
    id: 2,
    icon: '🔬',
    title: '科技赋能',
    description: '用先进科技提升养老服务的品质与效率'
  },
  {
    id: 3,
    icon: '🤝',
    title: '温暖陪伴',
    description: '让老人感受到家人般的温暖与陪伴'
  },
  {
    id: 4,
    icon: '🛡️',
    title: '安全保障',
    description: '全方位保障老人的健康与安全'
  }
]

const stats = {
  served: 10000,
  centers: 500,
  cities: 50,
  satisfaction: 98
}
</script>

<style scoped>
.family-about {
  background: #000;
  color: #ffffff;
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
  background: #000;
  text-align: center;
  padding: 2rem;
}

.hero-title {
  font-size: clamp(2.5rem, 6vw, 4rem);
  font-weight: 700;
  color: #ffffff;
  letter-spacing: -0.02em;
  margin-bottom: 1rem;
}

.hero-subtitle {
  font-size: clamp(1rem, 2vw, 1.25rem);
  color: rgba(255,255,255,0.6);
  font-weight: 400;
}

/* About Section */
.about-section {
  padding: 6rem 2rem;
  max-width: 1000px;
  margin: 0 auto;
}

.section-title {
  font-size: clamp(1.75rem, 4vw, 2.5rem);
  font-weight: 700;
  color: #ffffff;
  letter-spacing: -0.02em;
  margin-bottom: 1.5rem;
  text-align: center;
}

.section-text {
  font-size: 1.125rem;
  color: rgba(255,255,255,0.7);
  line-height: 1.8;
  text-align: center;
  margin-bottom: 4rem;
}

/* Values */
.values-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 2rem;
  margin-bottom: 4rem;
}

.value-card {
  background: #111;
  border: 1px solid rgba(255,255,255,0.1);
  border-radius: 0.75rem;
  padding: 2rem;
  text-align: center;
  transition: all 0.3s ease;
}

.value-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.5);
}

.value-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.value-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #ffffff;
  margin-bottom: 0.75rem;
}

.value-desc {
  font-size: 0.875rem;
  color: rgba(255,255,255,0.5);
  line-height: 1.6;
}

/* Stats */
.stats-row {
  display: flex;
  justify-content: center;
  gap: 4rem;
  padding: 3rem 0;
  border-top: 1px solid rgba(255,255,255,0.1);
  border-bottom: 1px solid rgba(255,255,255,0.1);
  margin-bottom: 4rem;
}

.stat-item {
  text-align: center;
}

.stat-number {
  display: block;
  font-size: 2.5rem;
  font-weight: 700;
  color: #00b864;
  letter-spacing: -0.02em;
  margin-bottom: 0.5rem;
}

.stat-label {
  font-size: 0.75rem;
  color: rgba(255,255,255,0.5);
  text-transform: uppercase;
  letter-spacing: 0.1em;
}

/* Contact */
.contact-section {
  text-align: center;
}

.contact-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  align-items: center;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.contact-icon {
  font-size: 1.5rem;
}

.contact-text {
  font-size: 1rem;
  color: rgba(255,255,255,0.7);
}

@media (max-width: 768px) {
  .stats-row {
    flex-wrap: wrap;
    gap: 2rem;
  }

  .stat-item {
    flex: 1 1 40%;
  }

  .values-grid {
    grid-template-columns: 1fr;
  }
}
</style>
