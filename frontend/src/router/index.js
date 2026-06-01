import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/family' },

    // 家属关怀端 (Tesla极简风)
    {
      path: '/family',
      component: () => import('@/layouts/PortalLayout.vue'),
      children: [
        { path: '', component: () => import('@/views/family/Home.vue') },
        // 活动子页
        { path: 'activities/taiji', component: () => import('@/views/family/activities/Taiji.vue') },
        { path: 'activities/calligraphy', component: () => import('@/views/family/activities/Calligraphy.vue') },
        { path: 'activities/chess', component: () => import('@/views/family/activities/Chess.vue') },
        { path: 'activities/walk', component: () => import('@/views/family/activities/Walk.vue') },
        { path: 'activities', component: () => import('@/views/family/Activities.vue') },
        // 健康子页
        { path: 'health/heart', component: () => import('@/views/family/health/Heart.vue') },
        { path: 'health/temperature', component: () => import('@/views/family/health/Temperature.vue') },
        { path: 'health/steps', component: () => import('@/views/family/health/Steps.vue') },
        { path: 'health/history', component: () => import('@/views/family/health/History.vue') },
        { path: 'health', component: () => import('@/views/family/Health.vue') },
        { path: 'report', component: () => import('@/views/family/Report.vue') },
        { path: 'about', component: () => import('@/views/family/About.vue') },
      ]
    },

    // 系统管理员后台 (Element Plus)
    {
      path: '/admin',
      component: () => import('@/layouts/AdminLayout.vue'),
      children: [
        { path: '', component: () => import('@/views/admin/Dashboard.vue') },
        { path: 'centers', component: () => import('@/views/admin/Centers.vue') },
        { path: 'users', component: () => import('@/views/admin/Users.vue') },
      ]
    },

    // 中心管理员后台 (Element Plus)
    {
      path: '/center',
      component: () => import('@/layouts/AdminLayout.vue'),
      children: [
        { path: '', component: () => import('@/views/center/Dashboard.vue') },
        { path: 'elderly', component: () => import('@/views/center/ElderlyList.vue') },
        { path: 'activities', component: () => import('@/views/center/Activities.vue') },
      ]
    },

    // 护工工作台 (Element Plus)
    {
      path: '/caregiver',
      component: () => import('@/layouts/AdminLayout.vue'),
      children: [
        { path: '', component: () => import('@/views/caregiver/Dashboard.vue') },
        { path: 'monitor', component: () => import('@/views/caregiver/Monitor.vue') },
        { path: 'tasks', component: () => import('@/views/caregiver/Tasks.vue') },
      ]
    },

    { path: '/login', component: () => import('@/views/Login.vue') },
    { path: '/notFound', component: () => import('@/views/404.vue') },
    { path: '/:pathMatch(.*)*', redirect: '/notFound' },
  ],
})

export default router
