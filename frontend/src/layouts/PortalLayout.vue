<template>
  <div class="tesla-portal" :class="{ 'tesla-portal--home': isHomePage }">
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
            @mouseenter="handleNavMenuEnter(item)"
            @mouseleave="handleNavMenuLeave"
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
          <!-- 未登录显示登录按钮 -->
          <router-link v-if="!userStore.userInfo" to="/login" class="tesla-navbar-btn">
            登录
          </router-link>

          <template v-else>
            <div class="notification-dropdown">
              <button class="notification-button" type="button" @click="toggleNotificationPanel">
                <el-badge :value="unreadNotificationCount" :hidden="!unreadNotificationCount" :max="99">
                  <span>提醒</span>
                </el-badge>
              </button>
              <Transition name="menu-slide">
                <div v-if="showNotificationPanel" class="notification-panel">
                  <div class="notification-panel-header">
                    <strong>健康提醒</strong>
                    <button type="button" :disabled="notificationsLoading" @click="loadNotifications">刷新</button>
                  </div>

                  <div v-if="latestNotifications.length" class="notification-list">
                    <article
                      v-for="item in latestNotifications"
                      :key="item.id"
                      class="notification-item"
                      :class="{ unread: !item.read }"
                    >
                      <div>
                        <div class="notification-title-row">
                          <strong>{{ item.title }}</strong>
                          <span :class="['notification-level', notificationLevelType(item.level)]">
                            {{ item.read ? '已读' : '未读' }}
                          </span>
                        </div>
                        <span class="notification-meta">{{ item.elderlyName }} · {{ item.timeText }}</span>
                        <p>{{ item.message }}</p>
                      </div>
                      <button v-if="!item.read" type="button" class="notification-read" @click="markAlertRead(item)">
                        标记已读
                      </button>
                    </article>
                  </div>
                  <div v-else class="notification-empty">
                    {{ notificationsLoading ? '正在同步提醒...' : '暂无健康提醒' }}
                  </div>
                </div>
              </Transition>
            </div>

            <!-- 已登录显示用户头像 -->
            <div class="user-dropdown" @mouseenter="handleUserMenuEnter" @mouseleave="handleUserMenuLeave">

            <!-- 用户头像 -->
            <div class="user-avatar" :class="{ 'avatar-active': showUserDropdown }">
              <img v-if="userStore.userInfo?.avatar" :src="userStore.userInfo.avatar" alt="头像" />
              <span v-else class="avatar-placeholder">{{ avatarText }}</span>
            </div>

            <!-- 用户菜单面板 - 从头像右侧展开 -->
            <Transition name="menu-slide">
              <div v-if="showUserDropdown" class="user-menu-panel" @mouseenter="cancelUserTimer" @mouseleave="handleUserMenuLeave">
                <div class="menu-user-info">
                  <span class="menu-user-name">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</span>
                  <span class="menu-user-role">家属用户</span>
                </div>
                <div class="menu-divider"></div>
                <router-link to="/family/profile" class="menu-item" @click="handleMenuItemClick">
                  个人中心
                </router-link>
                <router-link to="/family/messages" class="menu-item" @click="handleMenuItemClick">
                  联系与留言
                </router-link>
                <router-link to="/family/announcements" class="menu-item" @click="handleMenuItemClick">
                  机构公告
                </router-link>
                <div class="menu-item menu-item--danger" @click="handleLogout">
                  退出登录
                </div>
              </div>
            </Transition>
            </div>
          </template>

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
          @mouseenter="cancelNavTimer"
          @mouseleave="handleNavMenuLeave"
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
              <span
                v-if="item.action === 'logout'"
                class="tesla-mobile-link tesla-mobile-link--danger"
                @click="handleLogout"
              >
                {{ item.label }}
              </span>
              <router-link
                v-else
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
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getNotifications, markNotificationRead } from '@/api/family'
import {
  buildNotificationPreview,
  countUnreadNotifications,
  notificationLevelType,
} from '@/views/family/familyNotificationsViewModel'
import { getElderlyEntryPath } from '@/layouts/portalNavigation'
import { useWebSocket } from '@/composables/useWebSocket'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const activeDropdown = ref(null)
const mobileOpen = ref(false)
const showUserDropdown = ref(false)
const showNotificationPanel = ref(false)
const notificationsLoading = ref(false)
const notifications = ref([])
const {
  connected: realtimeConnected,
  connect: connectRealtime,
  subscribeFamilyMessages,
} = useWebSocket({ autoConnect: false })
let leaveTimer = null
let familyMessageSubscription = null
let subscribedFamilyUserId = null

const isHomePage = computed(() => route.path === '/family')
const unreadNotificationCount = computed(() => countUnreadNotifications(notifications.value))
const latestNotifications = computed(() => buildNotificationPreview(notifications.value, 4))
const elderlyEntryPath = computed(() => getElderlyEntryPath(userStore.userInfo?.role))

// 计算头像文字（取名字首字母）
const avatarText = computed(() => {
  const name = userStore.userInfo?.realName || userStore.userInfo?.username || '?'
  return name.charAt(0).toUpperCase()
})

// 当前展开的下拉子项
const currentDropdownChildren = computed(() => {
  const item = menuItems.value.find(item => item.path === activeDropdown.value)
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
const menuItems = computed(() => [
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
  { path: '/family/messages', label: '联系' },
  { path: '/family/announcements', label: '公告' },
  { path: elderlyEntryPath.value, label: '老人端' },
  { path: '/family/about', label: '关于我们' },
])

// 移动端菜单项
const mobileItems = computed(() => {
  const items = [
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
    { path: '/family/messages', label: '联系与留言' },
    { path: '/family/announcements', label: '机构公告' },
    { path: elderlyEntryPath.value, label: '老人端' },
    { path: '/family/about', label: '关于我们' },
  ]

  if (userStore.userInfo) {
    items.push({ path: '/family/profile', label: '个人中心' })
    items.push({ path: '/login', label: '退出登录', action: 'logout' })
  } else {
    items.push({ path: '/login', label: '登录' })
  }

  return items
})

// 鼠标进入菜单项
function handleNavMenuEnter(item) {
  cancelNavTimer()
  if (item.children) {
    activeDropdown.value = item.path
  }
}

// 鼠标离开菜单项 - 延迟收起
function handleNavMenuLeave() {
  leaveTimer = setTimeout(() => {
    activeDropdown.value = null
  }, 150)
}

// 取消导航菜单离开定时器
function cancelNavTimer() {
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

// 显示用户下拉菜单
function handleUserMenuEnter() {
  cancelUserTimer()
  showUserDropdown.value = true
}

// 隐藏用户下拉菜单
function handleUserMenuLeave() {
  leaveTimer = setTimeout(() => {
    showUserDropdown.value = false
  }, 150)
}

// 取消用户菜单离开定时器
function cancelUserTimer() {
  if (leaveTimer) {
    clearTimeout(leaveTimer)
    leaveTimer = null
  }
}

// 点击菜单项
function handleMenuItemClick() {
  showUserDropdown.value = false
}

async function loadNotifications() {
  if (!userStore.userInfo) {
    notifications.value = []
    return
  }
  notificationsLoading.value = true
  try {
    const res = await getNotifications()
    notifications.value = Array.isArray(res.data) ? res.data : []
  } catch (error) {
    ElMessage.error(error.message || '健康提醒加载失败')
  } finally {
    notificationsLoading.value = false
  }
}

function toggleNotificationPanel() {
  showNotificationPanel.value = !showNotificationPanel.value
  showUserDropdown.value = false
  if (showNotificationPanel.value) {
    loadNotifications()
  }
}

async function markAlertRead(item) {
  try {
    await markNotificationRead(item.id)
    const source = notifications.value.find(notification => notification.id === item.id)
    if (source) {
      source.read = true
    }
    ElMessage.success('已标记为已读')
  } catch (error) {
    ElMessage.error(error.message || '通知状态更新失败')
  }
}

// 退出登录
async function handleLogout() {
  showUserDropdown.value = false
  try {
    await ElMessageBox.confirm(
      '确定要退出登录吗？',
      '退出确认',
      {
        confirmButtonText: '确定退出',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    await userStore.logout()
    notifications.value = []
    showNotificationPanel.value = false
    router.push('/')
    ElMessage.success('已退出登录')
  } catch {
    // 用户取消
  }
}

// 关闭移动端菜单当路由变化
watch(() => route.path, () => {
  mobileOpen.value = false
  showNotificationPanel.value = false
})

watch(
  () => userStore.userInfo?.id,
  (id) => {
    if (id) {
      loadNotifications()
    } else {
      notifications.value = []
      showNotificationPanel.value = false
    }
  },
)

watch(
  [() => userStore.userInfo?.id, () => userStore.userInfo?.role, realtimeConnected],
  ([id, role, isConnected]) => {
    if (familyMessageSubscription && subscribedFamilyUserId !== id) {
      familyMessageSubscription.unsubscribe?.()
      familyMessageSubscription = null
      subscribedFamilyUserId = null
    }
    if (!id || role !== 'family') {
      return
    }
    if (!isConnected) {
      connectRealtime()
      return
    }
    if (!familyMessageSubscription) {
      familyMessageSubscription = subscribeFamilyMessages(id, (message) => {
        ElMessage.success('收到新的家属留言回复')
        if (typeof window !== 'undefined') {
          window.dispatchEvent(new CustomEvent('baicaoyuan:family-message-received', { detail: message }))
        }
      })
      subscribedFamilyUserId = id
    }
  },
  { immediate: true },
)

onMounted(() => {
  if (userStore.userInfo) {
    loadNotifications()
  }
})
</script>

<style scoped>
/* Tesla风格导航栏 - 浅色主题 */
.tesla-portal--home {
  background: #000;
}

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

.tesla-portal--home .tesla-navbar:not(.has-dropdown) {
  background: linear-gradient(180deg, rgba(10, 14, 13, 0.38), rgba(10, 14, 13, 0));
  box-shadow: none;
}

.tesla-portal--home .tesla-navbar:not(.has-dropdown) .tesla-navbar-logo,
.tesla-portal--home .tesla-navbar:not(.has-dropdown) .tesla-navbar-link,
.tesla-portal--home .tesla-navbar:not(.has-dropdown) .tesla-navbar-mobile-btn {
  color: #ffffff;
  text-shadow: 0 1px 14px rgba(0, 0, 0, 0.38);
}

.tesla-portal--home .tesla-navbar:not(.has-dropdown) .tesla-navbar-link.active {
  color: #d9fff0;
}

.tesla-portal--home .tesla-navbar:not(.has-dropdown) .tesla-navbar-btn {
  color: #12201b;
  background: rgba(255, 255, 255, 0.86);
  backdrop-filter: blur(10px);
}

.tesla-portal--home .tesla-navbar:not(.has-dropdown) .tesla-navbar-btn:hover {
  background: #ffffff;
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

.notification-dropdown {
  position: relative;
}

.notification-button {
  height: 34px;
  padding: 0 0.9rem;
  border: 1px solid #e3e8e5;
  border-radius: 999px;
  color: #1a1a1a;
  background: rgba(255, 255, 255, 0.92);
  cursor: pointer;
  font-size: 13px;
  font-weight: 600;
  transition: all 0.2s ease;
}

.notification-button:hover {
  border-color: #00b864;
  color: #00a058;
}

.tesla-portal--home .tesla-navbar:not(.has-dropdown) .notification-button {
  color: #ffffff;
  border-color: rgba(255, 255, 255, 0.26);
  background: rgba(255, 255, 255, 0.14);
  backdrop-filter: blur(10px);
}

.notification-panel {
  position: absolute;
  top: calc(100% + 10px);
  right: -54px;
  width: 360px;
  max-width: min(360px, calc(100vw - 32px));
  padding: 14px;
  border: 1px solid #e8ecef;
  border-radius: 16px;
  background: #ffffff;
  box-shadow: 0 18px 48px rgba(0, 0, 0, 0.16);
  z-index: 120;
}

.notification-panel-header,
.notification-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.notification-panel-header {
  margin-bottom: 10px;
}

.notification-panel-header strong {
  color: #1a1a1a;
  font-size: 15px;
}

.notification-panel-header button,
.notification-read {
  border: 0;
  color: #00a058;
  background: transparent;
  cursor: pointer;
  font-size: 12px;
}

.notification-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.notification-item {
  padding: 12px;
  border: 1px solid #edf1ee;
  border-radius: 12px;
  background: #fbfcfb;
}

.notification-item.unread {
  border-color: #f0d8a6;
  background: #fffaf0;
}

.notification-title-row strong {
  color: #1a1a1a;
  font-size: 14px;
}

.notification-level {
  flex: none;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 11px;
}

.notification-level.warning {
  color: #9a5b00;
  background: #fff0cf;
}

.notification-level.danger {
  color: #bd2d2d;
  background: #ffe4e4;
}

.notification-level.info {
  color: #5f6870;
  background: #eef2f5;
}

.notification-meta {
  display: block;
  margin-top: 4px;
  color: #8b9691;
  font-size: 12px;
}

.notification-item p {
  margin: 8px 0 6px;
  color: #4f5d57;
  font-size: 13px;
  line-height: 1.6;
}

.notification-empty {
  padding: 28px 12px;
  border-radius: 12px;
  color: #8a9691;
  background: #f7faf8;
  text-align: center;
  font-size: 13px;
}

/* 用户下拉菜单 */
.user-dropdown {
  position: relative;
  display: flex;
  align-items: center;
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  transition: border-color 0.25s ease;
  flex-shrink: 0;
}

.user-avatar:hover,
.user-avatar.avatar-active {
  border-color: #00b864;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #00b864 0%, #00a058 100%);
  color: #ffffff;
  font-size: 14px;
  font-weight: 600;
}

/* 用户菜单面板 */
.user-menu-panel {
  position: absolute;
  right: 0;
  top: calc(100% + 10px);
  min-width: 160px;
  background: #ffffff;
  border: 1px solid #e8ecef;
  border-radius: 8px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
  overflow: hidden;
  z-index: 100;
}

.menu-user-info {
  padding: 14px 16px;
  background: linear-gradient(135deg, #f8fafb 0%, #ffffff 100%);
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.menu-user-name {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a1a;
}

.menu-user-role {
  font-size: 12px;
  color: #888888;
}

.menu-divider {
  height: 1px;
  background: #e8ecef;
}

.menu-item {
  display: block;
  padding: 12px 16px;
  font-size: 14px;
  color: #1a1a1a;
  text-decoration: none;
  cursor: pointer;
  transition: all 0.2s;
}

.menu-item:hover {
  background: #f8fafb;
  color: #00b864;
}

.menu-item--danger {
  color: #f56c6c;
}

.menu-item--danger:hover {
  background: #fef0f0;
  color: #f56c6c;
}

/* 菜单展开动画 */
.menu-slide-enter-active,
.menu-slide-leave-active {
  transition: all 0.2s ease;
}

.menu-slide-enter-from,
.menu-slide-leave-to {
  opacity: 0;
  transform: translateY(-6px);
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

.tesla-mobile-link--danger {
  color: #f56c6c;
  cursor: pointer;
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

.tesla-portal--home .tesla-main {
  padding-top: 0;
  background: #000;
}

/* Footer - 浅色主题 */
.tesla-footer {
  background: #f8fafb;
  padding: 4rem 2rem;
  border-top: 1px solid #f0f0f0;
}

.tesla-portal--home .tesla-footer {
  background: #000;
  border-top-color: rgba(255, 255, 255, 0.12);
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

.tesla-portal--home .tesla-footer-logo {
  color: #fff;
}

.tesla-footer-tagline {
  font-size: 0.875rem;
  color: #888888;
}

.tesla-portal--home .tesla-footer-tagline {
  color: rgba(255, 255, 255, 0.58);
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

.tesla-portal--home .tesla-footer-links a {
  color: rgba(255, 255, 255, 0.68);
}

.tesla-footer-links a:hover {
  color: #00b864;
}

.tesla-footer-copyright {
  font-size: 0.75rem;
  color: #aaaaaa;
}

.tesla-portal--home .tesla-footer-copyright {
  color: rgba(255, 255, 255, 0.42);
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
