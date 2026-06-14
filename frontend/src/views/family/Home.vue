<template>
  <div class="tesla-family-home">
    <!-- Hero Section -->
    <section class="tcl-hero tcl-component-padding">
      <div class="tcl-hero__media" aria-label="百草园养老院环境视频">
        <video
          class="tcl-hero__video"
          src="/videos/home-hero.mp4"
          autoplay
          muted
          loop
          playsinline
          preload="metadata"
        ></video>
        <div class="tcl-hero__video-shade"></div>
      </div>

      <div class="tcl-hero__content">
        <h1 class="tcl-hero__heading tcl-hero__header">
          百草园
        </h1>

        <p class="tcl-hero__subcopy tcl-hero__subcopy-desktop">
          家人的安心，是我们的初心
        </p>
      </div>

      <!-- Badge 区域 -->
      <div class="tcl-hero__content-end">
        <section class="tcl-badges tcl-badges--three-badges">
          <section class="tcl-badge">
            <div class="tcl-badge__primary-copy" role="heading">
              <span class="tcl-badge__secondary-copy">1000+</span>
            </div>
            <p class="tcl-badge__tertiary-copy">
              家庭信赖之选
            </p>
          </section>

          <section class="tcl-badge">
            <div class="tcl-badge__primary-copy" role="heading">
              <span class="tcl-badge__secondary-copy">98%</span>
            </div>
            <p class="tcl-badge__tertiary-copy">
              家属满意度
            </p>
          </section>

          <section class="tcl-badge">
            <div class="tcl-badge__primary-copy" role="heading">
              <span class="tcl-badge__secondary-copy">24/7</span>
            </div>
            <p class="tcl-badge__tertiary-copy">
              全天候守护
            </p>
          </section>
        </section>
      </div>
    </section>

    <!-- Section 2: 文字介绍区 -->
    <section class="tcl-section tcl-section--white">
      <section class="tcl-layout tcl-layout--constrained">
        <section class="tcl-layout__main">
          <div class="tcl-rich-text">
            <h2 class="text-align-center">科技连接爱<br>守护零距离</h2>
          </div>

          <div class="tcl-rich-text tcl-component-padding">
            <p class="text-align-center">
              我们用科技搭建起跨越距离的桥梁，让每一位子女都能时刻了解父母的生活状态，让关怀不再受距离限制。
            </p>
          </div>

          <div class="tcl-button-group tcl-button-group--align-center">
            <a href="#" class="tds-btn tcl-button tcl-button--secondary">
              <span>了解更多</span>
            </a>
          </div>
        </section>
      </section>
    </section>

    <!-- Section 3: 图片展示区 -->
    <section class="tcl-image-story" aria-label="百草园园区环境">
      <figure class="tcl-image-story__figure">
        <img
          src="/images/home-transition.png"
          alt="百草园园区航拍环境"
          class="tcl-image-story__image"
        />
      </figure>

      <section class="tcl-text-panel tcl-text-panel--between">
        <div class="tcl-text-panel__inner">
          <h3 class="tcl-text-panel__title">从照护到陪伴</h3>
          <div class="tcl-text-panel__body">
            <p>
              百草园把健康监测、日常活动、家属沟通和院内照护连接在一起，让长者的每一天都有记录、有回应，也让家属看到真实而连续的生活状态。
            </p>
            <div class="tcl-text-panel__tags" aria-label="服务特点">
              <span>连续记录</span>
              <span>主动提醒</span>
              <span>家属同步</span>
            </div>
          </div>
        </div>
      </section>

      <section class="tcl-image-story__content">
        <article class="tcl-feature-block">
          <figure class="tcl-feature-media">
            <img
              src="/images/home-feature-health.png"
              alt="家属查看长者健康数据"
              class="tcl-feature-media__image"
            />
          </figure>
          <div class="tcl-feature-copy">
            <h3 class="tcl-feature-copy__title">智能守护</h3>
            <div class="tcl-feature-copy__body">
              <p>
                随时查看父母的血压、心率、睡眠质量等健康数据。当数据出现异常时，系统会第一时间推送提醒，让您在工作中也能安心。
              </p>
            </div>
          </div>
        </article>
      </section>
    </section>

    <!-- Section 4: 功能展示 -->
    <section class="tcl-section tcl-section--black">
      <section class="tcl-container tcl-section-padding">
        <article class="tcl-feature-block">
          <figure class="tcl-feature-media">
            <img
              src="/images/home-feature-activity.png"
              alt="长者在户外参与活动"
              class="tcl-feature-media__image"
            />
          </figure>
          <div class="tcl-feature-copy">
            <h3 class="tcl-feature-copy__title">活动参与全程跟踪</h3>
            <div class="tcl-feature-copy__body">
              <p>
                了解父母参与活动的具体情况，查看活动照片和视频分享，让子女即使不在身边，也能分享父母的快乐时光。
              </p>
              <a href="#" class="tds-link">查看更多功能</a>
            </div>
          </div>
        </article>
      </section>
    </section>

    <!-- Section 5: CTA -->
    <section class="tcl-section tcl-section--black tcl-section--cta">
      <section class="tcl-layout tcl-layout--constrained">
        <section class="tcl-layout__main">
          <div class="tcl-rich-text">
            <h2 class="text-align-center">为父母选择一个温暖的家</h2>
          </div>

          <div class="tcl-rich-text tcl-component-padding">
            <p class="text-align-center">
              让爱与关怀，跨越距离
            </p>
          </div>

          <div class="tcl-button-group tcl-button-group--align-center">
            <router-link to="/login" class="tds-btn tcl-button tcl-button--primary-dark">
              <span>立即体验</span>
            </router-link>
            <a href="#" class="tds-btn tcl-button tcl-button--outline-light">
              <span>了解更多</span>
            </a>
          </div>
        </section>
      </section>
    </section>
  </div>
</template>

<script setup>
</script>

<style scoped>
/* ==================== Tesla 官方样式重写 - 浅色主题 ==================== */

:global(body:has(.tesla-family-home)) {
  background: #000;
}

/* Tesla CSS 变量定义 */
.tesla-family-home {
  --tds-white: #ffffff;
  --tds-gray-50: #f8fafb;
  --tds-gray-100: #f1f3f5;
  --tds-gray-200: #e9ecef;
  --tds-gray-300: #dee2e6;
  --tds-gray-500: #adb5bd;
  --tds-gray-600: #868e96;
  --tds-gray-700: #495057;
  --tds-gray-800: #343a40;
  --tds-gray-900: #212529;
  --tds-green: #00b864;
  --tds-green-dark: #00a058;
  --tcl-story-width: min(1120px, calc(100vw - clamp(180px, 18vw, 340px)));
  --tcl-story-column-gap: clamp(48px, 6vw, 86px);

  font-family: 'TDS', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  background: #000;
  color: var(--tds-gray-900);
  margin: 0;
  padding: 0;
}

/* ==================== Hero Section - 浅色主题 ==================== */
.tcl-hero {
  position: relative;
  width: 100%;
  height: 100vh;
  min-height: 600px;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  overflow: hidden;
  padding: 0;
  background: #111;
}

/* 装饰元素 */
.tcl-hero::before,
.tcl-hero::after {
  content: '';
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
}

.tcl-hero::before {
  z-index: 3;
  width: 100%;
  height: 220px;
  top: 0;
  left: 0;
  border-radius: 0;
  background: linear-gradient(180deg, rgba(5, 9, 8, 0.45), rgba(5, 9, 8, 0));
}

.tcl-hero::after {
  z-index: 3;
  width: 100%;
  height: 42%;
  left: 0;
  bottom: 0;
  top: auto;
  border-radius: 0;
  background: linear-gradient(0deg, rgba(3, 9, 8, 0.62), rgba(3, 9, 8, 0));
}

/* Hero 内容区域 */
.tcl-hero__content {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 620px;
  padding: clamp(128px, 21vh, 172px) 24px 0;
  text-align: center;
}

.tcl-hero__media {
  position: absolute;
  inset: 0;
  overflow: hidden;
  background: #111;
}

.tcl-hero__video {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover;
  object-position: center center;
}

.tcl-hero__video-shade {
  position: absolute;
  inset: 0;
  pointer-events: none;
  background:
    linear-gradient(180deg, rgba(12, 18, 16, 0.5) 0%, rgba(12, 18, 16, 0.14) 34%, rgba(8, 18, 16, 0.68) 100%),
    radial-gradient(circle at 50% 18%, rgba(255, 255, 255, 0.12), transparent 32%);
}

/* Tesla 风格标题 */
.tcl-hero__heading {
  font-family: 'TDS', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: clamp(36px, 3.7vw, 52px);
  font-weight: 600;
  color: var(--tds-white);
  letter-spacing: -0.045em;
  line-height: 1.04;
  margin: 0 0 10px 0;
  text-shadow: 0 2px 18px rgba(0, 0, 0, 0.38);
}

/* Tesla 风格副标题 */
.tcl-hero__subcopy {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: clamp(16px, 1.25vw, 19px);
  font-weight: 500;
  color: rgba(255, 255, 255, 0.9);
  line-height: 1.36;
  margin: 0;
  letter-spacing: 0.01em;
  text-shadow: 0 2px 14px rgba(0, 0, 0, 0.4);
}

/* Badge 区域 */
.tcl-hero__content-end {
  position: absolute;
  left: 50%;
  bottom: clamp(56px, 9vh, 88px);
  z-index: 10;
  width: min(780px, calc(100% - 64px));
  padding: 0;
  border: 0;
  border-radius: 0;
  background: transparent;
  box-shadow: none;
  backdrop-filter: none;
  transform: translateX(-50%);
}

/* ==================== Badge 样式 ==================== */
.tcl-badges {
  display: flex;
  justify-content: space-between;
  gap: clamp(36px, 8vw, 104px);
  margin-top: 0;
}

.tcl-badge {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 156px;
  color: var(--tds-white);
  text-shadow: 0 2px 18px rgba(0, 0, 0, 0.42);
}

.tcl-badge__primary-copy {
  margin-bottom: 6px;
}

.tcl-badge__secondary-copy {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: clamp(27px, 2.85vw, 39px);
  font-weight: 600;
  color: var(--tds-white);
  letter-spacing: -0.04em;
  line-height: 1.12;
}

.tcl-badge__tertiary-copy {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: 13px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.88);
  letter-spacing: 0.06em;
  margin: 0;
  line-height: 1.4;
}

/* ==================== Section 基础样式 ==================== */
.tcl-section {
  background: var(--tds-white);
  padding: 96px 24px;
}

.tcl-section--white {
  background: #fff;
}

.tcl-section--light {
  background: var(--tds-gray-50);
}

.tcl-section--black {
  min-height: auto;
  display: flex;
  align-items: flex-start;
  background: #000;
  color: var(--tds-white);
  padding-top: clamp(72px, 10vh, 112px);
  padding-bottom: 0;
}

.tcl-section--black .tcl-container {
  width: 100%;
  max-width: none;
}

.tcl-section--black .tcl-section-header-group__title,
.tcl-section--black .tcl-rich-text h2 {
  color: var(--tds-white);
}

.tcl-section--black .tcl-section-header-group__copy,
.tcl-section--black .tcl-rich-text p {
  color: rgba(255, 255, 255, 0.74);
}

.tcl-section--black .tds-link {
  color: var(--tds-white);
  border-bottom-color: rgba(255, 255, 255, 0.36);
}

.tcl-section--black .tds-link:hover {
  border-bottom-color: var(--tds-white);
}

.tcl-section--primary {
  background: var(--tds-green);
}

.tcl-section--cta {
  align-items: center;
  min-height: 78vh;
  margin-top: -1px;
  padding-top: 0;
  padding-bottom: 0;
  border-top: 0;
}

.tcl-section--black + .tcl-section--black {
  margin-top: -1px;
}

.tcl-section--primary .tcl-section-header-group__title,
.tcl-section--primary .tcl-rich-text h2 {
  color: var(--tds-white);
}

.tcl-section--primary .tcl-section-header-group__copy,
.tcl-section--primary .tcl-rich-text p {
  color: rgba(255, 255, 255, 0.85);
}

.tcl-section--primary .tds-link {
  color: var(--tds-white);
  border-bottom-color: rgba(255, 255, 255, 0.5);
}

.tcl-section--primary .tds-link:hover {
  border-bottom-color: var(--tds-white);
}

.tcl-section--primary .tcl-badge__secondary-copy {
  color: var(--tds-white);
}

.tcl-section--primary .tcl-badge__tertiary-copy {
  color: rgba(255, 255, 255, 0.7);
}

/* 布局容器 */
.tcl-layout {
  width: 100%;
}

.tcl-layout--constrained {
  max-width: 1000px;
  margin: 0 auto;
}

.tcl-layout__main {
  text-align: center;
}

/* 容器 */
.tcl-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

.tcl-section-padding {
  padding: 0 0 clamp(72px, 10vh, 112px);
}

/* 文字对齐 */
.text-align-center {
  text-align: center;
}

/* ==================== Rich Text ==================== */
.tcl-rich-text {
  margin-bottom: 16px;
}

.tcl-rich-text h2 {
  font-size: clamp(2rem, 5vw, 3rem);
  font-weight: 700;
  color: var(--tds-gray-900);
  letter-spacing: -0.02em;
  line-height: 1.2;
  margin: 0 0 16px 0;
}

.tcl-rich-text p {
  font-size: 18px;
  color: var(--tds-gray-600);
  line-height: 1.6;
  margin: 0;
}

.tcl-component-padding {
  padding: 16px 0;
}

/* ==================== Button ==================== */
.tcl-button-group {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 32px;
}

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

.tcl-button--primary-dark {
  background: var(--tds-gray-900);
  color: var(--tds-white);
}

.tcl-button--primary-dark:hover {
  background: var(--tds-gray-800);
}

.tcl-button--secondary {
  background: transparent;
  color: var(--tds-gray-700);
  border: 1px solid var(--tds-gray-300);
}

.tcl-button--secondary:hover {
  border-color: var(--tds-green);
  color: var(--tds-green);
}

.tcl-button--outline-light {
  background: transparent;
  color: var(--tds-white);
  border: 1px solid rgba(255, 255, 255, 0.4);
}

.tcl-button--outline-light:hover {
  background: rgba(255, 255, 255, 0.1);
  border-color: var(--tds-white);
}

/* ==================== Image ==================== */
.tcl-image-story {
  position: relative;
  min-height: auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  overflow: hidden;
  background: #000;
}

.tcl-image-story__figure {
  width: 100%;
  margin: 0;
  padding: clamp(96px, 14vh, 152px) 0 0;
  background: #fff;
}

.tcl-image-story__image {
  width: 100%;
  min-height: min(72vh, 760px);
  display: block;
  object-fit: cover;
  object-position: center center;
}

.tcl-image-story__content {
  position: relative;
  width: 100%;
  margin: 0 auto;
  padding: 0 0 clamp(72px, 10vh, 112px);
  color: var(--tds-white);
}

.tcl-image-story__content .tcl-section-header-group__title {
  color: var(--tds-white);
}

.tcl-image-story__content .tcl-section-header-group__copy {
  color: rgba(255, 255, 255, 0.74);
}

.tcl-feature-media {
  width: var(--tcl-story-width);
  aspect-ratio: 16 / 9.1;
  margin: 0 auto;
  border: 0;
  border-radius: 10px;
  overflow: hidden;
  background: #111;
  box-shadow: none;
}

.tcl-feature-media__image {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover;
  object-position: center center;
}

.tcl-feature-block {
  width: 100%;
}

.tcl-feature-copy {
  width: var(--tcl-story-width);
  display: grid;
  grid-template-columns: minmax(240px, 0.82fr) minmax(360px, 1.18fr);
  gap: var(--tcl-story-column-gap);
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
  color: rgba(255, 255, 255, 0.82);
  font-size: clamp(15px, 1.15vw, 18px);
  font-weight: 500;
  letter-spacing: 0.01em;
  line-height: 1.65;
}

.tcl-feature-copy__body p {
  margin: 0;
}

.tcl-feature-copy__body .tds-link {
  margin-top: 22px;
}

.tcl-text-panel {
  width: 100%;
  padding: clamp(64px, 9vh, 104px) 0 clamp(56px, 8vh, 92px);
  background: #000;
  color: var(--tds-white);
}

.tcl-text-panel--between {
  margin-top: -1px;
}

.tcl-text-panel__inner {
  width: var(--tcl-story-width);
  display: grid;
  grid-template-columns: minmax(240px, 0.82fr) minmax(360px, 1.18fr);
  gap: var(--tcl-story-column-gap);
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
  color: rgba(255, 255, 255, 0.82);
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
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.06);
  color: rgba(255, 255, 255, 0.76);
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.04em;
}

.tcl-image {
  width: 100%;
  aspect-ratio: 16 / 9;
  background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 32px;
  border-radius: 16px;
  overflow: hidden;
}

.tcl-image__placeholder {
  color: var(--tds-gray-400);
  font-size: 14px;
  text-transform: uppercase;
  letter-spacing: 0.1em;
}

/* ==================== Banner Header ==================== */
.tcl-banner-header {
  text-align: center;
  max-width: 700px;
  margin: 0 auto;
}

.tcl-section-header-group__title {
  font-size: clamp(1.5rem, 4vw, 2.25rem);
  font-weight: 700;
  color: var(--tds-gray-900);
  letter-spacing: -0.02em;
  margin: 0 0 16px 0;
}

.tcl-section-header-group__copy {
  font-size: 16px;
  color: var(--tds-gray-600);
  line-height: 1.6;
  margin: 0;
}

.tds-link {
  display: inline-block;
  color: var(--tds-green);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  margin-top: 24px;
  padding-bottom: 4px;
  border-bottom: 1px solid rgba(0, 184, 100, 0.3);
  transition: border-color 0.3s ease;
}

.tds-link:hover {
  border-bottom-color: var(--tds-green);
}

/* ==================== Responsive ==================== */
@media (max-width: 768px) {
  .tcl-hero {
    min-height: 640px;
  }

  .tcl-hero__content {
    padding-top: 132px;
  }

  .tcl-hero__heading {
    font-size: 38px;
  }

  .tcl-hero__subcopy {
    font-size: 15px;
  }

  .tcl-badges {
    gap: 16px;
  }

  .tcl-hero__content-end {
    bottom: 36px;
    width: calc(100% - 32px);
  }

  .tcl-badge {
    min-width: 0;
  }

  .tcl-badge__secondary-copy {
    font-size: 24px;
  }

  .tcl-badge__tertiary-copy {
    font-size: 12px;
  }

  .tcl-section {
    padding: 64px 16px;
  }

  .tcl-image-story {
    min-height: auto;
  }

  .tcl-image-story__content {
    width: calc(100% - 32px);
    padding: 0 0 88px;
  }

  .tcl-image-story__figure {
    padding-top: 88px;
  }

  .tcl-image-story__image {
    min-height: 420px;
  }

  .tcl-feature-media {
    width: calc(100vw - 32px);
    border-radius: 8px;
  }

  .tcl-feature-copy {
    width: calc(100vw - 32px);
    grid-template-columns: 1fr;
    gap: 18px;
    margin-top: 28px;
  }

  .tcl-feature-copy__title {
    font-size: 28px;
  }

  .tcl-feature-copy__body {
    font-size: 15px;
  }

  .tcl-text-panel {
    padding: 64px 0 56px;
  }

  .tcl-text-panel__inner {
    width: calc(100vw - 32px);
    grid-template-columns: 1fr;
    gap: 18px;
  }

  .tcl-text-panel__title {
    font-size: 30px;
  }

  .tcl-text-panel__body {
    font-size: 15px;
  }

  .tcl-button-group {
    flex-direction: column;
    align-items: center;
  }

  .tds-btn {
    width: 100%;
    max-width: 280px;
    text-align: center;
  }
}

@media (max-width: 480px) {
  .tcl-hero__heading {
    font-size: 32px;
  }

  .tcl-hero__subcopy {
    font-size: 14px;
  }

  .tcl-badges {
    flex-direction: column;
    gap: 16px;
  }

  .tcl-badge__secondary-copy {
    font-size: 20px;
  }
}
</style>
