<template>
  <div class="caregiver-page" v-loading="loading">
    <div class="page-heading">
      <div>
        <p class="eyebrow">Health Monitor</p>
        <h1>负责老人健康监控</h1>
      </div>
      <el-button type="primary" plain @click="loadElderly">刷新监控</el-button>
    </div>

    <section v-if="elderlyList.length" class="monitor-summary">
      <div>
        <span>监控人数</span>
        <strong>{{ elderlyList.length }}</strong>
      </div>
      <div>
        <span>需重点关注</span>
        <strong>{{ attentionCount }}</strong>
      </div>
      <p>健康监控页只看生命体征和异常风险；老人档案、服务关系和联系人信息放在“服务老人”。</p>
    </section>

    <section v-if="elderlyList.length" class="monitor-grid">
      <article
        v-for="elderly in sortedElderly"
        :key="elderly.id"
        class="monitor-card"
        :class="{ 'monitor-card--alert': isAttention(elderly.healthStatus) }"
      >
        <div class="resident-header">
          <div>
            <strong>{{ elderly.name }}</strong>
            <p>{{ elderly.roomNumber || '未分房' }} · {{ elderly.bedNumber || '未分床' }}</p>
          </div>
          <div class="tag-stack">
            <el-tag :type="healthStatusType(elderly.healthStatus)">
              {{ elderly.healthStatusName || '待评估' }}
            </el-tag>
            <el-tag size="small" effect="plain" type="info">{{ elderly.serviceRelationName || '轮班服务' }}</el-tag>
          </div>
        </div>

        <div class="metric-grid">
          <div class="metric-item">
            <span>心率</span>
            <strong>{{ formatMetric(elderly.heartRate, ' 次/分') }}</strong>
          </div>
          <div class="metric-item">
            <span>体温</span>
            <strong>{{ formatMetric(elderly.temperature, ' °C') }}</strong>
          </div>
          <div class="metric-item">
            <span>血压</span>
            <strong>{{ elderly.bloodPressure || '--' }}</strong>
          </div>
          <div class="metric-item">
            <span>血氧</span>
            <strong>{{ formatBloodOxygen(elderly.bloodOxygen) }}</strong>
          </div>
        </div>

        <div class="resident-footer">
          <span>护理等级：{{ elderly.careLevel || '待评估' }}</span>
          <span>最新记录：{{ formatDateTime(elderly.recordTime, 'YYYY-MM-DD HH:mm') || '暂无' }}</span>
        </div>
      </article>
    </section>

    <el-empty v-if="!loading && elderlyList.length === 0" description="暂无负责老人" />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getAssignedElderly } from '@/api/caregiver'
import { formatDateTime } from '@/utils/format'
import { formatBloodOxygen, formatMetric, healthStatusType } from './caregiverViewModel'

const loading = ref(false)
const elderlyList = ref([])
const attentionStatuses = new Set(['attention', 'warning', 'danger'])
const attentionCount = computed(() => elderlyList.value.filter(item => isAttention(item.healthStatus)).length)
const sortedElderly = computed(() => [...elderlyList.value].sort((left, right) => Number(isAttention(right.healthStatus)) - Number(isAttention(left.healthStatus))))

function isAttention(status) {
  return attentionStatuses.has(status)
}

async function loadElderly() {
  loading.value = true
  try {
    const res = await getAssignedElderly()
    elderlyList.value = Array.isArray(res.data) ? res.data : []
  } catch (error) {
    ElMessage.error(error.message || '健康监控数据加载失败')
  } finally {
    loading.value = false
  }
}

onMounted(loadElderly)
</script>

<style scoped>
.caregiver-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.page-heading h1 {
  margin: 4px 0 0;
  color: #172622;
  font-size: 28px;
  font-weight: 760;
}

.eyebrow {
  margin: 0;
  color: #7a8b85;
  font-size: 12px;
  letter-spacing: .14em;
  text-transform: uppercase;
}

.monitor-card {
  min-height: 282px;
  padding: 22px;
  border: 1px solid #dde8e2;
  border-radius: 22px;
  background: #fff;
  box-shadow: 0 14px 34px rgba(30, 56, 48, .05);
}

.monitor-card--alert {
  border-color: rgba(215, 128, 58, .38);
  background:
    linear-gradient(135deg, rgba(255, 246, 232, .95), rgba(255, 255, 255, .98) 46%),
    #fff;
}

.monitor-summary {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 22px;
  border: 1px solid #deebe4;
  border-radius: 22px;
  background:
    radial-gradient(circle at left top, rgba(107, 181, 146, .16), transparent 38%),
    #fff;
}

.monitor-summary div {
  min-width: 108px;
}

.monitor-summary span {
  color: #7a8b85;
  font-size: 12px;
}

.monitor-summary strong {
  display: block;
  margin-top: 4px;
  color: #183a32;
  font-size: 32px;
}

.monitor-summary p {
  margin: 0;
  color: #64766e;
  line-height: 1.7;
}

.monitor-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(360px, 1fr));
  gap: 18px;
}

.resident-header,
.resident-footer {
  display: flex;
  justify-content: space-between;
  gap: 16px;
}

.tag-stack {
  display: grid;
  justify-items: end;
  gap: 8px;
}

.resident-header strong {
  color: #172622;
  font-size: 20px;
}

.resident-header p,
.resident-footer {
  margin: 6px 0 0;
  color: #7a8b85;
  font-size: 13px;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin: 22px 0;
}

.metric-item {
  padding: 14px;
  border-radius: 14px;
  background: #f5f8f6;
}

.metric-item span {
  display: block;
  color: #7a8b85;
  font-size: 12px;
}

.metric-item strong {
  display: block;
  margin-top: 7px;
  color: #17372f;
  font-size: 21px;
}

@media (max-width: 720px) {
  .monitor-summary,
  .resident-header,
  .metric-grid,
  .resident-footer {
    grid-template-columns: 1fr;
    flex-direction: column;
    align-items: flex-start;
  }

  .monitor-grid {
    grid-template-columns: 1fr;
  }

  .tag-stack {
    justify-items: start;
  }
}
</style>
