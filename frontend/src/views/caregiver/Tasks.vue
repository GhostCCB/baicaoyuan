<template>
  <div class="caregiver-page">
    <div class="page-heading">
      <div>
        <p class="eyebrow">Task Board</p>
        <h1>任务管理</h1>
      </div>
      <div class="toolbar">
        <el-select v-model="status" placeholder="任务状态" clearable @change="reloadFirstPage">
          <el-option label="全部任务" value="" />
          <el-option label="待处理" value="pending" />
          <el-option label="已完成" value="completed" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
        <el-button type="primary" plain @click="loadTasks">刷新</el-button>
      </div>
    </div>

    <section v-if="activityHighlights.length" class="activity-task-strip">
      <article v-for="task in activityHighlights" :key="task.id" class="activity-task-card">
        <div class="activity-task-card__top">
          <el-tag type="success" size="small">{{ task.roleText }}</el-tag>
          <span>{{ task.timeText }}</span>
        </div>
        <strong>{{ task.title }}</strong>
        <p>{{ task.targetText }}</p>
        <small>{{ task.actionHint }}</small>
      </article>
    </section>

    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="tasks" empty-text="暂无任务">
        <el-table-column label="对象 / 地点" min-width="180">
          <template #default="{ row }">
            <div class="task-target">
              <el-tag size="small" :type="taskTargetType(row) === 'activity' ? 'success' : 'info'">
                {{ taskTargetType(row) === 'activity' ? '活动' : '老人' }}
              </el-tag>
              <span>{{ taskTargetText(row) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="任务内容" min-width="180">
          <template #default="{ row }">
            <strong class="task-title">{{ row.title }}</strong>
            <p class="task-desc">{{ row.description || '暂无说明' }}</p>
          </template>
        </el-table-column>
        <el-table-column label="任务类型" width="120">
          <template #default="{ row }">{{ row.taskTypeName || row.taskType }}</template>
        </el-table-column>
        <el-table-column label="计划时间" min-width="190">
          <template #default="{ row }">
            <span>{{ taskTimeText(row) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="taskStatusType(row.status)">{{ row.statusName || row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button
              v-if="taskTargetType(row) === 'activity'"
              size="small"
              plain
              @click="openParticipants(row)"
            >
              参与者
            </el-button>
            <el-button
              size="small"
              type="success"
              :disabled="row.status !== 'pending'"
              @click="finishTask(row)"
            >
              完成
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-row">
        <el-pagination
          background
          layout="prev, pager, next"
          :current-page="current"
          :page-size="size"
          :total="total"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="participantsVisible" :title="participantsTitle" width="760px">
      <el-table v-loading="participantsLoading" :data="participants" empty-text="暂无报名或签到老人">
        <el-table-column prop="elderlyName" label="老人" min-width="110" />
        <el-table-column label="房间/床位" min-width="150">
          <template #default="{ row }">{{ [row.roomNumber, row.bedNumber].filter(Boolean).join(' / ') || '--' }}</template>
        </el-table-column>
        <el-table-column prop="careLevel" label="护理等级" min-width="100">
          <template #default="{ row }">{{ row.careLevel || '--' }}</template>
        </el-table-column>
        <el-table-column label="参与状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 'signed' ? 'success' : 'info'">{{ row.statusName || row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-row">
        <el-pagination
          background
          layout="prev, pager, next"
          :current-page="participantPage"
          :page-size="participantSize"
          :total="participantTotal"
          @current-change="handleParticipantPageChange"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { completeTask, getTaskActivityParticipants, getTaskList } from '@/api/caregiver'
import { formatDateTime } from '@/utils/format'
import {
  buildActivityTaskHighlights,
  taskStatusType,
  taskTargetText,
  taskTargetType,
} from './caregiverViewModel'

const loading = ref(false)
const tasks = ref([])
const status = ref('')
const current = ref(1)
const size = ref(10)
const total = ref(0)
const participantsVisible = ref(false)
const participantsLoading = ref(false)
const participants = ref([])
const selectedTask = ref(null)
const participantPage = ref(1)
const participantSize = ref(10)
const participantTotal = ref(0)
const activityHighlights = computed(() => buildActivityTaskHighlights(tasks.value, 3))
const participantsTitle = computed(() => selectedTask.value ? `活动参与者 · ${taskTargetText(selectedTask.value)}` : '活动参与者')

async function loadTasks() {
  loading.value = true
  try {
    const res = await getTaskList({
      current: current.value,
      size: size.value,
      status: status.value || undefined,
    })
    tasks.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error(error.message || '任务列表加载失败')
  } finally {
    loading.value = false
  }
}

function reloadFirstPage() {
  current.value = 1
  loadTasks()
}

function handlePageChange(page) {
  current.value = page
  loadTasks()
}

function taskTimeText(row) {
  if (row.activityStartTime) {
    const start = formatDateTime(row.activityStartTime, 'YYYY-MM-DD HH:mm')
    const end = formatDateTime(row.activityEndTime, 'HH:mm')
    return end ? `${start}-${end}` : start
  }
  return formatDateTime(row.scheduledTime, 'YYYY-MM-DD HH:mm') || '--'
}

async function finishTask(row) {
  try {
    const { value } = await ElMessageBox.prompt('请输入本次照护完成备注', '完成任务', {
      confirmButtonText: '确认完成',
      cancelButtonText: '取消',
      inputPlaceholder: '例如：血压已记录，老人状态平稳',
    })
    await completeTask(row.id, { remark: value || '已完成' })
    ElMessage.success('任务已完成')
    loadTasks()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '任务完成失败')
    }
  }
}

async function openParticipants(row) {
  selectedTask.value = row
  participantPage.value = 1
  participantsVisible.value = true
  await loadParticipants()
}

async function loadParticipants() {
  if (!selectedTask.value?.id) return
  participantsLoading.value = true
  try {
    const res = await getTaskActivityParticipants(selectedTask.value.id, {
      current: participantPage.value,
      size: participantSize.value,
    })
    participants.value = res.data?.records || []
    participantTotal.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error(error.message || '活动参与者加载失败')
  } finally {
    participantsLoading.value = false
  }
}

function handleParticipantPageChange(page) {
  participantPage.value = page
  loadParticipants()
}

onMounted(loadTasks)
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

.toolbar {
  display: flex;
  gap: 12px;
}

.table-card {
  border: 0;
  border-radius: 18px;
}

.activity-task-strip {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 14px;
}

.activity-task-card {
  display: grid;
  gap: 9px;
  padding: 18px;
  border: 1px solid #dbe8e1;
  border-radius: 18px;
  background: linear-gradient(135deg, #fbfdfb 0%, #edf8f2 100%);
}

.activity-task-card__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.activity-task-card__top span,
.activity-task-card small {
  color: #71847c;
  font-size: 12px;
}

.activity-task-card strong {
  color: #172622;
  font-size: 18px;
}

.activity-task-card p {
  margin: 0;
  color: #52655e;
  line-height: 1.6;
}

.task-title {
  color: #172622;
}

.task-target {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #233a32;
  font-weight: 650;
}

.task-desc {
  margin: 6px 0 0;
  color: #7a8b85;
  font-size: 13px;
}

.pagination-row {
  display: flex;
  justify-content: flex-end;
  padding-top: 18px;
}
</style>
