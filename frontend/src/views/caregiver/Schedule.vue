<template>
  <div class="caregiver-page" v-loading="loading">
    <div class="page-heading">
      <div>
        <p class="eyebrow">Shift & Attendance</p>
        <h1>排班打卡</h1>
      </div>
      <div class="toolbar">
        <el-button type="success" @click="handleSignIn">签到</el-button>
        <el-button type="info" plain @click="handleSignOut">签退</el-button>
        <el-button type="primary" plain @click="loadSchedule">刷新</el-button>
      </div>
    </div>

    <section class="attendance-hero">
      <div>
        <p>本周排班</p>
        <strong>{{ weekRangeLabel }}</strong>
        <span>打卡会记录当前位置；无法读取定位时仍可完成测试打卡。</span>
      </div>
      <div class="attendance-actions">
        <el-tag type="success" round>照护执行</el-tag>
        <el-tag type="warning" round>交班可追溯</el-tag>
      </div>
    </section>

    <el-card class="schedule-card" shadow="never">
      <div v-if="calendarItems.length" class="schedule-calendar">
        <article v-for="item in calendarItems" :key="item.id || `${item.workDate}-${item.shiftType}`" class="shift-card">
          <div class="shift-card__top">
            <div>
              <strong>{{ item.dateLabel }}</strong>
              <span>{{ item.weekdayLabel }}</span>
            </div>
            <el-tag :type="scheduleStatusType(item.status)">
              {{ item.statusName || scheduleStatusText(item.status) }}
            </el-tag>
          </div>

          <div class="shift-main">
            <p>{{ item.shiftTypeName || shiftTypeText(item.shiftType) }}</p>
            <h2>{{ item.period }}</h2>
          </div>

          <div class="attendance-grid">
            <div>
              <span>签到</span>
              <strong>{{ formatDateTime(item.signInTime, 'HH:mm') || '--' }}</strong>
              <small :class="{ warning: item.signInStatus === 'late' }">
                {{ item.signInStatus === 'late' ? `迟到 ${item.lateMinutes || 0} 分钟` : '按时/待签到' }}
              </small>
            </div>
            <div>
              <span>签退</span>
              <strong>{{ formatDateTime(item.signOutTime, 'HH:mm') || '--' }}</strong>
              <small :class="{ warning: item.signOutStatus === 'early' }">
                {{ item.signOutStatus === 'early' ? `早退 ${item.earlyLeaveMinutes || 0} 分钟` : '正常/待签退' }}
              </small>
            </div>
          </div>
        </article>
      </div>
      <el-empty v-else description="本周暂无排班" />
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSchedule, previewSignOut, signIn, signOut } from '@/api/caregiver'
import { formatDate, formatDateTime } from '@/utils/format'
import {
  formatSchedulePeriod,
  scheduleStatusText,
  scheduleStatusType,
  shiftTypeText,
} from './caregiverViewModel'

const loading = ref(false)
const schedules = ref([])
const weekRange = getWeekRange()

const weekRangeLabel = computed(() => `${weekRange.startDate} 至 ${weekRange.endDate}`)
const calendarItems = computed(() => schedules.value.map(schedule => ({
  ...schedule,
  dateLabel: String(schedule.workDate || '').slice(5) || '--',
  weekdayLabel: weekdayText(schedule.workDate),
  period: formatSchedulePeriod(schedule),
})))

function getWeekRange(date = new Date()) {
  const start = new Date(date)
  const weekday = start.getDay() || 7
  start.setDate(start.getDate() - weekday + 1)
  start.setHours(0, 0, 0, 0)

  const end = new Date(start)
  end.setDate(start.getDate() + 6)
  return {
    startDate: formatDate(start),
    endDate: formatDate(end),
  }
}

function readLocation() {
  return new Promise(resolve => {
    if (!navigator.geolocation) {
      resolve({ latitude: 0, longitude: 0 })
      return
    }

    navigator.geolocation.getCurrentPosition(
      position => {
        resolve({
          latitude: position.coords.latitude,
          longitude: position.coords.longitude,
        })
      },
      () => resolve({ latitude: 0, longitude: 0 }),
      { enableHighAccuracy: true, timeout: 3000 },
    )
  })
}

async function loadSchedule() {
  loading.value = true
  try {
    const res = await getSchedule(weekRange.startDate, weekRange.endDate)
    schedules.value = Array.isArray(res.data) ? res.data : []
  } catch (error) {
    ElMessage.error(error.message || '排班数据加载失败')
  } finally {
    loading.value = false
  }
}

async function handleSignIn() {
  try {
    const location = await readLocation()
    const res = await signIn(location)
    const message = res.data?.message || '签到成功'
    if (res.data?.signInStatus === 'late') {
      ElMessage.warning(message)
    } else {
      ElMessage.success(message)
    }
    loadSchedule()
  } catch (error) {
    ElMessage.error(error.message || '签到失败')
  }
}

async function handleSignOut() {
  try {
    const preview = await previewSignOut()
    const shouldForce = Boolean(preview.data?.early)
    if (shouldForce) {
      await ElMessageBox.confirm(
        `您确定要签退吗？距离正常下班还有 ${preview.data.minutesUntilShiftEnd} 分钟，确认后系统会记录为提前签退。`,
        '提前签退提醒',
        {
          type: 'warning',
          confirmButtonText: '确认签退',
          cancelButtonText: '取消',
        },
      )
    }
    const res = await signOut({ forceEarly: shouldForce })
    if (res.data?.signOutStatus === 'early') {
      ElMessage.warning(res.data.message || '已提前签退')
    } else {
      ElMessage.success(res.data?.message || '签退成功')
    }
    loadSchedule()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '签退失败')
    }
  }
}

function weekdayText(dateText) {
  if (!dateText) return ''
  const day = new Date(`${dateText}T00:00:00`).getDay()
  return ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][day]
}

onMounted(loadSchedule)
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

.toolbar,
.attendance-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.attendance-hero {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  padding: 26px;
  border-radius: 24px;
  color: #f8fffb;
  background:
    radial-gradient(circle at right top, rgba(149, 225, 190, .36), transparent 32%),
    linear-gradient(135deg, #1b3e35 0%, #102820 100%);
  box-shadow: 0 18px 40px rgba(18, 48, 39, .16);
}

.attendance-hero p,
.attendance-hero span {
  margin: 0;
}

.attendance-hero p {
  color: #9fc8b6;
  font-size: 13px;
}

.attendance-hero strong {
  display: block;
  margin: 10px 0;
  font-size: 30px;
  letter-spacing: .02em;
}

.attendance-hero span {
  color: #c9ded4;
  font-size: 13px;
}

.schedule-card {
  border: 0;
  border-radius: 18px;
}

.schedule-calendar {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 16px;
}

.shift-card {
  padding: 20px;
  border: 1px solid #dbe8e1;
  border-radius: 20px;
  background:
    radial-gradient(circle at top right, rgba(83, 165, 126, .14), transparent 40%),
    #fff;
}

.shift-card__top,
.attendance-grid {
  display: flex;
  justify-content: space-between;
  gap: 14px;
}

.shift-card__top strong {
  display: block;
  color: #183a32;
  font-size: 22px;
}

.shift-card__top span,
.attendance-grid span,
.attendance-grid small {
  color: #768981;
  font-size: 12px;
}

.shift-main {
  margin: 20px 0;
}

.shift-main p {
  margin: 0;
  color: #5ca47a;
  font-size: 13px;
  font-weight: 700;
}

.shift-main h2 {
  margin: 8px 0 0;
  color: #172622;
  font-size: 26px;
}

.attendance-grid > div {
  flex: 1;
  padding: 12px;
  border-radius: 14px;
  background: #f5f8f6;
}

.attendance-grid strong {
  display: block;
  margin: 7px 0 4px;
  color: #183a32;
  font-size: 20px;
}

.attendance-grid .warning {
  color: #b7791f;
}

@media (max-width: 760px) {
  .page-heading,
  .attendance-hero {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
