<template>
  <div class="tesla-portal">
    <!-- Tesla风格固定导航栏 -->
    <header class="tesla-navbar" :class="{ 'has-dropdown': activeDropdown }">
      <div class="tesla-navbar-inner">
        <!-- Logo -->
        <router-link to="/family" class="tesla-navbar-logo">
          百草园
        </router-link>

        <!-- 桌面菜单 -->
        <nav class="tesla-navbar-menu">
          <div
            v-for="item in menuItems"
            :key="item.path"
            class="tesla-navbar-menu-item"
            @mouseenter="handleMouseEnter(item)"
            @mouseleave="handleMouseLeave"
          >
            <div class="tesla-navbar-link-wrapper">
              <router-link
                v-if="!item.children"
                :to="item.path"
                class="tesla-navbar-link"
                :class="{ active: isActive(item.path) }"
              >
                {{ item.label }}
              </router-link>
              <span v-else class="tesla-navbar-link tesla-navbar-link--dropdown" :class="{ active: isActive(item.path) }">
                {{ item.label }}
                <span class="dropdown-arrow">{{ activeDropdown === item.path ? '▲' : '▼' }}</span>
              </span>
            </div>
          </div>
        </nav>

        <!-- 右侧操作区 -->
        <div class="tesla-navbar-actions">
          <router-link to="/login" class="tesla-navbar-btn">
            登录
          </router-link>
          <button class="tesla-navbar-mobile-btn" @click="mobileOpen = !mobileOpen">
            Menu
          </button>
        </div>
      </div>

      <!-- Tesla风格下拉面板 - 整栏扩展 -->
      <Transition name="dropdown-expand">
        <div
          v-if="activeDropdown"
          class="tesla-dropdown-panel"
          @mouseenter="cancelLeaveTimer"
          @mouseleave="handleMouseLeave"
        >
          <div class="tesla-dropdown-inner">
            <router-link
              v-for="child in currentDropdownChildren"
              :key="child.path"
              :to="child.path"
              class="tesla-dropdown-card"
              @click="handleDropdownItemClick"
            >
              <span class="dropdown-card-icon">{{ child.icon }}</span>
              <span class="dropdown-card-label">{{ child.label }}</span>
            </router-link>
          </div>
        </div>
      </Transition>

      <!-- 移动端全屏菜单 -->
      <Transition name="fade">
        <div v-if="mobileOpen" class="tesla-mobile-overlay">
          <button class="tesla-mobile-close" @click="mobileOpen = false">✕</button>
          <nav class="tesla-mobile-menu">
            <div v-for="item in mobileItems" :key="item.path" class="mobile-menu-group">
              <router-link
                :to="item.path"
                class="tesla-mobile-link"
                @click="mobileOpen = false"
              >
                {{ item.label }}
              </router-link>
              <!-- 移动端子菜单 -->
              <div v-if="item.children" class="mobile-submenu">
                <router-link
                  v-for="child in item.children"
                  :key="child.path"
                  :to="child.path"
                  class="tesla-mobile-sublink"
                  @click="mobileOpen = false"
                >
                  {{ child.icon }} {{ child.label }}
                </router-link>
              </div>
            </div>
          </nav>
        </div>
      </Transition>
    </header>

    <!-- 主内容区 -->
    <main class="tesla-main">
      <router-view />
    </main>

    <!-- Footer -->
    <footer class="tesla-footer">
      <div class="tesla-footer-inner">
        <div class="tesla-footer-brand">
          <span class="tesla-footer-logo">百草园</span>
          <span class="tesla-footer-tagline">用心守护每一位长者的幸福晚年</span>
        </div>
        <div class="tesla-footer-links">
          <a href="#">关于我们</a>
          <a href="#">联系我们</a>
          <a href="#">隐私政策</a>
        </div>
        <div class="tesla-footer-copyright">
          百草园社区老年人活动中心 © 2026
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeDropdown = ref(null)
const mobileOpen = ref(false)
let leaveTimer = null

// 当前展开的下拉子项
const currentDropdownChildren = computed(() => {
  const item = menuItems.find(item => item.path === activeDropdown.value)
  return item?.children || []
})

// 检查链接是否激活
function isActive(path) {
  if (path === '/family') {
    return route.path === '/family'
  }
  return route.path.startsWith(path)
}

// 桌面端菜单项 - 只有活动和健康有下拉
const menuItems = [
  { path: '/family', label: '首页' },
  {
    path: '/family/activities',
    label: '活动',
    children: [
      { path: '/family/activities/taiji', icon: '🧘', label: '太极拳' },
      { path: '/family/activities/calligraphy', icon: '✍️', label: '书法练习' },
      { path: '/family/activities/chess', icon: '🎮', label: '棋牌娱乐' },
      { path: '/family/activities/walk', icon: '🚶', label: '户外散步' },
    ]
  },
  {
    path: '/family/health',
    label: '健康',
    children: [
      { path: '/family/health/heart', icon: '❤️', label: '实时心率' },
      { path: '/family/health/temperature', icon: '🌡️', label: '体温' },
      { path: '/family/health/steps', icon: '👟', label: '步数' },
      { path: '/family/health/history', icon: '📊', label: '历史趋势' },
    ]
  },
  { path: '/family/report', label: 'AI报告' },
  { path: '/family/about', label: '关于我们' },
]

// 移动端菜单项
const mobileItems = [
  { path: '/family', label: '首页' },
  {
    path: '/family/activities',
    label: '活动',
    children: [
      { path: '/family/activities/taiji', icon: '🧘', label: '太极拳' },
      { path: '/family/activities/calligraphy', icon: '✍️', label: '书法练习' },
      { path: '/family/activities/chess', icon: '🎮', label: '棋牌娱乐' },
      { path: '/family/activities/walk', icon: '🚶', label: '户外散步' },
    ]
  },
  {
    path: '/family/health',
    label: '健康',
    children: [
      { path: '/family/health/heart', icon: '❤️', label: '实时心率' },
      { path: '/family/health/temperature', icon: '🌡️', label: '体温' },
      { path: '/family/health/steps', icon: '👟', label: '步数' },
      { path: '/family/health/history', icon: '📊', label: '历史趋势' },
    ]
  },
  { path: '/family/report', label: 'AI报告' },
  { path: '/family/about', label: '关于我们' },
  { path: '/login', label: '登录' },
]

// 鼠标进入菜单项
function handleMouseEnter(item) {
  cancelLeaveTimer()
  if (item.children) {
    activeDropdown.value = item.path
  }
}

// 鼠标离开菜单项 - 延迟收起
function handleMouseLeave() {
  leaveTimer = setTimeout(() => {
    activeDropdown.value = null
  }, 150)
}

// 取消离开定时器
function cancelLeaveTimer() {
  if (leaveTimer) {
    clearTimeout(leaveTimer)
    leaveTimer = null
  }
}

// 点击下拉项
function handleDropdownItemClick() {
  activeDropdown.value = null
  mobileOpen.value = false
}

// 关闭移动端菜单当路由变化
watch(() => route.path, () => {
  mobileOpen.value = false
})
</script>

<style scoped>
/* Tesla风格导航栏 - 浅色主题 */
.tesla-navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  transition: all 0.3s ease;
  background: #ffffff;
  box-shadow: 0 1px 0 0 rgba(0, 0, 0, 0.08);
}

.tesla-navbar-inner {
  max-width: 1400px;
  margin: 0 auto;
  height: 56px;
  display: flex;
  align-items: center;
  padding: 0 2rem;
}

.tesla-navbar-logo {
  font-size: 1.25rem;
  font-weight: 700;
  text-decoration: none;
  color: #1a1a1a;
  letter-spacing: -0.02em;
}

/* 桌面菜单 */
.tesla-navbar-menu {
  display: flex;
  gap: 2rem;
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
}

.tesla-navbar-menu-item {
  position: relative;
}

.tesla-navbar-link-wrapper {
  display: flex;
  align-items: center;
}

.tesla-navbar-link {
  font-size: 0.875rem;
  font-weight: 500;
  text-decoration: none;
  padding: 0.5rem 0;
  transition: all 0.3s;
  color: #666666;
  cursor: pointer;
}

.tesla-navbar-link:hover {
  color: #1a1a1a;
}

.tesla-navbar-link.active {
  color: #00b864;
}

.tesla-navbar-link--dropdown {
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.dropdown-arrow {
  font-size: 0.625rem;
  transition: transform 0.3s;
}

/* Tesla风格下拉面板 - 浅色主题 */
.tesla-dropdown-panel {
  background: #ffffff;
  border-top: 1px solid #f0f0f0;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.tesla-dropdown-inner {
  max-width: 1400px;
  margin: 0 auto;
  padding: 1.5rem 2rem 2rem;
  display: flex;
  justify-content: center;
  gap: 2rem;
}

.tesla-dropdown-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-decoration: none;
  padding: 1rem 1.5rem;
  border-radius: 0.5rem;
  transition: all 0.2s;
  min-width: 100px;
}

.tesla-dropdown-card:hover {
  background: #f8fafb;
}

.tesla-dropdown-card:hover .dropdown-card-label {
  color: #00b864;
}

.dropdown-card-icon {
  font-size: 2rem;
  margin-bottom: 0.5rem;
}

.dropdown-card-label {
  font-size: 0.875rem;
  color: #1a1a1a;
  text-align: center;
  transition: color 0.2s;
}

/* 下拉动画 */
.dropdown-expand-enter-active,
.dropdown-expand-leave-active {
  transition: all 0.3s ease;
  transform-origin: top;
}

.dropdown-expand-enter-from,
.dropdown-expand-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* 右侧操作区 */
.tesla-navbar-actions {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-left: auto;
}

.tesla-navbar-btn {
  font-size: 0.875rem;
  font-weight: 500;
  text-decoration: none;
  padding: 0.5rem 1.25rem;
  border-radius: 0.25rem;
  transition: all 0.3s;
  background: #00b864;
  color: #ffffff;
}

.tesla-navbar-btn:hover {
  background: #00a058;
}

/* 移动端按钮 */
.tesla-navbar-mobile-btn {
  display: none;
  background: none;
  border: none;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  padding: 0.25rem 0.75rem;
  border-radius: 0.25rem;
  color: #1a1a1a;
}

/* 移动端全屏菜单 */
.tesla-mobile-overlay {
  position: fixed;
  inset: 0;
  background: #ffffff;
  z-index: 100;
  display: flex;
  flex-direction: column;
  padding-top: 60px;
}

.tesla-mobile-close {
  position: absolute;
  top: 1rem;
  right: 1rem;
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #1a1a1a;
}

.tesla-mobile-menu {
  display: flex;
  flex-direction: column;
  padding: 1rem 2rem;
}

.mobile-menu-group {
  border-bottom: 1px solid #f0f0f0;
}

.tesla-mobile-link {
  display: block;
  font-size: 1.25rem;
  font-weight: 600;
  color: #1a1a1a;
  text-decoration: none;
  padding: 1rem 0;
}

.tesla-mobile-sublink {
  display: block;
  font-size: 1rem;
  color: #666666;
  text-decoration: none;
  padding: 0.75rem 1rem;
}

.mobile-submenu {
  padding-left: 1rem;
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 主内容区 */
.tesla-main {
  min-height: 100vh;
  padding-top: 56px;
}

/* Footer - 浅色主题 */
.tesla-footer {
  background: #f8fafb;
  padding: 4rem 2rem;
  border-top: 1px solid #f0f0f0;
}

.tesla-footer-inner {
  max-width: 1400px;
  margin: 0 auto;
  text-align: center;
}

.tesla-footer-brand {
  margin-bottom: 2rem;
}

.tesla-footer-logo {
  display: block;
  font-size: 1.5rem;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 0.5rem;
}

.tesla-footer-tagline {
  font-size: 0.875rem;
  color: #888888;
}

.tesla-footer-links {
  display: flex;
  justify-content: center;
  gap: 2rem;
  margin-bottom: 2rem;
}

.tesla-footer-links a {
  font-size: 0.875rem;
  color: #666666;
  text-decoration: none;
  transition: color 0.3s;
}

.tesla-footer-links a:hover {
  color: #00b864;
}

.tesla-footer-copyright {
  font-size: 0.75rem;
  color: #aaaaaa;
}

/* 响应式适配 */
@media (max-width: 768px) {
  .tesla-navbar-menu {
    display: none;
  }

  .tesla-navbar-btn {
    display: none;
  }

  .tesla-navbar-mobile-btn {
    display: block;
  }

  .tesla-footer-links {
    flex-direction: column;
    gap: 1rem;
  }
}
</style>
