import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getAuthRedirect, getRequiredRoleRedirect } from './authGuard'
import { getAdminHome, getRoleAccessRedirect, normalizeAdminPath } from './adminAccess'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/family' },

    // 家属关怀端 (Tesla极简风)
    {
      path: '/family',
      component: () => import('@/layouts/PortalLayout.vue'),
      children: [
        // 首页 - 不需要登录
        { path: '', component: () => import('@/views/family/Home.vue') },
        // 活动 - 不需要登录
        { path: 'activities/taiji', component: () => import('@/views/family/activities/Taiji.vue') },
        { path: 'activities/calligraphy', component: () => import('@/views/family/activities/Calligraphy.vue') },
        { path: 'activities/chess', component: () => import('@/views/family/activities/Chess.vue') },
        { path: 'activities/walk', component: () => import('@/views/family/activities/Walk.vue') },
        { path: 'activities', component: () => import('@/views/family/Activities.vue') },
        { path: 'announcements', component: () => import('@/views/family/Announcements.vue'), meta: { requiresAuth: true } },
        { path: 'about', component: () => import('@/views/family/About.vue') },
        { path: 'health/heart', component: () => import('@/views/family/health/Heart.vue'), meta: { requiresAuthPrompt: true } },
        { path: 'health/temperature', component: () => import('@/views/family/health/Temperature.vue'), meta: { requiresAuthPrompt: true } },
        { path: 'health/steps', component: () => import('@/views/family/health/Steps.vue'), meta: { requiresAuthPrompt: true } },
        { path: 'health/history', component: () => import('@/views/family/health/History.vue'), meta: { requiresAuthPrompt: true } },
        { path: 'health', component: () => import('@/views/family/Health.vue') },
        // AI报告
        { path: 'report', component: () => import('@/views/family/Report.vue'), meta: { requiresAuthPrompt: true } },
        { path: 'messages', component: () => import('@/views/family/Messages.vue'), meta: { requiresAuthPrompt: true } },
        // 个人中心 - 需要登录
        { path: 'profile', component: () => import('@/views/family/Profile.vue'), meta: { requiresAuth: true } },
      ]
    },

    // 管理员统一入口，由全局守卫按角色分流
    {
      path: '/admin',
      component: () => import('@/views/admin/AdminEntry.vue'),
      meta: { requiresAuth: true, roles: ['admin', 'center_admin'] },
    },

    // 养老机构管理者后台
    {
      path: '/admin/management',
      component: () => import('@/layouts/AdminLayout.vue'),
      meta: { requiresAuth: true, roles: ['center_admin'], title: '机构管理' },
      children: [
        { path: '', component: () => import('@/views/center/Dashboard.vue'), meta: { title: '工作台' } },
        { path: 'residents', component: () => import('@/views/center/ElderlyList.vue'), meta: { title: '老人档案' } },
        { path: 'staff', component: () => import('@/views/management/Staff.vue'), meta: { title: '人员管理' } },
        { path: 'schedules', component: () => import('@/views/management/Schedules.vue'), meta: { title: '排班与任务' } },
        { path: 'activities', component: () => import('@/views/center/Activities.vue'), meta: { title: '活动管理' } },
        { path: 'announcements', component: () => import('@/views/management/Announcements.vue'), meta: { title: '通知公告' } },
        { path: 'messages', component: () => import('@/views/management/FamilyMessages.vue'), meta: { title: '家属留言' } },
        { path: 'alerts', component: () => import('@/views/management/Alerts.vue'), meta: { title: '预警中心' } },
      ],
    },

    // 系统管理员后台
    {
      path: '/admin/system',
      component: () => import('@/layouts/AdminLayout.vue'),
      meta: { requiresAuth: true, roles: ['admin'], title: '系统运维' },
      children: [
        { path: '', component: () => import('@/views/admin/Dashboard.vue'), meta: { title: '系统概览' } },
        { path: 'centers', component: () => import('@/views/admin/Centers.vue'), meta: { title: '机构管理' } },
        { path: 'users', component: () => import('@/views/admin/Users.vue'), meta: { title: '账号权限' } },
        { path: 'business', component: () => import('@/views/admin/Business.vue'), meta: { title: '业务只读' } },
        { path: 'health', component: () => import('@/views/admin/SystemHealth.vue'), meta: { title: '系统健康' } },
        { path: 'logs', component: () => import('@/views/admin/OperationLogs.vue'), meta: { title: '操作日志' } },
        { path: 'configs', component: () => import('@/views/admin/Configs.vue'), meta: { title: '基础配置' } },
      ],
    },

    { path: '/center/:pathMatch(.*)*', redirect: to => normalizeAdminPath(to.path) },
    { path: '/Admin/:pathMatch(.*)*', redirect: to => normalizeAdminPath(to.path) },

    // 老人专属端，先搭建适老化框架，业务接口后续逐步接入
    {
      path: '/elderly',
      component: () => import('@/layouts/ElderlyLayout.vue'),
      meta: { requiresAuth: true, roles: ['elderly'], title: '老人端' },
      children: [
        { path: '', component: () => import('@/views/elderly/Home.vue'), meta: { title: '老人首页' } },
        { path: 'health', component: () => import('@/views/elderly/Health.vue'), meta: { title: '我的健康' } },
        { path: 'activities', component: () => import('@/views/elderly/Activities.vue'), meta: { title: '活动协助' } },
        { path: 'companion', component: () => import('@/views/elderly/Companion.vue'), meta: { title: 'AI陪伴' } },
        { path: 'contact', component: () => import('@/views/elderly/Contact.vue'), meta: { title: '联系护工' } },
      ],
    },

    // 护工工作台 (Element Plus)
    {
      path: '/caregiver',
      component: () => import('@/layouts/CaregiverLayout.vue'),
      meta: { requiresAuth: true, roles: ['caregiver'], title: '护工工作台' },
      children: [
        { path: '', component: () => import('@/views/caregiver/Dashboard.vue'), meta: { title: '今日工作台' } },
        { path: 'elderly', component: () => import('@/views/caregiver/Elderly.vue'), meta: { title: '服务老人' } },
        { path: 'monitor', component: () => import('@/views/caregiver/Monitor.vue'), meta: { title: '健康监控' } },
        { path: 'tasks', component: () => import('@/views/caregiver/Tasks.vue'), meta: { title: '任务管理' } },
        { path: 'schedule', component: () => import('@/views/caregiver/Schedule.vue'), meta: { title: '排班打卡' } },
        { path: 'messages', component: () => import('@/views/caregiver/Messages.vue'), meta: { title: '家属联系' } },
        { path: 'announcements', component: () => import('@/views/caregiver/Announcements.vue'), meta: { title: '通知公告' } },
      ]
    },

    { path: '/login', component: () => import('@/views/Login.vue') },
    { path: '/register', component: () => import('@/views/Register.vue') },
    { path: '/auth-required', component: () => import('@/views/AuthRequired.vue') },
    { path: '/notFound', component: () => import('@/views/404.vue') },
    { path: '/:pathMatch(.*)*', redirect: '/notFound' },
  ],
})

// 路由守卫
router.beforeEach(async (to) => {
  const userStore = useUserStore()
  const normalizedPath = normalizeAdminPath(to.path)

  if (normalizedPath !== to.path) {
    return {
      path: normalizedPath,
      query: to.query,
      hash: to.hash,
      replace: true,
    }
  }

  const authRedirect = getAuthRedirect(to, !!userStore.token)
  if (authRedirect) {
    return authRedirect
  }

  if (userStore.token && !userStore.userInfo) {
    await userStore.fetchUserInfo()
  }

  if (!userStore.token && to.matched.some(record => record.meta.requiresAuth)) {
    return {
      path: '/login',
      query: { redirect: to.fullPath },
    }
  }

  const requiredRoleRedirect = getRequiredRoleRedirect(to, userStore.roles)
  if (requiredRoleRedirect) {
    return requiredRoleRedirect
  }

  if (to.path === '/admin') {
    return getAdminHome(userStore.userInfo?.role) || '/family'
  }

  return getRoleAccessRedirect(to.path, userStore.roles) || true
})

export default router
