<template>
  <div class="tesla-activity">
    <!-- Hero Section - 对标首页 .tcl-hero -->
    <section class="tcl-hero">
      <div class="tcl-hero__media">
        <img class="tcl-hero__image" src="/images/activity-taiji-hero.jpg" alt="太极拳" />
        <div class="tcl-hero__shade"></div>
      </div>
      <div class="tcl-hero__content">
        <p class="tcl-hero__eyebrow">晨 间 活 动</p>
        <h1 class="tcl-hero__heading">太极拳</h1>
        <p class="tcl-hero__subcopy">修身养性，强身健体</p>
      </div>
      <div class="tcl-hero__end">
        <section class="tcl-badges">
          <section class="tcl-badge">
            <div class="tcl-badge__copy">
              <span class="tcl-badge__number">每天</span>
            </div>
            <p class="tcl-badge__label">06:00 – 07:30</p>
          </section>
          <section class="tcl-badge">
            <div class="tcl-badge__copy">
              <span class="tcl-badge__number">花园广场</span>
            </div>
            <p class="tcl-badge__label">活动地点</p>
          </section>
          <section class="tcl-badge">
            <div class="tcl-badge__copy">
              <span class="tcl-badge__number">张师傅</span>
            </div>
            <p class="tcl-badge__label">指导老师</p>
          </section>
        </section>
      </div>
    </section>

    <!-- 活动介绍 - 对标首页 .tcl-text-panel -->
    <section class="tcl-text-panel">
      <div class="tcl-text-panel__inner">
        <h2 class="tcl-text-panel__title">以柔克刚，连绵不断</h2>
        <div class="tcl-text-panel__body">
          <p>太极拳是中国传统武术瑰宝。我们每天清晨组织长者进行太极拳练习，在舒缓的动作中锻炼身体协调性，修养心性。无论是否有基础，都可以在专业指导下感受太极的魅力。</p>
          <div class="tcl-text-panel__tags">
            <span>修身养性</span>
            <span>强身健体</span>
            <span>专业指导</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 场景展示 - 对标首页 .tcl-feature-block -->
    <section class="tcl-story">
      <article class="tcl-feature-block">
        <figure class="tcl-feature-media">
          <img class="tcl-feature-media__image" src="/images/activity-taiji-scene.jpg" alt="太极拳活动现场" />
        </figure>
        <div class="tcl-feature-copy">
          <h3 class="tcl-feature-copy__title">清晨花园，太极之约</h3>
          <div class="tcl-feature-copy__body">
            <p>每天清晨，长者们迎着朝阳，在花园广场上悠然起势。张师傅耐心指导每一个动作，帮助学员在呼吸吐纳间感受身心的和谐统一。</p>
            <a href="#" class="tds-link">了解更多</a>
          </div>
        </div>
      </article>
    </section>

    <!-- CTA - 对标首页 .tcl-section--cta -->
    <section class="tcl-cta">
      <div class="tcl-cta__inner">
        <h2 class="tcl-cta__heading">为家人报名参加</h2>
        <p class="tcl-cta__body">登录后即可为父母报名太极拳活动</p>
        <div class="tcl-cta__actions">
          <router-link to="/family/activities" class="tds-btn tcl-btn-outline">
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
/* ==================== 对标首页 Tesla UI 设计系统 ==================== */

.tesla-activity {
  --tds-white: #ffffff;
  font-family: 'TDS', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  background: #000;
  color: var(--tds-white);
}

/* ==================== Hero ==================== */
.tcl-hero {
  position: relative;
  width: 100%;
  height: 100vh;
  min-height: 600px;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  overflow: hidden;
  background: #111;
}

.tcl-hero__media {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.tcl-hero__image {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover;
  object-position: center 30%;
}

.tcl-hero__shade {
  position: absolute;
  inset: 0;
  pointer-events: none;
  background:
    linear-gradient(180deg, rgba(12,18,16,0.5) 0%, rgba(12,18,16,0.14) 34%, rgba(8,18,16,0.68) 100%),
    radial-gradient(circle at 50% 18%, rgba(255,255,255,0.12), transparent 32%);
}

.tcl-hero__content {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 620px;
  padding: clamp(128px, 21vh, 172px) 24px 0;
  text-align: center;
}

.tcl-hero__eyebrow {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: 13px;
  font-weight: 600;
  color: rgba(255,255,255,0.52);
  letter-spacing: 0.22em;
  text-transform: uppercase;
  margin: 0 0 20px 0;
  text-shadow: 0 2px 14px rgba(0,0,0,0.4);
}

.tcl-hero__heading {
  font-family: 'TDS', -apple-system, BlinkMacSystemFont, sans-serif;
  font-size: clamp(36px, 3.7vw, 52px);
  font-weight: 600;
  color: var(--tds-white);
  letter-spacing: -0.045em;
  line-height: 1.04;
  margin: 0 0 10px 0;
  text-shadow: 0 2px 18px rgba(0,0,0,0.38);
}

.tcl-hero__subcopy {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: clamp(16px, 1.25vw, 19px);
  font-weight: 500;
  color: rgba(255,255,255,0.9);
  line-height: 1.36;
  margin: 0;
  letter-spacing: 0.01em;
  text-shadow: 0 2px 14px rgba(0,0,0,0.4);
}

/* Hero badges */
.tcl-hero__end {
  position: absolute;
  left: 50%;
  bottom: clamp(56px, 9vh, 88px);
  z-index: 10;
  width: min(780px, calc(100% - 64px));
  transform: translateX(-50%);
}

.tcl-badges {
  display: flex;
  justify-content: space-between;
  gap: clamp(36px, 8vw, 104px);
}

.tcl-badge {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 156px;
  color: var(--tds-white);
  text-shadow: 0 2px 18px rgba(0,0,0,0.42);
}

.tcl-badge__copy {
  margin-bottom: 6px;
}

.tcl-badge__number {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: clamp(27px, 2.85vw, 39px);
  font-weight: 600;
  color: var(--tds-white);
  letter-spacing: -0.04em;
  line-height: 1.12;
}

.tcl-badge__label {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: 13px;
  font-weight: 600;
  color: rgba(255,255,255,0.88);
  letter-spacing: 0.06em;
  margin: 0;
  line-height: 1.4;
}

/* ==================== Text Panel ==================== */
.tcl-text-panel {
  width: 100%;
  padding: clamp(64px, 9vh, 104px) 24px clamp(56px, 8vh, 92px);
  background: #000;
  color: var(--tds-white);
}

.tcl-text-panel__inner {
  width: min(1120px, calc(100vw - clamp(180px, 18vw, 340px)));
  display: grid;
  grid-template-columns: minmax(240px, 0.82fr) minmax(360px, 1.18fr);
  gap: clamp(48px, 6vw, 86px);
  margin: 0 auto;
  align-items: start;
}

.tcl-text-panel__title {
  color: var(--tds-white);
  font-size: clamp(28px, 2.65vw, 42px);
  font-weight: 650;
  letter-spacing: -0.045em;
  line-height: 1.14;
  margin: 0;
}

.tcl-text-panel__body {
  color: rgba(255,255,255,0.82);
  font-size: clamp(15px, 1.15vw, 18px);
  font-weight: 500;
  letter-spacing: 0.01em;
  line-height: 1.7;
}

.tcl-text-panel__body p {
  margin: 0;
}

.tcl-text-panel__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 28px;
}

.tcl-text-panel__tags span {
  display: inline-flex;
  align-items: center;
  min-height: 34px;
  padding: 0 14px;
  border: 1px solid rgba(255,255,255,0.18);
  border-radius: 999px;
  background: rgba(255,255,255,0.06);
  color: rgba(255,255,255,0.76);
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.04em;
}

/* ==================== Story / Feature Block ==================== */
.tcl-story {
  width: 100%;
  background: #000;
  padding: 0 0 clamp(72px, 10vh, 112px);
}

.tcl-feature-block {
  width: 100%;
}

.tcl-feature-media {
  width: min(1120px, calc(100vw - clamp(180px, 18vw, 340px)));
  aspect-ratio: 16 / 9.1;
  margin: 0 auto;
  border: 0;
  border-radius: 10px;
  overflow: hidden;
  background: #111;
}

.tcl-feature-media__image {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover;
  object-position: center center;
}

.tcl-feature-copy {
  width: min(1120px, calc(100vw - clamp(180px, 18vw, 340px)));
  display: grid;
  grid-template-columns: minmax(240px, 0.82fr) minmax(360px, 1.18fr);
  gap: clamp(48px, 6vw, 86px);
  margin: clamp(38px, 5vh, 56px) auto 0;
  align-items: start;
}

.tcl-feature-copy__title {
  color: var(--tds-white);
  font-size: clamp(24px, 2.35vw, 36px);
  font-weight: 650;
  letter-spacing: -0.045em;
  line-height: 1.16;
  margin: 0;
}

.tcl-feature-copy__body {
  color: rgba(255,255,255,0.82);
  font-size: clamp(15px, 1.15vw, 18px);
  font-weight: 500;
  letter-spacing: 0.01em;
  line-height: 1.65;
}

.tcl-feature-copy__body p {
  margin: 0;
}

.tds-link {
  display: inline-block;
  color: var(--tds-white);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  margin-top: 22px;
  padding-bottom: 4px;
  border-bottom: 1px solid rgba(255,255,255,0.36);
  transition: border-color 0.3s ease;
}

.tds-link:hover {
  border-bottom-color: var(--tds-white);
}

/* ==================== CTA ==================== */
.tcl-cta {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 78vh;
  text-align: center;
  background: linear-gradient(180deg, #0a0f0d 0%, #060a08 100%);
  padding: 0 24px;
}

.tcl-cta__inner {
  max-width: 700px;
  margin: 0 auto;
}

.tcl-cta__heading {
  font-family: 'TDS', -apple-system, BlinkMacSystemFont, sans-serif;
  font-size: clamp(28px, 3.6vw, 48px);
  font-weight: 600;
  color: var(--tds-white);
  letter-spacing: -0.04em;
  margin: 0 0 16px 0;
}

.tcl-cta__body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: 17px;
  font-weight: 500;
  color: rgba(255,255,255,0.64);
  margin: 0 0 36px 0;
}

.tcl-cta__actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}

/* Button */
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

.tcl-btn-outline {
  background: transparent;
  color: var(--tds-white);
  border: 1px solid rgba(255,255,255,0.4);
}

.tcl-btn-outline:hover {
  background: rgba(255,255,255,0.1);
  border-color: var(--tds-white);
}

/* ==================== Responsive ==================== */
@media (max-width: 768px) {
  .tcl-text-panel__inner,
  .tcl-feature-copy {
    grid-template-columns: 1fr;
    gap: 28px;
  }

  .tcl-feature-media {
    border-radius: 6px;
    aspect-ratio: 16 / 10;
  }

  .tcl-badges {
    gap: clamp(24px, 5vw, 48px);
  }

  .tcl-badge {
    min-width: auto;
  }

  .tcl-hero__end {
    bottom: clamp(48px, 7vh, 72px);
  }
}
</style>
