<template>
  <div class="report-page">
    <AuthPrompt v-if="!isLoggedIn" description="该功能需要登录后才能查看，请先登录您的账号" />

    <section v-else class="report-shell">
      <header class="report-header">
        <div>
          <p class="report-eyebrow">Family Insight</p>
          <h1 class="report-title">健康陪伴报告</h1>
          <p class="report-subtitle">查看已关联长者的阶段报告，让日常守护更具体、更安心。</p>
        </div>
        <el-button
          class="report-generate-button"
          type="primary"
          round
          :loading="generating"
          :disabled="!selectedElderlyId"
          @click="generateReport"
        >
          生成近7日报告
        </el-button>
      </header>

      <div class="elderly-section">
        <p class="section-label">已关联长者</p>
        <div v-if="elderlyLoading" class="state-card">正在加载关联信息...</div>
        <div v-else-if="elderlyList.length" class="elderly-list">
          <button
            v-for="elderly in elderlyList"
            :key="elderly.id"
            type="button"
            class="elderly-card"
            :class="{ active: elderly.id === selectedElderlyId }"
            @click="selectElderly(elderly.id)"
          >
            <span class="elderly-card__name">{{ elderly.name }}</span>
            <span class="elderly-card__meta">{{ elderly.relation }} · {{ formatHealthStatus(elderly.healthStatus) }}</span>
          </button>
        </div>
        <div v-else class="state-card">当前账号还没有关联长者信息。</div>
      </div>

      <div v-if="selectedElderly" class="summary-card">
        <div>
          <p class="summary-card__label">当前查看</p>
          <h2 class="summary-card__title">{{ selectedElderly.name }}</h2>
        </div>
        <div class="summary-card__stats">
          <div>
            <span class="summary-card__label">关系</span>
            <strong>{{ selectedElderly.relation }}</strong>
          </div>
          <div>
            <span class="summary-card__label">健康状态</span>
            <strong>{{ formatHealthStatus(selectedElderly.healthStatus) }}</strong>
          </div>
          <div>
            <span class="summary-card__label">报告数量</span>
            <strong>{{ reports.length }}</strong>
          </div>
        </div>
      </div>

      <div class="report-list-section">
        <p class="section-label">阶段报告</p>
        <div v-if="reportsLoading" class="state-card">正在加载健康报告...</div>
        <div v-else-if="reports.length" class="report-list">
          <article v-for="report in reports" :key="report.id" class="report-card">
            <div class="report-card__top">
              <div>
                <p class="report-card__date">{{ formatDate(report.reportDate) }}</p>
                <h3 class="report-card__period">{{ report.period || '阶段报告' }}</h3>
              </div>
              <div class="report-card__badges">
                <el-tag :type="reportGenerationMode(report).type">{{ reportGenerationMode(report).label }}</el-tag>
                <span class="report-card__status">{{ formatStatus(report.status) }}</span>
              </div>
            </div>

            <div class="report-card__content">
              <section>
                <p class="report-card__label">生成方式</p>
                <p>{{ reportGenerationMode(report).description }}</p>
              </section>
              <section>
                <p class="report-card__label">摘要</p>
                <p>{{ report.summary || '暂无摘要' }}</p>
              </section>
              <section>
                <p class="report-card__label">分析</p>
                <p>{{ report.analysis || '暂无分析内容' }}</p>
              </section>
              <section>
                <p class="report-card__label">建议</p>
                <p>{{ report.suggestion || '暂无建议' }}</p>
              </section>
            </div>
          </article>
        </div>
        <div v-else class="state-card">暂时还没有可查看的健康报告。</div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getHealthReport, getMyElderly, requestReport } from '@/api/family'
import AuthPrompt from '@/components/AuthPrompt.vue'
import { reportGenerationMode } from './familyHealthOverviewViewModel'

const userStore = useUserStore()
const isLoggedIn = computed(() => !!localStorage.getItem('token') || !!userStore.token)

const elderlyList = ref([])
const selectedElderlyId = ref(null)
const reports = ref([])
const elderlyLoading = ref(false)
const reportsLoading = ref(false)
const generating = ref(false)

const selectedElderly = computed(() =>
  elderlyList.value.find(elderly => elderly.id === selectedElderlyId.value) || null,
)

onMounted(() => {
  if (isLoggedIn.value) {
    loadElderlyList()
  }
})

async function loadElderlyList() {
  elderlyLoading.value = true
  try {
    const res = await getMyElderly()
    elderlyList.value = Array.isArray(res.data) ? res.data : []
    selectedElderlyId.value = elderlyList.value[0]?.id ?? null

    if (selectedElderlyId.value) {
      await loadReports(selectedElderlyId.value)
    } else {
      reports.value = []
    }
  } catch (error) {
    elderlyList.value = []
    reports.value = []
    ElMessage.error(error.message || '加载关联长者失败')
  } finally {
    elderlyLoading.value = false
  }
}

async function loadReports(elderlyId) {
  reportsLoading.value = true
  try {
    const res = await getHealthReport(elderlyId)
    reports.value = Array.isArray(res.data) ? res.data : []
  } catch (error) {
    reports.value = []
    ElMessage.error(error.message || '加载健康报告失败')
  } finally {
    reportsLoading.value = false
  }
}

function selectElderly(elderlyId) {
  if (elderlyId === selectedElderlyId.value) {
    return
  }
  selectedElderlyId.value = elderlyId
  loadReports(elderlyId)
}

async function generateReport() {
  if (!selectedElderlyId.value) {
    return
  }

  generating.value = true
  try {
    await requestReport(selectedElderlyId.value)
    ElMessage.success('健康报告已生成')
    await loadReports(selectedElderlyId.value)
  } catch (error) {
    ElMessage.error(error.message || '生成健康报告失败')
  } finally {
    generating.value = false
  }
}

function formatDate(dateTime) {
  if (!dateTime) {
    return '暂无时间'
  }
  return String(dateTime).replace('T', ' ').slice(0, 16)
}

function formatHealthStatus(status) {
  const mapping = {
    normal: '状态平稳',
    attention: '需要关注',
    warning: '重点关注',
  }
  return mapping[status] || '待评估'
}

function formatStatus(status) {
  const mapping = {
    generated: '已生成',
    pending: '生成中',
    failed: '生成失败',
  }
  return mapping[status] || '待更新'
}
</script>

<style scoped>
.report-page {
  min-height: 100vh;
  background: #ffffff;
}

.report-shell {
  width: min(1080px, calc(100% - 48px));
  margin: 0 auto;
  padding: 104px 0 88px;
}

.report-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 40px;
}

.report-generate-button {
  flex: 0 0 auto;
  min-width: 148px;
  min-height: 44px;
  border: 0;
  background: #171a20;
  color: #ffffff;
  font-weight: 600;
  box-shadow: 0 14px 30px rgba(23, 26, 32, 0.18);
  transition: transform 0.2s ease, background 0.2s ease, box-shadow 0.2s ease;
}

.report-generate-button:hover,
.report-generate-button:focus {
  background: #2a2d33;
  color: #ffffff;
  transform: translateY(-1px);
}

.report-generate-button.is-disabled {
  background: #d4d7dc;
  box-shadow: none;
}

.report-eyebrow {
  margin: 0 0 12px;
  font-size: 12px;
  letter-spacing: 0.24em;
  text-transform: uppercase;
  color: #7a7a7a;
}

.report-title {
  margin: 0;
  font-size: clamp(36px, 5vw, 56px);
  font-weight: 700;
  letter-spacing: -0.03em;
  color: #171a20;
}

.report-subtitle {
  max-width: 640px;
  margin: 18px 0 0;
  font-size: 18px;
  line-height: 1.8;
  color: #5f6672;
}

.section-label {
  margin: 0 0 16px;
  font-size: 13px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: #8a9099;
}

.elderly-section,
.report-list-section {
  margin-top: 32px;
}

.elderly-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.elderly-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
  padding: 20px 22px;
  border: 1px solid #e6e8eb;
  border-radius: 20px;
  background: #ffffff;
  color: #171a20;
  cursor: pointer;
  transition: transform 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
}

.elderly-card:hover {
  transform: translateY(-2px);
  border-color: #111111;
  box-shadow: 0 18px 30px rgba(23, 26, 32, 0.08);
}

.elderly-card.active {
  border-color: #171a20;
  background: #171a20;
  color: #ffffff;
}

.elderly-card__name {
  font-size: 22px;
  font-weight: 600;
}

.elderly-card__meta {
  font-size: 14px;
  color: inherit;
  opacity: 0.74;
}

.summary-card {
  margin-top: 28px;
  padding: 24px 28px;
  border-radius: 24px;
  background: #f5f5f5;
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 20px;
}

.summary-card__title {
  margin: 6px 0 0;
  font-size: 28px;
  color: #171a20;
}

.summary-card__stats {
  display: flex;
  flex-wrap: wrap;
  gap: 28px;
}

.summary-card__stats div {
  min-width: 96px;
}

.summary-card__label {
  display: block;
  margin-bottom: 8px;
  font-size: 12px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #8a9099;
}

.report-list {
  display: grid;
  gap: 20px;
}

.report-card {
  padding: 28px;
  border: 1px solid #e6e8eb;
  border-radius: 28px;
  background: #ffffff;
  box-shadow: 0 18px 40px rgba(23, 26, 32, 0.05);
}

.report-card__top {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
  margin-bottom: 24px;
}

.report-card__date {
  margin: 0 0 8px;
  font-size: 14px;
  color: #7a7a7a;
}

.report-card__period {
  margin: 0;
  font-size: 24px;
  color: #171a20;
}

.report-card__status {
  display: inline-flex;
  align-items: center;
  min-height: 32px;
  padding: 0 14px;
  border-radius: 999px;
  background: #f2f4f7;
  color: #171a20;
  font-size: 13px;
  font-weight: 600;
}

.report-card__badges {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.report-card__content {
  display: grid;
  gap: 18px;
}

.report-card__content p {
  margin: 0;
  line-height: 1.9;
  color: #49505a;
}

.report-card__label {
  margin-bottom: 8px !important;
  font-size: 13px;
  font-weight: 600;
  color: #171a20 !important;
}

.state-card {
  padding: 26px 28px;
  border-radius: 24px;
  background: #f7f7f7;
  color: #6b7280;
}

@media (max-width: 768px) {
  .report-shell {
    width: calc(100% - 32px);
    padding: 88px 0 64px;
  }

  .summary-card {
    padding: 20px;
  }

  .report-header {
    flex-direction: column;
  }

  .report-card {
    padding: 22px 20px;
  }

  .report-card__top {
    flex-direction: column;
  }
}
</style>
