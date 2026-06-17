<template>
  <div class="family-activities">
    <!-- Hero Section -->
    <section class="hero-section">
      <h1 class="hero-title">精彩活动</h1>
      <p class="hero-subtitle">让父母的晚年生活更加丰富多彩</p>
    </section>

    <!-- Activities Grid -->
    <section class="activities-section">
      <div v-if="!isLoggedIn" class="login-hint">
        <h2>登录后可查看父母可参与的活动</h2>
        <p>家属账号登录后，可以选择已绑定老人并代为报名养老院活动。</p>
        <router-link class="login-link" :to="{ path: '/login', query: { redirect: '/family/activities' } }">
          点击登录
        </router-link>
      </div>

      <div v-else class="elderly-selector">
        <span>选择老人</span>
        <button
          v-for="elderly in elderlyList"
          :key="elderly.id"
          class="elderly-chip"
          :class="{ active: elderly.id === selectedElderlyId }"
          @click="selectElderly(elderly.id)"
        >
          {{ elderly.name }} · {{ elderly.relation }}
        </button>
      </div>

      <div class="activities-grid">
        <div class="activity-card" v-for="activity in displayActivities" :key="activity.id">
          <div class="activity-image">
            <span>{{ activity.location || activity.imagePlaceholder || '活动空间' }}</span>
          </div>
          <div class="activity-content">
            <h3 class="activity-title">{{ activity.title }}</h3>
            <p class="activity-desc">{{ activity.description }}</p>
            <span class="activity-date">{{ activity.date || formatActivityTime(activity.startTime) }}</span>
            <div v-if="isLoggedIn" class="activity-actions">
              <el-tag :type="activityParticipationType(activity.participationStatus)">
                {{ activity.participationStatusName || '未报名' }}
              </el-tag>
              <el-button
                :type="activityActionType(activity)"
                :plain="canCancelActivity(activity)"
                size="small"
                :disabled="isActivityActionDisabled(activity)"
                @click="handleActivityAction(activity)"
              >
                {{ activityActionLabel(activity) }}
              </el-button>
            </div>
            <div v-if="shouldShowActivityFeedback(activity)" class="activity-feedback">
              <strong>活动回顾</strong>
              <p>{{ activityFeedbackText(activity) }}</p>
            </div>
          </div>
        </div>
      </div>
      <el-empty v-if="isLoggedIn && !loading && displayActivities.length === 0" description="暂无可报名活动" />
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  cancelFamilyActivity,
  getElderlyActivities,
  getMyElderly,
  registerFamilyActivity,
} from '@/api/family'
import {
  activityActionLabel,
  activityActionType,
  activityFeedbackText,
  activityParticipationType,
  canCancelActivity,
  formatActivityTime,
  isActivityActionDisabled,
  shouldShowActivityFeedback,
} from './familyActivitiesViewModel'

const staticActivities = [
  {
    id: 1,
    title: '晨间太极班',
    description: '每天清晨的太极拳活动，帮助老人锻炼身体，修养心性',
    date: '每周一至周五 06:00',
    imagePlaceholder: '太极活动'
  },
  {
    id: 2,
    title: '书法交流课',
    description: '邀请书法大师指导，让老人在笔墨间感受中华文化魅力',
    date: '每周三 14:00',
    imagePlaceholder: '书法活动'
  },
  {
    id: 3,
    title: '健康讲座',
    description: '专业医生分享老年健康知识，解答养生疑惑',
    date: '每月第一个周六 10:00',
    imagePlaceholder: '健康讲座'
  },
  {
    id: 4,
    title: '生日会',
    description: '为当月生日的老人举办温馨的集体生日派对',
    date: '每月第二个周日 15:00',
    imagePlaceholder: '生日会'
  },
  {
    id: 5,
    title: '手工课堂',
    description: '折纸、剪纸、编织等手工艺活动，锻炼动手能力',
    date: '每周二、四 09:00',
    imagePlaceholder: '手工活动'
  },
  {
    id: 6,
    title: '棋牌娱乐',
    description: '麻将、象棋、扑克等休闲活动，增进老人间的友谊',
    date: '每日开放 14:00-17:00',
    imagePlaceholder: '棋牌活动'
  }
]

const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const loading = ref(false)
const elderlyList = ref([])
const selectedElderlyId = ref(null)
const familyActivities = ref([])
const displayActivities = computed(() => isLoggedIn.value ? familyActivities.value : staticActivities)

onMounted(() => {
  if (isLoggedIn.value) {
    loadElderly()
  }
})

async function loadElderly() {
  loading.value = true
  try {
    const res = await getMyElderly()
    elderlyList.value = Array.isArray(res.data) ? res.data : []
    selectedElderlyId.value = elderlyList.value[0]?.id ?? null
    if (selectedElderlyId.value) {
      await loadActivities()
    }
  } catch (error) {
    ElMessage.error(error.message || '活动数据加载失败')
  } finally {
    loading.value = false
  }
}

async function loadActivities() {
  if (!selectedElderlyId.value) {
    familyActivities.value = []
    return
  }
  const res = await getElderlyActivities(selectedElderlyId.value)
  familyActivities.value = Array.isArray(res.data) ? res.data : []
}

function selectElderly(elderlyId) {
  if (elderlyId === selectedElderlyId.value) {
    return
  }
  selectedElderlyId.value = elderlyId
  loadActivities()
}

async function registerActivity(activity) {
  if (!selectedElderlyId.value) {
    ElMessage.warning('请先选择老人')
    return
  }
  await registerFamilyActivity(selectedElderlyId.value, activity.id)
  ElMessage.success('活动报名成功')
  loadActivities()
}

async function cancelActivity(activity) {
  if (!selectedElderlyId.value) {
    ElMessage.warning('请先选择老人')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确认取消「${activity.title}」的报名吗？取消后仍可在有余量时重新报名。`,
      '取消报名确认',
      {
        confirmButtonText: '确认取消',
        cancelButtonText: '再想想',
        type: 'warning',
      },
    )
    await cancelFamilyActivity(selectedElderlyId.value, activity.id)
    ElMessage.success('已取消报名')
    loadActivities()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '取消报名失败')
    }
  }
}

function handleActivityAction(activity) {
  if (canCancelActivity(activity)) {
    cancelActivity(activity)
    return
  }
  registerActivity(activity)
}
</script>

<style scoped>
.family-activities {
  background: #ffffff;
  color: #1a1a1a;
  min-height: 100vh;
}

/* Hero Section */
.hero-section {
  height: 60vh;
  min-height: 400px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(180deg, #ffffff 0%, #f8fafb 100%);
  text-align: center;
  padding: 2rem;
}

.hero-title {
  font-size: clamp(2.5rem, 6vw, 4rem);
  font-weight: 700;
  color: #1a1a1a;
  letter-spacing: -0.02em;
  margin-bottom: 1rem;
}

.hero-subtitle {
  font-size: clamp(1rem, 2vw, 1.25rem);
  color: #666666;
  font-weight: 400;
}

/* Activities Section */
.activities-section {
  padding: 6rem 2rem;
  max-width: 1400px;
  margin: 0 auto;
}

.login-hint {
  max-width: 720px;
  margin: 0 auto 3rem;
  padding: 2rem;
  border: 1px solid #f0f0f0;
  border-radius: 1rem;
  background: #fbfcfb;
  text-align: center;
}

.login-hint h2 {
  margin-bottom: 0.75rem;
  font-size: 1.5rem;
}

.login-hint p {
  margin-bottom: 1.25rem;
  color: #666666;
}

.login-link {
  display: inline-flex;
  padding: 0.75rem 1.5rem;
  border-radius: 999px;
  color: #ffffff;
  background: #1f7a4d;
  text-decoration: none;
}

.elderly-selector {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  flex-wrap: wrap;
  margin-bottom: 2rem;
}

.elderly-selector span {
  color: #666666;
  font-size: 0.875rem;
}

.elderly-chip {
  padding: 0.6rem 1rem;
  border: 1px solid #e4ebe6;
  border-radius: 999px;
  color: #2f3d36;
  background: #ffffff;
  cursor: pointer;
}

.elderly-chip.active {
  border-color: #1f7a4d;
  color: #ffffff;
  background: #1f7a4d;
}

.activities-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 2rem;
}

.activity-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 0.5rem;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.activity-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.activity-image {
  height: 200px;
  background: linear-gradient(135deg, #f8fafb 0%, #e8f4ec 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.activity-image span {
  font-size: 0.875rem;
  color: #aaaaaa;
  letter-spacing: 0.1em;
}

.activity-content {
  padding: 1.5rem;
}

.activity-title {
  font-size: 1.25rem;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 0.75rem;
  letter-spacing: -0.01em;
}

.activity-desc {
  font-size: 0.875rem;
  color: #666666;
  line-height: 1.6;
  margin-bottom: 1rem;
}

.activity-date {
  font-size: 0.75rem;
  color: #00b864;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  font-weight: 500;
}

.activity-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  margin-top: 1.25rem;
}

.activity-feedback {
  margin-top: 1rem;
  padding: 0.9rem 1rem;
  border-radius: 14px;
  background: #f4fbf7;
  border: 1px solid #d9efe2;
}

.activity-feedback strong {
  display: block;
  color: #1f7a4d;
  margin-bottom: 0.35rem;
}

.activity-feedback p {
  margin: 0;
  color: #52615b;
  line-height: 1.7;
}

@media (max-width: 768px) {
  .activities-grid {
    grid-template-columns: 1fr;
  }

  .hero-section {
    height: 50vh;
    min-height: 300px;
  }
}
</style>
