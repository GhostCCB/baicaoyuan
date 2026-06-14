<template>
  <div class="tesla-elderly-home">
    <!-- Section 1: 全屏Hero -->
    <section class="tesla-section">
      <div class="tesla-section-bg bg-hero-elderly"></div>
      <div class="tesla-section-content">
        <h1 class="tesla-title">百草园</h1>
        <p class="tesla-subtitle">让每一位长者都拥有温暖幸福的晚年</p>
        <div class="tesla-buttons">
          <router-link to="/elderly/health" class="tesla-btn tesla-btn--primary">查看今日状态</router-link>
          <a href="#features" class="tesla-btn tesla-btn--secondary">了解更多</a>
        </div>
      </div>
    </section>

    <!-- Section 2: 智慧健康 -->
    <section class="tesla-section">
      <div class="tesla-section-bg bg-health"></div>
      <div class="tesla-section-content">
        <h2 class="tesla-title">智慧健康监测</h2>
        <p class="tesla-subtitle">24小时实时守护，异常预警即时通知</p>
        <div class="tesla-buttons">
          <router-link to="/elderly/health" class="tesla-btn tesla-btn--primary">查看健康</router-link>
          <router-link to="/login" class="tesla-btn tesla-btn--secondary">预约体验</router-link>
        </div>
      </div>
    </section>

    <!-- Section 3: 丰富活动 -->
    <section class="tesla-section">
      <div class="tesla-section-bg bg-activity"></div>
      <div class="tesla-section-content">
        <h2 class="tesla-title">精彩活动</h2>
        <p class="tesla-subtitle">太极拳、书法、棋牌，让每一天都充实快乐</p>
        <div class="tesla-buttons">
          <router-link to="/elderly/activities" class="tesla-btn tesla-btn--primary">参与活动</router-link>
          <a href="#stats" class="tesla-btn tesla-btn--secondary">查看统计</a>
        </div>
      </div>
    </section>

    <!-- Section 4: 家属关怀 -->
    <section class="tesla-section">
      <div class="tesla-section-bg bg-care"></div>
      <div class="tesla-section-content">
        <h2 class="tesla-title">家属安心</h2>
        <p class="tesla-subtitle">随时了解老人动态，远程关怀不受距离限制</p>
        <div class="tesla-buttons">
          <router-link to="/family" class="tesla-btn tesla-btn--primary">家属入口</router-link>
          <router-link to="/elderly/companion" class="tesla-btn tesla-btn--secondary">AI陪伴</router-link>
        </div>
      </div>
    </section>

    <!-- Section 5: 联系我们 / CTA -->
    <section class="tesla-section" id="stats">
      <div class="tesla-section-bg bg-cta"></div>
      <div class="tesla-section-content">
        <h2 class="tesla-title">开启幸福晚年</h2>
        <p class="tesla-subtitle">欢迎来到百草园，开启温馨舒适的新生活</p>
        <div class="tesla-buttons">
          <router-link to="/login" class="tesla-btn tesla-btn--primary">预约参观</router-link>
          <router-link to="/elderly/contact" class="tesla-btn tesla-btn--secondary">联系我们</router-link>
        </div>
      </div>
    </section>

    <!-- 底部数据统计条 -->
    <section class="tesla-stats-bar" id="features">
      <div class="tesla-stats-container">
        <div class="tesla-stat-item">
          <span class="tesla-stat-number">500+</span>
          <span class="tesla-stat-label">服务长者</span>
        </div>
        <div class="tesla-stat-divider"></div>
        <div class="tesla-stat-item">
          <span class="tesla-stat-number">24/7</span>
          <span class="tesla-stat-label">健康监护</span>
        </div>
        <div class="tesla-stat-divider"></div>
        <div class="tesla-stat-item">
          <span class="tesla-stat-number">100+</span>
          <span class="tesla-stat-label">精彩活动</span>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
// Tesla风格老人首页 - 纯静态展示，无需数据请求
</script>

<style scoped>
/* Tesla风格首页 - 100vh全屏布局 */

.tesla-elderly-home {
  width: 100%;
  overflow-x: hidden;
}

/* ============================================
   全屏Section通用样式
   ============================================ */
.tesla-section {
  position: relative;
  height: 100vh;
  min-height: 600px;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding-bottom: 5rem;
  overflow: hidden;
}

.tesla-section-bg {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  z-index: 0;
}

/* 背景渐变占位（实际项目替换为高清产品摄影图） */
.bg-hero-elderly {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
}

.bg-health {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.bg-activity {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.bg-care {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.bg-cta {
  background: linear-gradient(135deg, #0f0c29 0%, #302b63 50%, #24243e 100%);
}

/* ============================================
   内容区
   ============================================ */
.tesla-section-content {
  position: relative;
  z-index: 1;
  text-align: center;
  padding: 0 2rem;
  max-width: 600px;
}

/* 大标题 */
.tesla-title {
  font-size: clamp(2.5rem, 6vw, 4rem);
  font-weight: 600;
  color: #FFFFFF;
  letter-spacing: -0.02em;
  margin-bottom: 0.75rem;
  text-shadow: 0 2px 20px rgba(0, 0, 0, 0.3);
}

/* 副标题 */
.tesla-subtitle {
  font-size: clamp(0.875rem, 2vw, 1.125rem);
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 2rem;
  font-weight: 400;
}

/* ============================================
   按钮组
   ============================================ */
.tesla-buttons {
  display: flex;
  gap: 1rem;
  justify-content: center;
  flex-wrap: wrap;
}

/* 主按钮（白底深色字） */
.tesla-btn--primary {
  display: inline-block;
  padding: 0.75rem 2.5rem;
  font-size: 0.875rem;
  font-weight: 500;
  color: #000000;
  background: #FFFFFF;
  border-radius: 0.25rem;
  text-decoration: none;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
  min-width: 140px;
}

.tesla-btn--primary:hover {
  background: rgba(255, 255, 255, 0.9);
  transform: scale(1.02);
}

/* 次要按钮（半透明白框） */
.tesla-btn--secondary {
  display: inline-block;
  padding: 0.75rem 2.5rem;
  font-size: 0.875rem;
  font-weight: 500;
  color: #FFFFFF;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 0.25rem;
  text-decoration: none;
  border: 1px solid rgba(255, 255, 255, 0.4);
  cursor: pointer;
  transition: all 0.3s ease;
  min-width: 140px;
}

.tesla-btn--secondary:hover {
  background: rgba(255, 255, 255, 0.25);
  border-color: rgba(255, 255, 255, 0.6);
  transform: scale(1.02);
}

/* ============================================
   底部统计条
   ============================================ */
.tesla-stats-bar {
  background: #f5f5f5;
  padding: 5rem 2rem;
}

.tesla-stats-container {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4rem;
  max-width: 1000px;
  margin: 0 auto;
  flex-wrap: wrap;
}

.tesla-stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.tesla-stat-number {
  font-size: clamp(2.5rem, 6vw, 4rem);
  font-weight: 600;
  color: #171717;
  letter-spacing: -0.02em;
}

.tesla-stat-label {
  font-size: 0.875rem;
  color: #737373;
  margin-top: 0.5rem;
  text-transform: uppercase;
  letter-spacing: 0.1em;
}

.tesla-stat-divider {
  width: 1px;
  height: 60px;
  background: #e5e5e5;
}

/* ============================================
   响应式适配
   ============================================ */
@media (max-width: 768px) {
  .tesla-section {
    padding-bottom: 4rem;
  }

  .tesla-buttons {
    flex-direction: column;
    align-items: center;
    gap: 0.75rem;
  }

  .tesla-btn--primary,
  .tesla-btn--secondary {
    width: 100%;
    max-width: 280px;
  }

  .tesla-stats-container {
    gap: 2rem;
  }

  .tesla-stat-divider {
    display: none;
  }
}
</style>
