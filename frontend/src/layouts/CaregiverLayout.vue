<template>
  <div class="caregiver-shell">
    <aside class="caregiver-sidebar">
      <div class="brand-block">
        <div class="brand-mark">护</div>
        <div>
          <p class="brand-name">百草园护工端</p>
          <p class="brand-subtitle">Care Team Console</p>
        </div>
      </div>

      <div class="shift-card">
        <span class="shift-dot"></span>
        <div>
          <p>今日状态</p>
          <strong>{{ todayLabel }}</strong>
        </div>
      </div>

      <nav class="caregiver-nav">
        <p class="nav-caption">护理工作区</p>
        <el-menu :default-active="route.path" router>
          <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </el-menu-item>
        </el-menu>
      </nav>

      <div class="sidebar-note">
        <strong>交班提醒</strong>
        <span>完成任务后请及时记录备注，便于家属和管理者追踪。</span>
      </div>
    </aside>

    <section class="caregiver-workspace">
      <header class="caregiver-topbar">
        <div>
          <el-breadcrumb separator="·">
            <el-breadcrumb-item>护理工作台</el-breadcrumb-item>
            <el-breadcrumb-item v-for="item in breadcrumbs" :key="item">{{ item }}</el-breadcrumb-item>
          </el-breadcrumb>
          <p class="topbar-copy">面向一线护工的排班、老人照护、健康监控和家属沟通工作区。</p>
        </div>

        <el-dropdown trigger="click">
          <button class="caregiver-user">
            <span class="caregiver-avatar">{{ userInitial }}</span>
            <span>
              <strong>{{ userStore.userInfo?.realName || userStore.userInfo?.username || '护工' }}</strong>
              <small>{{ userStore.userInfo?.centerName || `机构 #${userStore.userInfo?.centerId || '--'}` }}</small>
            </span>
            <el-icon><ArrowDown /></el-icon>
          </button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item disabled>护工账号</el-dropdown-item>
              <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </header>

      <main class="caregiver-main">
        <router-view />
      </main>
    </section>
  </div>
</template>

<script setup>
import { computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { getAdminMenu } from '@/config/adminMenus'
import { useUserStore } from '@/stores/user'
import { useWebSocket } from '@/composables/useWebSocket'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const menuItems = getAdminMenu('caregiver')
const {
  connected: realtimeConnected,
  connect: connectRealtime,
  subscribeCaregiverTasks,
} = useWebSocket({ autoConnect: false })
let caregiverTaskSubscription = null
let subscribedCaregiverId = null

const breadcrumbs = computed(() => route.matched
  .map(item => item.meta.title)
  .filter(Boolean))

const userInitial = computed(() => {
  const name = userStore.userInfo?.realName || userStore.userInfo?.username || '护'
  return name.slice(0, 1)
})

const todayLabel = new Intl.DateTimeFormat('zh-CN', {
  month: 'long',
  day: 'numeric',
  weekday: 'long',
}).format(new Date())

watch(
  () => route.query.denied,
  (denied) => {
    if (denied === '1') {
      ElMessage.warning('无权访问该区域，已返回护工工作台')
    }
  },
  { immediate: true },
)

watch(
  [() => userStore.userInfo?.id, () => userStore.userInfo?.role, realtimeConnected],
  ([id, role, isConnected]) => {
    if (caregiverTaskSubscription && subscribedCaregiverId !== id) {
      caregiverTaskSubscription.unsubscribe?.()
      caregiverTaskSubscription = null
      subscribedCaregiverId = null
    }
    if (!id || role !== 'caregiver') {
      return
    }
    if (!isConnected) {
      connectRealtime()
      return
    }
    if (!caregiverTaskSubscription) {
      caregiverTaskSubscription = subscribeCaregiverTasks(id, (task, event) => {
        const action = event.eventType === 'created' ? '收到新的护理任务' : '护理任务状态已更新'
        ElMessage.info(`${action}：${task.title || '请查看任务管理'}`)
        if (typeof window !== 'undefined') {
          window.dispatchEvent(new CustomEvent('baicaoyuan:caregiver-task-updated', { detail: { task, event } }))
        }
      })
      subscribedCaregiverId = id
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
.caregiver-shell {
  --care-ink: #172622;
  --care-muted: #66756f;
  --care-line: #dde7e2;
  --care-green: #1e7b63;
  min-height: 100vh;
  display: flex;
  color: var(--care-ink);
  background:
    radial-gradient(circle at top right, rgba(83, 151, 122, .12), transparent 30%),
    #f4f7f4;
}

.caregiver-sidebar {
  width: 266px;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  padding: 22px 16px 18px;
  color: #ecf8f3;
  background:
    linear-gradient(160deg, rgba(255, 255, 255, .08), transparent 34%),
    linear-gradient(180deg, #183a32 0%, #0f2722 100%);
}

.brand-block {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 2px 8px 22px;
}

.brand-mark {
  width: 44px;
  height: 44px;
  display: grid;
  place-items: center;
  border-radius: 15px 15px 5px;
  color: #16372f;
  background: #dff2e8;
  font-size: 22px;
  font-weight: 800;
}

.brand-name,
.brand-subtitle,
.shift-card p,
.shift-card strong,
.nav-caption {
  margin: 0;
}

.brand-name {
  font-size: 17px;
  font-weight: 760;
}

.brand-subtitle {
  margin-top: 3px;
  color: #a9c8bc;
  font-size: 11px;
  letter-spacing: .14em;
  text-transform: uppercase;
}

.shift-card {
  display: flex;
  align-items: flex-start;
  gap: 11px;
  margin: 0 4px 22px;
  padding: 14px;
  border: 1px solid rgba(255, 255, 255, .1);
  border-radius: 16px;
  background: rgba(255, 255, 255, .06);
}

.shift-dot {
  width: 9px;
  height: 9px;
  margin-top: 5px;
  border-radius: 50%;
  background: #82d6b0;
  box-shadow: 0 0 0 5px rgba(130, 214, 176, .13);
}

.shift-card p {
  color: #9fbcaf;
  font-size: 11px;
}

.shift-card strong {
  display: block;
  margin-top: 4px;
  color: #fff;
  font-size: 13px;
}

.caregiver-nav {
  flex: 1;
}

.nav-caption {
  padding: 0 12px 8px;
  color: #7fa092;
  font-size: 11px;
  letter-spacing: .16em;
}

.caregiver-nav :deep(.el-menu) {
  border: 0;
  background: transparent;
}

.caregiver-nav :deep(.el-menu-item) {
  height: 47px;
  margin-bottom: 6px;
  border-radius: 13px;
  color: #bfd6cd;
}

.caregiver-nav :deep(.el-menu-item:hover) {
  color: #fff;
  background: rgba(255, 255, 255, .08);
}

.caregiver-nav :deep(.el-menu-item.is-active) {
  color: #fff;
  background: linear-gradient(90deg, rgba(117, 211, 171, .36), rgba(117, 211, 171, .12));
  box-shadow: inset 3px 0 #94e0bf;
}

.sidebar-note {
  display: grid;
  gap: 6px;
  padding: 14px;
  border-top: 1px solid rgba(255, 255, 255, .08);
  color: #a9c8bc;
  font-size: 12px;
  line-height: 1.6;
}

.sidebar-note strong {
  color: #f5fffa;
}

.caregiver-workspace {
  min-width: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  max-height: 100vh;
}

.caregiver-topbar {
  min-height: 78px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 14px 30px;
  border-bottom: 1px solid var(--care-line);
  background: rgba(252, 253, 251, .92);
  backdrop-filter: blur(16px);
}

.topbar-copy {
  margin: 7px 0 0;
  color: var(--care-muted);
  font-size: 12px;
}

.caregiver-user {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 190px;
  padding: 7px 10px 7px 7px;
  border: 1px solid var(--care-line);
  border-radius: 15px;
  background: #fff;
  cursor: pointer;
}

.caregiver-avatar {
  width: 36px;
  height: 36px;
  display: grid;
  place-items: center;
  border-radius: 12px;
  color: #fff;
  background: var(--care-green);
  font-weight: 740;
}

.caregiver-user span:nth-child(2) {
  min-width: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.caregiver-user strong {
  color: var(--care-ink);
  font-size: 13px;
}

.caregiver-user small {
  margin-top: 2px;
  color: var(--care-muted);
}

.caregiver-main {
  min-height: 0;
  flex: 1;
  overflow: auto;
  padding: 28px 30px 40px;
}

@media (max-width: 900px) {
  .caregiver-sidebar {
    width: 78px;
    padding-inline: 10px;
  }

  .brand-block > div:last-child,
  .shift-card,
  .nav-caption,
  .caregiver-nav :deep(.el-menu-item span),
  .sidebar-note {
    display: none;
  }

  .brand-block {
    justify-content: center;
    padding-inline: 0;
  }

  .caregiver-nav :deep(.el-menu-item) {
    justify-content: center;
    padding: 0 !important;
  }
}
</style>
