<template>
  <div class="family-activities">
    <!-- Hero Section -->
    <section class="hero-section">
      <h1 class="hero-title">精彩活动</h1>
      <p class="hero-subtitle">让父母的晚年生活更加丰富多彩</p>
    </section>

    <!-- Activities Grid -->
    <section class="activities-section">
      <div class="activities-grid">
        <div class="activity-card" v-for="activity in activities" :key="activity.id">
          <div class="activity-image">
            <span>{{ activity.imagePlaceholder }}</span>
          </div>
          <div class="activity-content">
            <h3 class="activity-title">{{ activity.title }}</h3>
            <p class="activity-desc">{{ activity.description }}</p>
            <span class="activity-date">{{ activity.date }}</span>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
const activities = [
  {
    id: 1,
    title: '晨间太极班',
    description: '每天清晨的太极拳活动，帮助老人锻炼身体，修养心性',
    date: '每周一至周五 06:00',
    imagePlaceholder: '太极活动'
  },
  {
    id: 2,
    title: '书法交流课',
    description: '邀请书法大师指导，让老人在笔墨间感受中华文化魅力',
    date: '每周三 14:00',
    imagePlaceholder: '书法活动'
  },
  {
    id: 3,
    title: '健康讲座',
    description: '专业医生分享老年健康知识，解答养生疑惑',
    date: '每月第一个周六 10:00',
    imagePlaceholder: '健康讲座'
  },
  {
    id: 4,
    title: '生日会',
    description: '为当月生日的老人举办温馨的集体生日派对',
    date: '每月第二个周日 15:00',
    imagePlaceholder: '生日会'
  },
  {
    id: 5,
    title: '手工课堂',
    description: '折纸、剪纸、编织等手工艺活动，锻炼动手能力',
    date: '每周二、四 09:00',
    imagePlaceholder: '手工活动'
  },
  {
    id: 6,
    title: '棋牌娱乐',
    description: '麻将、象棋、扑克等休闲活动，增进老人间的友谊',
    date: '每日开放 14:00-17:00',
    imagePlaceholder: '棋牌活动'
  }
]
</script>

<style scoped>
.family-activities {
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

/* Activities Section */
.activities-section {
  padding: 6rem 2rem;
  max-width: 1400px;
  margin: 0 auto;
}

.activities-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 2rem;
}

.activity-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 0.5rem;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.activity-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.activity-image {
  height: 200px;
  background: linear-gradient(135deg, #f8fafb 0%, #e8f4ec 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.activity-image span {
  font-size: 0.875rem;
  color: #aaaaaa;
  letter-spacing: 0.1em;
}

.activity-content {
  padding: 1.5rem;
}

.activity-title {
  font-size: 1.25rem;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 0.75rem;
  letter-spacing: -0.01em;
}

.activity-desc {
  font-size: 0.875rem;
  color: #666666;
  line-height: 1.6;
  margin-bottom: 1rem;
}

.activity-date {
  font-size: 0.75rem;
  color: #00b864;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  font-weight: 500;
}

@media (max-width: 768px) {
  .activities-grid {
    grid-template-columns: 1fr;
  }

  .hero-section {
    height: 50vh;
    min-height: 300px;
  }
}
</style>
