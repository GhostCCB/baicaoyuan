<template>
  <div class="activity-page">
    <!-- Hero -->
    <section class="activity-hero">
      <div class="activity-hero__content">
        <p class="activity-hero__eyebrow">晨 间 活 动</p>
        <h1 class="activity-hero__title">太极拳</h1>
        <p class="activity-hero__subtitle">修身养性，强身健体</p>
      </div>
      <div class="activity-hero__scroll">
        <span></span>
      </div>
    </section>

    <!-- 活动介绍 -->
    <section class="activity-section activity-section--dark">
      <div class="activity-layout">
        <div class="activity-text">
          <h2 class="activity-text__heading">以柔克刚，连绵不断</h2>
          <p class="activity-text__body">
            太极拳是中国传统武术瑰宝。我们每天清晨组织长者进行太极拳练习，
            在舒缓的动作中锻炼身体协调性，修养心性。无论是否有基础，都可以在
            专业指导下感受太极的魅力。
          </p>
        </div>
      </div>
    </section>

    <!-- 活动信息 -->
    <section class="activity-section">
      <div class="activity-layout">
        <div class="activity-stats">
          <div class="activity-stat">
            <span class="activity-stat__value">每天</span>
            <span class="activity-stat__label">06:00 - 07:30</span>
          </div>
          <div class="activity-stat">
            <span class="activity-stat__value">中心花园广场</span>
            <span class="activity-stat__label">活动地点</span>
          </div>
          <div class="activity-stat">
            <span class="activity-stat__value">约 30 人</span>
            <span class="activity-stat__label">参与规模</span>
          </div>
          <div class="activity-stat">
            <span class="activity-stat__value">张师傅</span>
            <span class="activity-stat__label">指导老师</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 活动场景 -->
    <section class="activity-media">
      <div class="activity-media__image">
        <span>太极拳活动现场</span>
      </div>
    </section>

    <!-- CTA -->
    <section class="activity-section activity-section--cta">
      <div class="activity-layout">
        <h2 class="activity-cta__heading">为家人报名参加</h2>
        <p class="activity-cta__body">登录后即可为父母报名太极拳活动</p>
        <div class="activity-cta__actions">
          <router-link to="/family/activities" class="tds-btn tcl-button tcl-button--outline-light">
            查看全部活动
          </router-link>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
</script>

<style scoped>
.activity-page {
  background: #000;
  color: #ffffff;
}

.activity-hero {
  position: relative;
  height: 100vh;
  min-height: 600px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-image: url('/images/activity-taiji-hero.jpg');
  background-size: cover;
  background-position: center 40%;
  text-align: center;
  overflow: hidden;
}

/* 深色遮罩 - 晨间绿色调 */
.activity-hero::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(8,28,18,0.58) 0%, rgba(0,0,0,0.72) 100%);
  z-index: 1;
}

.activity-hero__content {
  position: relative;
  z-index: 2;
  max-width: 680px;
  padding: 0 32px;
}

.activity-hero__eyebrow {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: 13px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.52);
  letter-spacing: 0.22em;
  text-transform: uppercase;
  margin: 0 0 20px 0;
}

.activity-hero__title {
  font-family: 'TDS', -apple-system, BlinkMacSystemFont, sans-serif;
  font-size: clamp(44px, 5.2vw, 72px);
  font-weight: 600;
  color: #ffffff;
  letter-spacing: -0.045em;
  line-height: 1.06;
  margin: 0 0 16px 0;
}

.activity-hero__subtitle {
  font-size: clamp(16px, 1.3vw, 20px);
  font-weight: 500;
  color: rgba(255, 255, 255, 0.72);
  letter-spacing: 0.01em;
  line-height: 1.5;
  margin: 0;
}

.activity-hero__scroll {
  position: absolute;
  bottom: 40px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 2;
}

.activity-hero__scroll span {
  display: block;
  width: 1px;
  height: 48px;
  background: rgba(255, 255, 255, 0.24);
  animation: scroll-line 2s ease-in-out infinite;
}

@keyframes scroll-line {
  0%, 100% { opacity: 0.24; }
  50% { opacity: 0.8; }
}

/* Section */
.activity-section {
  padding: clamp(80px, 12vh, 128px) 24px;
}

.activity-section--dark {
  background: #080c0a;
}

.activity-section--cta {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 70vh;
  text-align: center;
  background: linear-gradient(180deg, #0a0f0d 0%, #060a08 100%);
}

.activity-layout {
  max-width: 960px;
  margin: 0 auto;
}

/* Text block */
.activity-text {
  max-width: 720px;
  margin: 0 auto;
  text-align: center;
}

.activity-text__heading {
  font-family: 'TDS', -apple-system, BlinkMacSystemFont, sans-serif;
  font-size: clamp(28px, 3vw, 42px);
  font-weight: 600;
  color: #ffffff;
  letter-spacing: -0.04em;
  line-height: 1.18;
  margin: 0 0 24px 0;
}

.activity-text__body {
  font-size: clamp(15px, 1.2vw, 18px);
  font-weight: 500;
  color: rgba(255, 255, 255, 0.74);
  line-height: 1.75;
  margin: 0;
}

/* Stats grid */
.activity-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: clamp(32px, 6vw, 80px);
  text-align: center;
}

.activity-stat__value {
  display: block;
  font-family: -apple-system, BlinkMacSystemFont, sans-serif;
  font-size: clamp(18px, 1.8vw, 26px);
  font-weight: 600;
  color: #ffffff;
  letter-spacing: -0.03em;
  margin-bottom: 8px;
}

.activity-stat__label {
  display: block;
  font-size: 12px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.46);
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

/* Media */
.activity-media {
  width: 100%;
}

.activity-media__image {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  height: min(70vh, 560px);
  background-image: url('/images/activity-taiji-scene.jpg');
  background-size: cover;
  background-position: center;
  color: rgba(255, 255, 255, 0.18);
  font-size: clamp(18px, 2vw, 28px);
  font-weight: 500;
  letter-spacing: 0.06em;
  overflow: hidden;
}

.activity-media__image::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(8,28,18,0.4) 0%, rgba(0,0,0,0.65) 100%);
  z-index: 1;
}

.activity-media__image span {
  position: relative;
  z-index: 2;
}

/* CTA */
.activity-cta__heading {
  font-family: 'TDS', -apple-system, BlinkMacSystemFont, sans-serif;
  font-size: clamp(28px, 3.6vw, 48px);
  font-weight: 600;
  color: #ffffff;
  letter-spacing: -0.04em;
  margin: 0 0 16px 0;
}

.activity-cta__body {
  font-size: 17px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.64);
  margin: 0 0 36px 0;
}

.activity-cta__actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}

/* Buttons */
.tds-btn {
  display: inline-block;
  padding: 11px 24px;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
  border-radius: 4px;
  transition: all 0.3s ease;
  cursor: pointer;
  border: none;
  letter-spacing: 0.02em;
}

.tcl-button--outline-light {
  background: transparent;
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.4);
}

.tcl-button--outline-light:hover {
  background: rgba(255, 255, 255, 0.1);
  border-color: #ffffff;
}

@media (max-width: 640px) {
  .activity-stats {
    grid-template-columns: repeat(2, 1fr);
    gap: 40px 24px;
  }
}
</style>
