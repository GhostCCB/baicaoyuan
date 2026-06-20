<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <div class="brand">
        <div class="brand-mark">百</div>
        <div>
          <p class="brand-name">百草园</p>
          <p class="brand-mode">{{ modeName }}</p>
        </div>
      </div>

      <div class="context-card">
        <span class="context-dot"></span>
        <div>
          <p class="context-label">{{ contextLabel }}</p>
          <p class="context-value">{{ contextValue }}</p>
        </div>
      </div>

      <nav class="admin-nav">
        <p class="nav-caption">工作区域</p>
        <el-menu :default-active="route.path" router>
          <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </el-menu-item>
        </el-menu>
      </nav>

      <div class="sidebar-footer">
        <span class="status-pulse"></span>
        <span>服务运行正常</span>
      </div>
    </aside>

    <section class="admin-workspace">
      <header class="admin-topbar">
        <div>
          <el-breadcrumb separator="·">
            <el-breadcrumb-item>{{ modeName }}</el-breadcrumb-item>
            <el-breadcrumb-item v-for="item in breadcrumbs" :key="item">{{ item }}</el-breadcrumb-item>
          </el-breadcrumb>
          <p class="topbar-date">{{ todayLabel }}</p>
        </div>

        <div class="topbar-actions">
          <button class="icon-button" aria-label="消息提醒">
            <el-badge :value="alertCount" :hidden="!alertCount">
              <el-icon :size="19"><Bell /></el-icon>
            </el-badge>
          </button>
          <el-dropdown trigger="click">
            <button class="user-chip">
              <span class="user-avatar">{{ userInitial }}</span>
              <span class="user-meta">
                <strong>{{ userStore.userInfo?.realName || userStore.userInfo?.username || '管理员' }}</strong>
                <small>{{ roleName }}</small>
              </span>
              <el-icon><ArrowDown /></el-icon>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>{{ contextValue }}</el-dropdown-item>
                <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="admin-main">
        <router-view />
      </main>
    </section>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getAdminMenu } from '@/config/adminMenus'
import { ROLE_NAMES } from '@/utils/constants'
import { useWebSocket } from '@/composables/useWebSocket'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const alertCount = ref(0)
const {
  connected: realtimeConnected,
  connect: connectRealtime,
  subscribeAlerts,
} = useWebSocket({ autoConnect: false })
let alertSubscription = null

const menuItems = computed(() => getAdminMenu(userStore.userInfo?.role))
const modeName = computed(() => {
  if (userStore.userInfo?.role === 'admin') return '系统运维'
  if (userStore.userInfo?.role === 'caregiver') return '护理工作台'
  return '机构管理'
})
const roleName = computed(() => ROLE_NAMES[userStore.userInfo?.role] || '管理员')
const contextLabel = computed(() => userStore.userInfo?.role === 'admin' ? '平台范围' : '当前机构')
const contextValue = computed(() => {
  if (userStore.userInfo?.role === 'admin') return '全平台'
  return userStore.userInfo?.centerName || `机构 #${userStore.userInfo?.centerId || '--'}`
})
const breadcrumbs = computed(() => route.matched
  .map(item => item.meta.title)
  .filter(title => title && title !== modeName.value))
const todayLabel = new Intl.DateTimeFormat('zh-CN', {
  year: 'numeric',
  month: 'long',
  day: 'numeric',
  weekday: 'long',
}).format(new Date())
const userInitial = computed(() => {
  const name = userStore.userInfo?.realName || userStore.userInfo?.username || '管'
  return name.slice(0, 1)
})

watch(
  () => route.query.denied,
  (denied) => {
    if (denied === '1') {
      ElMessage.warning('无权访问该管理区域，已返回你的工作台')
    }
  },
  { immediate: true },
)

watch(
  [() => userStore.userInfo?.role, realtimeConnected],
  ([role, isConnected]) => {
    if (role !== 'center_admin') {
      alertSubscription?.unsubscribe?.()
      alertSubscription = null
      return
    }
    if (!isConnected) {
      connectRealtime()
      return
    }
    if (!alertSubscription) {
      alertSubscription = subscribeAlerts((alert, event) => {
        alertCount.value += 1
        if (typeof window !== 'undefined') {
          window.dispatchEvent(new CustomEvent('baicaoyuan:health-alert-received', { detail: { alert, event } }))
        }
      })
    }
  },
  { immediate: true },
)

async function logout() {
  await userStore.logout()
  router.replace('/login')
}
</script>

<style scoped>
.admin-shell {
  --ink: #172622;
  --muted: #687773;
  --line: #dfe7e3;
  --jade: #176b57;
  --jade-soft: #e3f1eb;
  min-height: 100vh;
  display: flex;
  color: var(--ink);
  background: #f3f5f2;
}

.admin-sidebar {
  width: 248px;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  padding: 20px 16px 16px;
  color: #edf6f2;
  background:
    radial-gradient(circle at 20% 0%, rgba(85, 169, 137, .22), transparent 30%),
    linear-gradient(180deg, #17372f 0%, #102b25 100%);
  box-shadow: 10px 0 28px rgba(20, 44, 37, .08);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 4px 8px 20px;
}

.brand-mark {
  width: 42px;
  height: 42px;
  display: grid;
  place-items: center;
  border: 1px solid rgba(255, 255, 255, .28);
  border-radius: 14px 14px 14px 4px;
  color: #17372f;
  background: #d9eee4;
  font-size: 21px;
  font-weight: 800;
}

.brand-name,
.brand-mode,
.context-label,
.context-value,
.nav-caption,
.topbar-date {
  margin: 0;
}

.brand-name {
  font-size: 18px;
  font-weight: 750;
  letter-spacing: .12em;
}

.brand-mode {
  margin-top: 2px;
  color: #a9c5ba;
  font-size: 12px;
  letter-spacing: .16em;
}

.context-card {
  display: flex;
  gap: 10px;
  align-items: flex-start;
  margin: 4px 4px 24px;
  padding: 13px 14px;
  border: 1px solid rgba(255, 255, 255, .1);
  border-radius: 14px;
  background: rgba(255, 255, 255, .055);
}

.context-dot,
.status-pulse {
  width: 8px;
  height: 8px;
  flex: 0 0 auto;
  border-radius: 50%;
  background: #78d3a9;
  box-shadow: 0 0 0 4px rgba(120, 211, 169, .12);
}

.context-dot {
  margin-top: 5px;
}

.context-label {
  color: #93b2a7;
  font-size: 11px;
}

.context-value {
  margin-top: 3px;
  color: #f4fbf7;
  font-size: 13px;
  font-weight: 650;
}

.admin-nav {
  flex: 1;
}

.nav-caption {
  padding: 0 12px 8px;
  color: #78998d;
  font-size: 11px;
  letter-spacing: .16em;
}

.admin-nav :deep(.el-menu) {
  border: 0;
  background: transparent;
}

.admin-nav :deep(.el-menu-item) {
  height: 46px;
  margin-bottom: 5px;
  border-radius: 11px;
  color: #bcd1c9;
}

.admin-nav :deep(.el-menu-item:hover) {
  color: #fff;
  background: rgba(255, 255, 255, .08);
}

.admin-nav :deep(.el-menu-item.is-active) {
  color: #f5fffa;
  background: linear-gradient(90deg, rgba(90, 177, 143, .4), rgba(90, 177, 143, .16));
  box-shadow: inset 3px 0 #81d5b1;
}

.sidebar-footer {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 14px 12px 2px;
  border-top: 1px solid rgba(255, 255, 255, .08);
  color: #9db9af;
  font-size: 12px;
}

.admin-workspace {
  min-width: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  max-height: 100vh;
}

.admin-topbar {
  min-height: 74px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 12px 30px;
  border-bottom: 1px solid var(--line);
  background: rgba(251, 252, 250, .94);
  backdrop-filter: blur(16px);
}

.topbar-date {
  margin-top: 6px;
  color: var(--muted);
  font-size: 12px;
}

.topbar-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.icon-button,
.user-chip {
  border: 1px solid var(--line);
  background: #fff;
}

.icon-button {
  width: 40px;
  height: 40px;
  display: grid;
  place-items: center;
  border-radius: 12px;
  color: #465b54;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 176px;
  padding: 6px 10px 6px 7px;
  border-radius: 14px;
  cursor: pointer;
}

.user-avatar {
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  border-radius: 11px;
  color: #fff;
  background: var(--jade);
  font-weight: 700;
}

.user-meta {
  min-width: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.user-meta strong {
  font-size: 13px;
}

.user-meta small {
  margin-top: 2px;
  color: var(--muted);
}

.admin-main {
  min-height: 0;
  flex: 1;
  overflow: auto;
  padding: 28px 30px 40px;
}

@media (max-width: 900px) {
  .admin-sidebar {
    width: 76px;
    padding-inline: 10px;
  }

  .brand > div:last-child,
  .context-card,
  .nav-caption,
  .admin-nav :deep(.el-menu-item span),
  .sidebar-footer span:last-child {
    display: none;
  }

  .brand {
    justify-content: center;
    padding-inline: 0;
  }

  .admin-nav :deep(.el-menu-item) {
    justify-content: center;
    padding: 0 !important;
  }
}
</style>
