<template>
  <div class="caregiver-page" v-loading="loading">
    <div class="page-heading">
      <div>
        <p class="eyebrow">Institution Notices</p>
        <h1>通知公告</h1>
      </div>
      <el-button type="primary" plain @click="loadAnnouncements">刷新公告</el-button>
    </div>

    <div v-if="announcements.length" class="announcement-list">
      <article v-for="item in announcements" :key="item.id" class="announcement-card">
        <div class="announcement-meta">
          <el-tag size="small" :type="item.type === 'health' ? 'warning' : 'success'">
            {{ typeName(item.type) }}
          </el-tag>
          <span>{{ formatTime(item.publishTime) }}</span>
        </div>
        <h2>{{ item.title }}</h2>
        <p>{{ item.content }}</p>
      </article>
    </div>

    <el-empty v-else-if="!loading" description="暂无机构公告" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getAnnouncements } from '@/api/announcements'
import { apiErrorMessage } from '@/utils/apiError'

const announcements = ref([])
const loading = ref(false)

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
.caregiver-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
}

.eyebrow {
  margin: 0 0 6px;
  color: #5a756a;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: .12em;
  text-transform: uppercase;
}

.page-heading h1 {
  margin: 0;
  font-size: 30px;
}

.announcement-list {
  display: grid;
  gap: 16px;
}

.announcement-card {
  padding: 22px;
  border: 1px solid #dfe8e2;
  border-radius: 22px;
  background: #fff;
  box-shadow: 0 16px 36px rgba(24, 52, 43, .06);
}

.announcement-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  color: #6c7d76;
  font-size: 13px;
}

.announcement-card h2 {
  margin: 14px 0 10px;
  font-size: 20px;
}

.announcement-card p {
  margin: 0;
  color: #4d5d57;
  line-height: 1.8;
  white-space: pre-line;
}
</style>
