<template>
  <div class="caregiver-page" v-loading="loading">
    <div class="page-heading">
      <div>
        <p class="eyebrow">Resident Care</p>
        <h1>服务老人</h1>
      </div>
      <el-button type="primary" plain @click="loadElderly">刷新老人列表</el-button>
    </div>

    <section class="resident-grid" v-if="elderlyList.length">
      <article v-for="elderly in elderlyList" :key="elderly.id" class="resident-card">
        <div class="resident-card__header">
          <div>
            <h2>{{ elderly.name }}</h2>
            <p>{{ elderly.genderName || '未知' }} · {{ elderly.age || '--' }} 岁 · {{ elderly.roomNumber || '未分房' }}</p>
          </div>
          <el-tag :type="serviceRelationType(elderly.serviceRelation)">
            {{ elderly.serviceRelationName || serviceRelationText(elderly.serviceRelation) }}
          </el-tag>
        </div>

        <div class="resident-profile">
          <span>床位 <strong>{{ elderly.bedNumber || '--' }}</strong></span>
          <span>护理等级 <strong>{{ elderly.careLevel || '待评估' }}</strong></span>
          <span>健康状态 <strong>{{ elderly.healthStatusName || '待评估' }}</strong></span>
          <span>当班护工 <strong>{{ elderly.currentCaregiverName || '--' }}</strong></span>
        </div>

        <div class="resident-notes">
          <div>
            <small>病史</small>
            <p>{{ elderly.medicalHistory || '暂无登记病史' }}</p>
          </div>
          <div>
            <small>过敏</small>
            <p>{{ elderly.allergies || '暂无过敏登记' }}</p>
          </div>
        </div>

        <div class="resident-contact">
          <span>紧急联系人：{{ elderly.emergencyContact || '--' }}</span>
          <span>联系电话：{{ elderly.emergencyPhone || '--' }}</span>
        </div>
      </article>
    </section>

    <el-empty v-else-if="!loading" description="暂无分配给你的老人" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getAssignedElderly } from '@/api/caregiver'
import { serviceRelationText, serviceRelationType } from './caregiverViewModel'

const loading = ref(false)
const elderlyList = ref([])

async function loadElderly() {
  loading.value = true
  try {
    const res = await getAssignedElderly()
    elderlyList.value = Array.isArray(res.data) ? res.data : []
  } catch (error) {
    ElMessage.error(error.message || '服务老人加载失败')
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

.resident-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
  gap: 18px;
}

.resident-card {
  padding: 22px;
  border: 1px solid #dde8e2;
  border-radius: 22px;
  background:
    radial-gradient(circle at top right, rgba(93, 166, 133, .12), transparent 34%),
    #fff;
  box-shadow: 0 16px 34px rgba(31, 59, 49, .05);
}

.resident-card__header,
.resident-contact {
  display: flex;
  justify-content: space-between;
  gap: 16px;
}

.resident-card h2 {
  margin: 0;
  color: #172622;
  font-size: 22px;
}

.resident-card p,
.resident-contact {
  margin: 6px 0 0;
  color: #70827b;
  font-size: 13px;
}

.resident-profile {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin: 22px 0;
}

.resident-profile span {
  padding: 14px;
  border-radius: 15px;
  color: #71817b;
  background: #f5f8f6;
  font-size: 12px;
}

.resident-profile strong {
  display: block;
  margin-top: 8px;
  color: #183a32;
  font-size: 17px;
}

.resident-notes {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 20px;
}

.resident-notes div {
  min-height: 92px;
  padding: 14px;
  border: 1px solid #e3eee8;
  border-radius: 16px;
  background: rgba(255, 255, 255, .75);
}

.resident-notes small {
  color: #7f9089;
  font-size: 12px;
}

.resident-notes p {
  margin: 8px 0 0;
  color: #32443d;
  line-height: 1.65;
}

@media (max-width: 720px) {
  .page-heading,
  .resident-card__header,
  .resident-contact {
    align-items: flex-start;
    flex-direction: column;
  }

  .resident-profile,
  .resident-notes {
    grid-template-columns: 1fr;
  }
}
</style>
