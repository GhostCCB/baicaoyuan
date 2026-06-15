<template>
  <div class="admin-page schedules-page">
    <PageHeader
      eyebrow="Care Coordination"
      title="排班与护理任务"
      description="管理护工白班、晚班、夜班安排，并把护理任务或活动组织任务派发到具体人员。"
    >
      <template #actions>
        <el-button type="primary" @click="openScheduleDialog">新增排班</el-button>
        <el-button @click="openTaskDialog">新增任务</el-button>
      </template>
    </PageHeader>

    <section class="ai-assist-panel">
      <div class="ai-assist-panel__main">
        <div class="ai-assist-panel__heading">
          <p class="eyebrow">AI Assistant Demo</p>
          <h2>AI 排班与任务助手</h2>
          <span>{{ aiSuggestions.summary || '基于当前老人状态、护工排班、活动安排生成 demo 建议。' }}</span>
        </div>
        <div v-if="aiSuggestions.basis?.length" class="ai-basis-list">
          <el-tag v-for="item in aiSuggestions.basis" :key="item" effect="plain">{{ item }}</el-tag>
        </div>
      </div>
      <el-button :icon="Refresh" :loading="aiSuggestionLoading" type="primary" @click="loadAiSuggestions">
        刷新建议
      </el-button>
      <div class="ai-suggestion-grid">
        <article v-for="group in aiSuggestionGroups" :key="group.key" class="ai-suggestion-group">
          <h3>{{ group.title }}</h3>
          <div v-for="item in group.items" :key="`${group.key}-${item.title}`" class="ai-suggestion-item">
            <div class="ai-suggestion-item__top">
              <strong>{{ item.title }}</strong>
              <el-tag :type="aiSuggestionBadgeType(item.priority)" size="small">{{ item.priorityLabel }}</el-tag>
            </div>
            <p>{{ item.reason }}</p>
            <span>{{ item.action }}</span>
          </div>
        </article>
      </div>
    </section>

    <section class="admin-panel">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="排班日历" name="schedule">
          <div class="admin-toolbar">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              value-format="YYYY-MM-DD"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              @change="loadSchedules"
            />
            <el-button plain @click="loadSchedules">刷新排班</el-button>
          </div>

          <div v-loading="scheduleLoading" class="schedule-calendar">
            <article v-for="item in scheduleCards" :key="item.id" class="schedule-card">
              <div class="schedule-card__top">
                <div>
                  <strong>{{ item.workDate }}</strong>
                  <span>{{ item.caregiverName }}</span>
                </div>
                <el-tag :type="item.shiftType === 'night' ? 'warning' : 'success'">{{ item.shiftText }}</el-tag>
              </div>
              <div class="schedule-card__body">
                <span>状态：<StatusTag :status="item.status" /></span>
                <span>签到：{{ formatTime(item.signInTime) }}</span>
                <span>签退：{{ formatTime(item.signOutTime) }}</span>
              </div>
              <div class="schedule-card__actions">
                <el-button link type="danger" @click="removeSchedule(item)">删除排班</el-button>
              </div>
            </article>
          </div>

          <el-empty v-if="!scheduleLoading && scheduleCards.length === 0" description="当前日期范围暂无排班" />
        </el-tab-pane>

        <el-tab-pane label="护理 / 活动任务" name="tasks">
          <div class="admin-toolbar">
            <span class="toolbar-hint">活动组织任务会出现在对应护工端的任务管理中。</span>
            <el-button plain @click="loadTasks">刷新任务</el-button>
          </div>

          <el-table v-loading="taskLoading" :data="tasks" empty-text="暂无护理任务">
            <el-table-column prop="title" label="任务" min-width="180">
              <template #default="{ row }">
                <strong class="task-title">{{ row.title }}</strong>
                <p class="task-desc">{{ row.description || '暂无说明' }}</p>
              </template>
            </el-table-column>
            <el-table-column prop="caregiverName" label="护理人员" width="130" />
            <el-table-column label="对象 / 地点" min-width="180">
              <template #default="{ row }">
                <span>{{ taskTargetLabel(row) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="类型" width="120">
              <template #default="{ row }">{{ taskTypeText(row.taskType) }}</template>
            </el-table-column>
            <el-table-column label="计划时间" min-width="170">
              <template #default="{ row }">{{ taskTimeText(row) }}</template>
            </el-table-column>
            <el-table-column label="状态" width="120">
              <template #default="{ row }">
                <StatusTag :status="row.status" />
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </section>

    <el-dialog v-model="scheduleVisible" title="新增排班" width="480px">
      <el-form :model="scheduleForm" label-width="90px">
        <el-form-item label="护理人员">
          <el-select v-model="scheduleForm.caregiverId" style="width: 100%">
            <el-option v-for="item in staff" :key="item.id" :label="item.realName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排班日期">
          <el-date-picker v-model="scheduleForm.workDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="班次">
          <el-select v-model="scheduleForm.shiftType" style="width: 100%">
            <el-option label="白班 09:00-18:00" value="day" />
            <el-option label="晚班 14:00-22:00" value="evening" />
            <el-option label="夜班 22:00-次日08:00" value="night" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scheduleVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingSchedule" @click="saveSchedule">保存排班</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="taskVisible" title="新增护理 / 活动任务" width="620px">
      <el-form :model="taskForm" label-width="92px">
        <el-form-item label="任务类型">
          <el-select v-model="taskForm.taskType" style="width: 100%" @change="handleTaskTypeChange">
            <el-option v-for="item in taskTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="任务标题">
          <el-input v-model="taskForm.title" placeholder="例如：午后太极活动组织" />
        </el-form-item>
        <el-form-item label="护理人员">
          <el-select v-model="taskForm.caregiverId" style="width: 100%">
            <el-option v-for="item in staff" :key="item.id" :label="item.realName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="taskTarget === 'elderly'" label="老人">
          <el-select v-model="taskForm.elderlyId" style="width: 100%">
            <el-option
              v-for="item in residents"
              :key="item.id"
              :label="`${item.name} · ${item.roomNumber || '未分房'}`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-else label="活动">
          <el-select v-model="taskForm.activityId" style="width: 100%" @change="handleActivityChange">
            <el-option
              v-for="item in activities"
              :key="item.id"
              :label="`${item.title} · ${item.location || '未填写地点'}`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="计划时间">
          <el-date-picker
            v-model="taskForm.scheduledTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="任务说明">
          <el-input v-model="taskForm.description" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="taskVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingTask" @click="saveTask">保存任务</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import PageHeader from '@/components/admin/PageHeader.vue'
import StatusTag from '@/components/admin/StatusTag.vue'
import { getActivityList } from '@/api/activity'
import {
  createManagementTask,
  createSchedule,
  deleteSchedule,
  getManagementAiSuggestions,
  getManagementTasks,
  getResidentList,
  getSchedules,
  getStaffList,
} from '@/api/management'
import {
  aiSuggestionBadgeType,
  buildAiSuggestionGroups,
  buildScheduleCards,
  isActivityTaskType,
  requiredTaskTarget,
  taskTargetLabel,
} from './managementScheduleViewModel'

const activeTab = ref('schedule')
const scheduleLoading = ref(false)
const taskLoading = ref(false)
const aiSuggestionLoading = ref(false)
const savingSchedule = ref(false)
const savingTask = ref(false)
const schedules = ref([])
const tasks = ref([])
const aiSuggestions = ref({})
const staff = ref([])
const residents = ref([])
const activities = ref([])
const dateRange = ref(defaultDateRange())
const scheduleVisible = ref(false)
const taskVisible = ref(false)

const scheduleForm = reactive({ caregiverId: null, workDate: '', shiftType: 'day' })
const taskForm = reactive({
  caregiverId: null,
  elderlyId: null,
  activityId: null,
  taskType: 'health_check',
  title: '',
  description: '',
  scheduledTime: '',
})

const taskTypeOptions = [
  { label: '健康检查', value: 'health_check' },
  { label: '用药提醒', value: 'medication' },
  { label: '餐食照护', value: 'meal_assist' },
  { label: '活动协助', value: 'activity_assist' },
  { label: '活动组织', value: 'activity_host' },
]

const scheduleCards = computed(() => buildScheduleCards(schedules.value, staff.value))
const aiSuggestionGroups = computed(() => buildAiSuggestionGroups(aiSuggestions.value))
const taskTarget = computed(() => requiredTaskTarget(taskForm.taskType))

async function loadAiSuggestions() {
  aiSuggestionLoading.value = true
  try {
    const res = await getManagementAiSuggestions()
    aiSuggestions.value = res.data || {}
  } catch (error) {
    ElMessage.error(error.message || 'AI 建议加载失败')
  } finally {
    aiSuggestionLoading.value = false
  }
}

async function loadSchedules() {
  scheduleLoading.value = true
  try {
    const params = dateRange.value?.length
      ? { startDate: dateRange.value[0], endDate: dateRange.value[1] }
      : {}
    const res = await getSchedules(params)
    schedules.value = res.data || []
  } catch (error) {
    ElMessage.error(error.message || '排班加载失败')
  } finally {
    scheduleLoading.value = false
  }
}

async function loadTasks() {
  taskLoading.value = true
  try {
    const res = await getManagementTasks({ current: 1, size: 100 })
    tasks.value = res.data?.records || []
  } catch (error) {
    ElMessage.error(error.message || '任务加载失败')
  } finally {
    taskLoading.value = false
  }
}

async function loadOptions() {
  const [staffRes, residentRes, activityRes] = await Promise.all([
    getStaffList({ current: 1, size: 100, status: 1 }),
    getResidentList({ current: 1, size: 100, status: 1 }),
    getActivityList({ current: 1, size: 100 }),
  ])
  staff.value = staffRes.data?.records || []
  residents.value = residentRes.data?.records || []
  activities.value = activityRes.data?.records || []
}

function openScheduleDialog() {
  Object.assign(scheduleForm, { caregiverId: null, workDate: todayString(), shiftType: 'day' })
  scheduleVisible.value = true
}

function openTaskDialog() {
  Object.assign(taskForm, {
    caregiverId: null,
    elderlyId: null,
    activityId: null,
    taskType: 'health_check',
    title: '',
    description: '',
    scheduledTime: '',
  })
  taskVisible.value = true
}

async function saveSchedule() {
  if (!scheduleForm.caregiverId || !scheduleForm.workDate || !scheduleForm.shiftType) {
    ElMessage.warning('请选择护理人员、日期和班次')
    return
  }
  savingSchedule.value = true
  try {
    await createSchedule({ ...scheduleForm })
    ElMessage.success('排班已创建')
    scheduleVisible.value = false
    await loadSchedules()
  } catch (error) {
    ElMessage.error(error.message || '排班创建失败')
  } finally {
    savingSchedule.value = false
  }
}

async function removeSchedule(row) {
  try {
    await ElMessageBox.confirm('确认删除该排班吗？', '删除排班', { type: 'warning' })
    await deleteSchedule(row.id)
    ElMessage.success('排班已删除')
    await loadSchedules()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除排班失败')
    }
  }
}

async function saveTask() {
  const activityTask = isActivityTaskType(taskForm.taskType)
  if (!taskForm.caregiverId || !taskForm.title || !taskForm.taskType || !taskForm.scheduledTime) {
    ElMessage.warning('请完整填写任务基础信息')
    return
  }
  if (activityTask && !taskForm.activityId) {
    ElMessage.warning('请选择活动')
    return
  }
  if (!activityTask && !taskForm.elderlyId) {
    ElMessage.warning('请选择老人')
    return
  }

  savingTask.value = true
  try {
    await createManagementTask({
      ...taskForm,
      elderlyId: activityTask ? null : taskForm.elderlyId,
      activityId: activityTask ? taskForm.activityId : null,
    })
    ElMessage.success('任务已创建')
    taskVisible.value = false
    await loadTasks()
  } catch (error) {
    ElMessage.error(error.message || '任务创建失败')
  } finally {
    savingTask.value = false
  }
}

function handleTaskTypeChange() {
  if (isActivityTaskType(taskForm.taskType)) {
    taskForm.elderlyId = null
  } else {
    taskForm.activityId = null
  }
}

function handleActivityChange(activityId) {
  const activity = activities.value.find(item => item.id === activityId)
  if (!activity) return
  if (!taskForm.title) {
    taskForm.title = `${activity.title}组织安排`
  }
  if (!taskForm.scheduledTime && activity.startTime) {
    taskForm.scheduledTime = String(activity.startTime).replace(' ', 'T')
  }
  if (!taskForm.description) {
    taskForm.description = `请按时到${activity.location || '活动地点'}组织活动，协助老人安全参与。`
  }
}

function taskTypeText(taskType) {
  return taskTypeOptions.find(item => item.value === taskType)?.label || taskType || '--'
}

function taskTimeText(row) {
  if (row.activityStartTime) {
    const start = formatTime(row.activityStartTime)
    const end = formatClock(row.activityEndTime)
    return end ? `${start}-${end}` : start
  }
  return formatTime(row.scheduledTime)
}

function formatTime(value) {
  if (!value) return '--'
  return new Date(value).toLocaleString('zh-CN', { hour12: false })
}

function formatClock(value) {
  if (!value) return ''
  return new Date(value).toLocaleTimeString('zh-CN', { hour12: false, hour: '2-digit', minute: '2-digit' })
}

function todayString() {
  return toDateString(new Date())
}

function defaultDateRange() {
  const start = new Date()
  const end = new Date()
  end.setDate(start.getDate() + 7)
  return [toDateString(start), toDateString(end)]
}

function toDateString(date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

onMounted(async () => {
  await loadOptions()
  await Promise.all([loadAiSuggestions(), loadSchedules(), loadTasks()])
})
</script>

<style scoped>
.schedules-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.ai-assist-panel {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 24px;
  padding: 24px;
  border: 1px solid rgba(83, 130, 108, .2);
  border-radius: 24px;
  background: linear-gradient(135deg, #f8fcf9, #eef7f1);
}

.ai-assist-panel__main {
  display: grid;
  flex: 1;
  gap: 14px;
  min-width: 260px;
}

.ai-assist-panel__heading {
  max-width: 760px;
}

.ai-assist-panel h2 {
  margin: 4px 0 8px;
  color: #172622;
  font-size: 22px;
}

.ai-assist-panel span,
.toolbar-hint,
.task-desc {
  color: #697b73;
  line-height: 1.7;
}

.ai-basis-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.ai-suggestion-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  width: 100%;
}

.ai-suggestion-group {
  display: grid;
  gap: 12px;
  padding: 16px;
  border: 1px solid #dfece6;
  border-radius: 16px;
  background: rgba(255, 255, 255, .78);
}

.ai-suggestion-group h3 {
  margin: 0;
  color: #172622;
  font-size: 16px;
}

.ai-suggestion-item {
  display: grid;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid #e5eee9;
}

.ai-suggestion-item__top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.ai-suggestion-item strong {
  color: #172622;
}

.ai-suggestion-item p {
  margin: 0;
  color: #52645d;
  line-height: 1.7;
}

.eyebrow {
  margin: 0;
  color: #7a8b85;
  font-size: 12px;
  letter-spacing: .14em;
  text-transform: uppercase;
}

.admin-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 18px;
}

.schedule-calendar {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 14px;
  min-height: 160px;
}

.schedule-card {
  padding: 18px;
  border: 1px solid #e0ebe5;
  border-radius: 20px;
  background: #fff;
  box-shadow: 0 12px 30px rgba(28, 59, 48, .04);
}

.schedule-card__top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.schedule-card__top strong {
  display: block;
  color: #172622;
  font-size: 20px;
}

.schedule-card__top span {
  display: block;
  margin-top: 6px;
  color: #687b73;
}

.schedule-card__body {
  display: grid;
  gap: 8px;
  margin: 18px 0 12px;
  color: #52645d;
  font-size: 13px;
}

.schedule-card__body span:first-child {
  display: flex;
  align-items: center;
  gap: 8px;
}

.schedule-card__actions {
  display: flex;
  justify-content: flex-end;
}

.task-title {
  color: #172622;
}

.task-desc {
  margin: 6px 0 0;
  font-size: 13px;
}

@media (max-width: 760px) {
  .ai-assist-panel,
  .admin-toolbar {
    align-items: flex-start;
    flex-direction: column;
  }

  .schedule-calendar {
    grid-template-columns: 1fr;
  }

  .ai-suggestion-grid {
    grid-template-columns: 1fr;
  }
}
</style>
