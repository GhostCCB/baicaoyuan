<template>
  <div class="tesla-family-home">
    <!-- Hero Section -->
    <section class="tcl-hero tcl-component-padding">
      <div class="tcl-hero__content">
        <h1 class="tcl-hero__heading tcl-hero__header">
          百草园
        </h1>

        <p class="tcl-hero__subcopy tcl-hero__subcopy-desktop">
          家人的安心，是我们的初心
        </p>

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
      </div>
    </section>

    <!-- Section 2: 文字介绍区 -->
    <section class="tcl-section">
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
    <section class="tcl-section tcl-section--light">
      <section class="tcl-container tcl-section-padding">
        <div class="tcl-image">
          <div class="tcl-image__placeholder">
            <span>温馨家庭场景</span>
          </div>
        </div>

        <div class="tcl-banner-header">
          <section class="tcl-section-header-group">
            <h3 class="tcl-section-header-group__title">智能守护</h3>
            <p class="tcl-section-header-group__copy">
              随时查看父母的血压、心率、睡眠质量等健康数据。当数据出现异常时，系统会第一时间推送提醒，让您在工作中也能安心。
            </p>
          </section>
        </div>
      </section>
    </section>

    <!-- Section 4: 功能展示 -->
    <section class="tcl-section">
      <section class="tcl-container tcl-section-padding">
        <div class="tcl-image">
          <div class="tcl-image__placeholder">
            <span>活动参与跟踪</span>
          </div>
        </div>

        <div class="tcl-banner-header">
          <section class="tcl-section-header-group">
            <h3 class="tcl-section-header-group__title">活动参与全程跟踪</h3>
            <p class="tcl-section-header-group__copy">
              了解父母参与活动的具体情况，查看活动照片和视频分享，让子女即使不在身边，也能分享父母的快乐时光。
            </p>
            <a href="#" class="tds-link">查看更多功能</a>
          </section>
        </div>
      </section>
    </section>

    <!-- Section 5: 统计数据 -->
    <section class="tcl-section">
      <section class="tcl-layout tcl-layout--constrained">
        <section class="tcl-layout__main">
          <div class="tcl-badges tcl-badges--three-badges">
            <section class="tcl-badge">
              <div class="tcl-badge__primary-copy" role="heading">
                <span class="tcl-badge__secondary-copy">10K+</span>
              </div>
              <p class="tcl-badge__tertiary-copy">
                服务老人数
              </p>
            </section>

            <section class="tcl-badge">
              <div class="tcl-badge__primary-copy" role="heading">
                <span class="tcl-badge__secondary-copy">500+</span>
              </div>
              <p class="tcl-badge__tertiary-copy">
                合作养老机构
              </p>
            </section>

            <section class="tcl-badge">
              <div class="tcl-badge__primary-copy" role="heading">
                <span class="tcl-badge__secondary-copy">50+</span>
              </div>
              <p class="tcl-badge__tertiary-copy">
                覆盖城市
              </p>
            </section>
          </div>
        </section>
      </section>
    </section>

    <!-- Section 6: CTA -->
    <section class="tcl-section tcl-section--primary">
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

  font-family: 'TDS', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  background: var(--tds-white);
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
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: linear-gradient(180deg, #ffffff 0%, #f0f4f8 50%, #ffffff 100%);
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
  width: 600px;
  height: 600px;
  top: -200px;
  right: -100px;
  background: radial-gradient(circle, rgba(0, 184, 100, 0.08) 0%, transparent 70%);
}

.tcl-hero::after {
  width: 500px;
  height: 500px;
  bottom: -150px;
  left: -100px;
  background: radial-gradient(circle, rgba(0, 150, 80, 0.06) 0%, transparent 70%);
}

/* Hero 内容区域 */
.tcl-hero__content {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 680px;
  padding: 0 24px;
  text-align: center;
}

/* Tesla 风格标题 */
.tcl-hero__heading {
  font-family: 'TDS', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: 56px;
  font-weight: 700;
  color: var(--tds-gray-900);
  letter-spacing: -0.02em;
  line-height: 1.05;
  margin: 0 0 16px 0;
  text-transform: uppercase;
}

/* Tesla 风格副标题 */
.tcl-hero__subcopy {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: 18px;
  font-weight: 400;
  color: var(--tds-gray-600);
  line-height: 1.5;
  margin: 0 0 48px 0;
  letter-spacing: 0.02em;
}

/* Badge 区域 */
.tcl-hero__content-end {
  padding-top: 48px;
  border-top: 1px solid var(--tds-gray-200);
}

/* ==================== Badge 样式 ==================== */
.tcl-badges {
  display: flex;
  justify-content: center;
  gap: 80px;
  margin-top: 32px;
}

.tcl-badge {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.tcl-badge__primary-copy {
  margin-bottom: 8px;
}

.tcl-badge__secondary-copy {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: 28px;
  font-weight: 700;
  color: var(--tds-gray-900);
  letter-spacing: -0.02em;
  line-height: 1.2;
}

.tcl-badge__tertiary-copy {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: 14px;
  font-weight: 500;
  color: var(--tds-gray-500);
  text-transform: uppercase;
  letter-spacing: 0.15em;
  margin: 0;
  line-height: 1.4;
}

/* ==================== Section 基础样式 ==================== */
.tcl-section {
  background: var(--tds-white);
  padding: 96px 24px;
}

.tcl-section--light {
  background: var(--tds-gray-50);
}

.tcl-section--primary {
  background: var(--tds-green);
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
  padding: 48px 0;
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
  .tcl-hero__heading {
    font-size: 40px;
  }

  .tcl-hero__subcopy {
    font-size: 16px;
    margin-bottom: 40px;
  }

  .tcl-badges {
    gap: 40px;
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
    gap: 24px;
  }

  .tcl-badge__secondary-copy {
    font-size: 20px;
  }
}
</style>
