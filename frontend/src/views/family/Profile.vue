<template>
  <div class="profile-page">
    <div class="profile-container" v-loading="loading">
      <section class="profile-hero">
        <p class="eyebrow">Family Center</p>
        <h1>个人中心</h1>
        <p>查看已绑定老人、健康提醒和近期照护状态。</p>
      </section>

      <section class="summary-grid">
        <div class="summary-card">
          <span>绑定老人</span>
          <strong>{{ elderlyList.length }}</strong>
        </div>
        <div class="summary-card">
          <span>未读提醒</span>
          <strong>{{ unreadCount }}</strong>
        </div>
        <div class="summary-card">
          <span>账号角色</span>
          <strong>家属</strong>
        </div>
      </section>

      <section class="content-grid">
        <el-card class="profile-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>已绑定老人</span>
              <router-link to="/family/report">查看报告</router-link>
            </div>
          </template>
          <div v-if="elderlyList.length" class="elderly-list">
            <div v-for="elderly in elderlyList" :key="elderly.id" class="elderly-item">
              <div>
                <strong>{{ elderly.name }}</strong>
                <p>{{ elderly.relation }} · {{ healthStatusText(elderly.healthStatus) }}</p>
              </div>
              <router-link :to="profileHealthTrendRoute(elderly.id)">健康趋势</router-link>
            </div>
          </div>
          <el-empty v-else description="暂无绑定老人" />
        </el-card>

        <el-card class="profile-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>健康提醒</span>
              <el-button link type="primary" @click="loadProfile">刷新</el-button>
            </div>
          </template>
          <div v-if="notifications.length" class="notification-list">
            <div
              v-for="item in notifications"
              :key="item.id"
              class="notification-item"
              :class="{ unread: !item.read }"
            >
              <div class="notification-main">
                <div class="notification-title-row">
                  <strong>{{ item.title }}</strong>
                  <el-tag :type="notificationLevelType(item.level)" size="small">
                    {{ item.level || 'info' }}
                  </el-tag>
                </div>
                <p>{{ item.elderlyName }}：{{ item.message }}</p>
                <span>{{ notificationTimeText(item.createTime) }}</span>
              </div>
              <el-button
                v-if="!item.read"
                size="small"
                type="primary"
                plain
                @click="markRead(item.id)"
              >
                标记已读
              </el-button>
            </div>
          </div>
          <el-empty v-else description="暂无健康提醒" />
        </el-card>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyElderly, getNotifications, markNotificationRead } from '@/api/family'
import {
  countUnreadNotifications,
  notificationLevelType,
  notificationTimeText,
} from './familyNotificationsViewModel'
import {
  profileHealthTrendRoute,
} from './familyProfileViewModel'

const loading = ref(false)
const elderlyList = ref([])
const notifications = ref([])

const unreadCount = computed(() => countUnreadNotifications(notifications.value))

onMounted(loadProfile)

async function loadProfile() {
  loading.value = true
  try {
    const [elderlyRes, notificationRes] = await Promise.all([
      getMyElderly(),
      getNotifications(),
    ])
    elderlyList.value = Array.isArray(elderlyRes.data) ? elderlyRes.data : []
    notifications.value = Array.isArray(notificationRes.data) ? notificationRes.data : []
  } catch (error) {
    ElMessage.error(error.message || '个人中心数据加载失败')
  } finally {
    loading.value = false
  }
}

async function markRead(id) {
  await markNotificationRead(id)
  ElMessage.success('已标记为已读')
  loadProfile()
}

function healthStatusText(status) {
  const mapping = {
    normal: '状态平稳',
    attention: '需要关注',
    warning: '重点关注',
  }
  return mapping[status] || '待评估'
}
</script>

<style scoped>
.profile-page {
  min-height: calc(100vh - 56px);
  padding: 96px 20px 56px;
  background: #ffffff;
}

.profile-container {
  max-width: 1200px;
  margin: 0 auto;
}

.profile-hero {
  margin-bottom: 32px;
  text-align: center;
}

.eyebrow {
  margin: 0 0 8px;
  color: #7b8f86;
  font-size: 12px;
  letter-spacing: .16em;
  text-transform: uppercase;
}

.profile-hero h1 {
  margin: 0;
  font-size: clamp(2.2rem, 5vw, 3.5rem);
  color: #1a1a1a;
  letter-spacing: -0.03em;
}

.profile-hero p {
  margin: 12px 0 0;
  color: #66736d;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
  margin-bottom: 24px;
}

.summary-card {
  padding: 24px;
  border: 1px solid #edf2ef;
  border-radius: 20px;
  background: #fbfcfb;
}

.summary-card span {
  display: block;
  color: #74837e;
  font-size: 14px;
}

.summary-card strong {
  display: block;
  margin-top: 10px;
  color: #17372f;
  font-size: 34px;
}

.content-grid {
  display: grid;
  grid-template-columns: minmax(0, 0.9fr) minmax(0, 1.1fr);
  gap: 22px;
}

.profile-card {
  border: 1px solid #edf2ef;
  border-radius: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.card-header a {
  color: #1f7a4d;
  font-size: 14px;
  text-decoration: none;
}

.elderly-list,
.notification-list {
  display: grid;
  gap: 12px;
}

.elderly-item,
.notification-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px;
  border: 1px solid #edf2ef;
  border-radius: 16px;
  background: #ffffff;
}

.elderly-item strong,
.notification-item strong {
  color: #172622;
}

.elderly-item p,
.notification-main p {
  margin: 6px 0 0;
  color: #66736d;
  font-size: 14px;
}

.elderly-item a {
  flex: 0 0 auto;
  color: #1f7a4d;
  font-size: 14px;
  text-decoration: none;
}

.notification-item.unread {
  border-color: rgba(31, 122, 77, 0.3);
  background: #f6fbf8;
}

.notification-main {
  flex: 1;
}

.notification-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.notification-main span {
  display: block;
  margin-top: 8px;
  color: #9aa7a2;
  font-size: 12px;
}

@media (max-width: 900px) {
  .summary-grid,
  .content-grid {
    grid-template-columns: 1fr;
  }
}
</style>
