<template>
  <div class="elderly-layout" :class="{ 'large-text': largeText, 'high-contrast': highContrast }">
    <header class="elderly-layout__header">
      <router-link class="elderly-layout__brand" to="/elderly">
        <span>百草园老人端</span>
        <small>温暖陪伴 · 简单易用</small>
      </router-link>

      <nav class="elderly-layout__nav" aria-label="老人端导航">
        <router-link v-for="item in navItems" :key="item.path" :to="item.path">
          {{ item.label }}
        </router-link>
      </nav>

      <div class="elderly-layout__tools" aria-label="辅助功能">
        <button
          type="button"
          :aria-pressed="largeText"
          aria-label="切换大字模式"
          @click="largeText = !largeText"
        >
          {{ largeText ? '标准字' : '大字' }}
        </button>
        <button
          type="button"
          :aria-pressed="highContrast"
          aria-label="切换高对比模式"
          @click="highContrast = !highContrast"
        >
          {{ highContrast ? '柔和色' : '高对比' }}
        </button>
        <button type="button" aria-label="朗读当前页面内容" @click="readCurrentPage">朗读</button>
      </div>
    </header>

    <main ref="contentRef" class="elderly-layout__content" tabindex="-1">
      <router-view />
    </main>

    <nav class="elderly-layout__bottom" aria-label="老人端快捷导航">
      <router-link v-for="item in navItems" :key="item.path" :to="item.path">
        <span>{{ item.icon }}</span>
        <strong>{{ item.label }}</strong>
      </router-link>
    </nav>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

const STORAGE_KEY = 'baicaoyuan-elderly-accessibility'
const contentRef = ref(null)
const largeText = ref(false)
const highContrast = ref(false)

const navItems = [
  { path: '/elderly', label: '首页', icon: '⌂' },
  { path: '/elderly/health', label: '健康', icon: '心' },
  { path: '/elderly/activities', label: '活动', icon: '动' },
  { path: '/elderly/companion', label: '陪伴', icon: '聊' },
  { path: '/elderly/contact', label: '求助', icon: '助' },
]

onMounted(() => {
  try {
    const saved = JSON.parse(localStorage.getItem(STORAGE_KEY) || '{}')
    largeText.value = Boolean(saved.largeText)
    highContrast.value = Boolean(saved.highContrast)
  } catch {
    largeText.value = false
    highContrast.value = false
  }
})

watch([largeText, highContrast], () => {
  localStorage.setItem(STORAGE_KEY, JSON.stringify({
    largeText: largeText.value,
    highContrast: highContrast.value,
  }))
})

function readCurrentPage() {
  if (!('speechSynthesis' in window)) {
    ElMessage.warning('当前浏览器暂不支持语音朗读')
    return
  }

  const text = contentRef.value?.innerText?.replace(/\s+/g, ' ').trim()
  if (!text) {
    ElMessage.warning('当前页面没有可朗读内容')
    return
  }

  window.speechSynthesis.cancel()
  const utterance = new SpeechSynthesisUtterance(text.slice(0, 800))
  utterance.lang = 'zh-CN'
  utterance.rate = 0.85
  window.speechSynthesis.speak(utterance)
}
</script>

<style scoped>
.elderly-layout {
  min-height: 100vh;
  padding-bottom: 92px;
  background: #f7faf8;
  color: #172622;
  font-size: 18px;
}

.elderly-layout.large-text {
  font-size: 22px;
}

.elderly-layout.high-contrast {
  background: #050505;
  color: #ffffff;
}

.elderly-layout__header {
  position: sticky;
  top: 0;
  z-index: 10;
  display: grid;
  grid-template-columns: auto 1fr auto;
  gap: 20px;
  align-items: center;
  padding: 18px 28px;
  border-bottom: 1px solid rgba(23, 38, 34, 0.1);
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(18px);
}

.high-contrast .elderly-layout__header {
  border-color: #ffffff;
  background: #000000;
}

.elderly-layout__brand {
  display: grid;
  color: inherit;
  text-decoration: none;
}

.elderly-layout__brand span {
  font-size: 1.25em;
  font-weight: 800;
}

.elderly-layout__brand small {
  margin-top: 4px;
  color: #66736d;
  font-size: 0.78em;
}

.high-contrast .elderly-layout__brand small {
  color: #f1f1f1;
}

.elderly-layout__nav,
.elderly-layout__tools {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: center;
}

.elderly-layout__nav a,
.elderly-layout__tools button,
.elderly-layout__bottom a {
  border: 2px solid transparent;
  border-radius: 999px;
  color: inherit;
  background: #edf5ef;
  text-decoration: none;
  cursor: pointer;
}

.elderly-layout__nav a {
  padding: 10px 18px;
  font-weight: 700;
}

.elderly-layout__tools button {
  min-height: 44px;
  padding: 8px 14px;
  font: inherit;
  font-weight: 800;
}

.elderly-layout__nav a.router-link-active,
.elderly-layout__tools button:hover,
.elderly-layout__bottom a.router-link-active {
  border-color: #1f7a4d;
  background: #1f7a4d;
  color: #ffffff;
}

.high-contrast .elderly-layout__nav a,
.high-contrast .elderly-layout__tools button,
.high-contrast .elderly-layout__bottom a {
  border-color: #ffffff;
  background: #1a1a1a;
  color: #ffffff;
}

.high-contrast .elderly-layout__nav a.router-link-active,
.high-contrast .elderly-layout__tools button:hover,
.high-contrast .elderly-layout__bottom a.router-link-active {
  background: #ffff00;
  color: #000000;
}

.elderly-layout__content {
  width: min(1120px, calc(100% - 40px));
  margin: 0 auto;
  padding: 34px 0 64px;
}

.elderly-layout__bottom {
  position: fixed;
  right: 18px;
  bottom: 18px;
  left: 18px;
  z-index: 11;
  display: none;
  grid-template-columns: repeat(5, 1fr);
  gap: 10px;
  padding: 10px;
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.16);
}

.elderly-layout__bottom a {
  display: grid;
  justify-items: center;
  gap: 4px;
  padding: 10px 6px;
}

.elderly-layout__bottom span {
  font-size: 1.15em;
}

@media (max-width: 960px) {
  .elderly-layout__header {
    grid-template-columns: 1fr;
  }

  .elderly-layout__nav {
    display: none;
  }

  .elderly-layout__bottom {
    display: grid;
  }
}
</style>
