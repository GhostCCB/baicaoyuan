<template>
  <section class="family-announcements">
    <div class="announcement-hero">
      <p>Institution Notices</p>
      <h1>机构公告</h1>
      <span>查看养老院发布的活动提醒、探访安排和服务通知。</span>
    </div>

    <div v-if="announcements.length" class="announcement-list">
      <article v-for="item in announcements" :key="item.id" class="announcement-card">
        <div class="announcement-meta">
          <span>{{ typeName(item.type) }}</span>
          <small>{{ formatTime(item.publishTime) }}</small>
        </div>
        <h2>{{ item.title }}</h2>
        <p>{{ item.content }}</p>
      </article>
    </div>

    <el-empty v-else-if="!loading" description="暂无机构公告" />
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getAnnouncements } from '@/api/announcements'
import { apiErrorMessage } from '@/utils/apiError'

const loading = ref(false)
const announcements = ref([])

async function loadAnnouncements() {
  loading.value = true
  try {
    const res = await getAnnouncements()
    announcements.value = Array.isArray(res.data) ? res.data : []
  } catch (error) {
    ElMessage.error(apiErrorMessage(error, '公告加载失败'))
  } finally {
    loading.value = false
  }
}

function formatTime(value) {
  return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '--'
}

function typeName(type) {
  return { notice: '通知', activity: '活动', health: '健康', visit: '探访' }[type] || '通知'
}

onMounted(loadAnnouncements)
</script>

<style scoped>
.family-announcements {
  min-height: 72vh;
  padding: 128px min(8vw, 96px) 72px;
  color: #17221f;
  background: #f6f7f4;
}

.announcement-hero {
  max-width: 860px;
  margin: 0 auto 36px;
}

.announcement-hero p {
  margin: 0 0 12px;
  color: #5d756b;
  font-size: 13px;
  font-weight: 800;
  letter-spacing: .16em;
  text-transform: uppercase;
}

.announcement-hero h1 {
  margin: 0 0 12px;
  font-size: clamp(40px, 6vw, 72px);
  letter-spacing: -.05em;
}

.announcement-hero span {
  color: #5b6964;
  font-size: 18px;
}

.announcement-list {
  max-width: 860px;
  margin: 0 auto;
  display: grid;
  gap: 18px;
}

.announcement-card {
  padding: 28px;
  border-radius: 28px;
  background: #fff;
  box-shadow: 0 24px 60px rgba(23, 34, 31, .08);
}

.announcement-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  color: #5d756b;
  font-weight: 700;
}

.announcement-card h2 {
  margin: 16px 0 12px;
  font-size: 26px;
}

.announcement-card p {
  margin: 0;
  color: #4f5f59;
  font-size: 16px;
  line-height: 1.9;
  white-space: pre-line;
}
</style>
