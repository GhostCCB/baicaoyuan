export function buildCaregiverStats(elderlyList = [], tasks = []) {
  const pendingTasks = tasks.filter(task => task.status === 'pending').length
  const attentionElderly = elderlyList.filter(item =>
    ['attention', 'warning', 'danger'].includes(item.healthStatus),
  ).length

  return [
    { label: '负责老人', value: elderlyList.length },
    { label: '待处理任务', value: pendingTasks },
    { label: '需关注老人', value: attentionElderly },
  ]
}

export function taskStatusType(status) {
  const mapping = {
    pending: 'warning',
    completed: 'success',
    cancelled: 'info',
  }
  return mapping[status] || 'info'
}

export function healthStatusType(status) {
  const mapping = {
    normal: 'success',
    attention: 'warning',
    warning: 'danger',
    danger: 'danger',
  }
  return mapping[status] || 'info'
}

export function shiftTypeText(shiftType) {
  const mapping = {
    day: '白班',
    night: '夜班',
    morning: '早班',
    evening: '晚班',
    rest: '休息',
  }
  return mapping[shiftType] || '常规班'
}

export function formatSchedulePeriod(schedule = {}) {
  if (schedule.shiftType === 'rest' || schedule.status === 'rest') {
    return '无需打卡'
  }
  if (schedule.status === 'leave') {
    return '按请假记录'
  }
  if (schedule.shiftStartTime && schedule.shiftEndTime) {
    return `${timeText(schedule.shiftStartTime)}-${timeText(schedule.shiftEndTime)}`
  }
  const mapping = {
    day: '09:00-18:00',
    evening: '14:00-22:00',
    night: '22:00-次日08:00',
    morning: '07:00-15:00',
  }
  return mapping[schedule.shiftType] || '按机构安排'
}

export function scheduleStatusText(status) {
  const mapping = {
    scheduled: '待上班',
    working: '工作中',
    off: '已下班',
    leave: '请假',
    rest: '休息',
  }
  return mapping[status] || '待确认'
}

export function scheduleStatusType(status) {
  const mapping = {
    scheduled: 'warning',
    working: 'success',
    off: 'info',
    leave: 'danger',
    rest: 'info',
  }
  return mapping[status] || 'info'
}

export function serviceRelationText(relation) {
  const mapping = {
    primary: '主责护工',
    shift: '轮班服务',
    backup: '协助照护',
  }
  return mapping[relation] || '轮班服务'
}

export function serviceRelationType(relation) {
  const mapping = {
    primary: 'success',
    shift: 'warning',
    backup: 'info',
  }
  return mapping[relation] || 'info'
}

export function taskTargetType(task = {}) {
  return task.activityTitle || task.activityId ? 'activity' : 'resident'
}

export function taskTargetText(task = {}) {
  if (taskTargetType(task) === 'activity') {
    return [task.activityTitle || '活动任务', task.activityLocation].filter(Boolean).join(' · ')
  }
  return task.elderlyName || '未指定老人'
}

export function buildWeeklyScheduleCalendar(schedules = [], startDate) {
  const start = parseDate(startDate) || parseDate(schedules[0]?.workDate) || new Date()
  const byDate = new Map(schedules.map(schedule => [schedule.workDate, schedule]))

  return Array.from({ length: 7 }, (_, index) => {
    const date = addDays(start, index)
    const workDate = toDateKey(date)
    const schedule = byDate.get(workDate)
    const item = schedule || {
      id: `rest-${workDate}`,
      workDate,
      shiftType: 'rest',
      status: 'rest',
    }

    return {
      ...item,
      dateLabel: workDate.slice(5),
      weekdayLabel: weekdayText(date),
      shiftTypeName: item.shiftTypeName || shiftTypeText(item.shiftType),
      statusName: item.statusName || scheduleStatusText(item.status),
      period: formatSchedulePeriod(item),
      isRestDay: !schedule,
    }
  })
}

export function buildTodayScheduleSummary(schedules = [], today = new Date()) {
  const todayKey = typeof today === 'string' ? today : toDateKey(today)
  const schedule = schedules.find(item => item.workDate === todayKey)
  if (!schedule) {
    return {
      title: '今日休息',
      status: 'rest',
      statusText: '休息',
      statusType: 'info',
      period: '无需打卡',
      attendanceText: '无需签到签退',
      actionHint: '保持手机畅通，关注临时任务通知。',
    }
  }

  const noAttendanceRequired = schedule.status === 'leave' || schedule.status === 'rest' || schedule.shiftType === 'rest'
  const signIn = clockText(schedule.signInTime) || '待签到'
  const signOut = clockText(schedule.signOutTime) || '待签退'
  return {
    ...schedule,
    title: schedule.shiftTypeName || shiftTypeText(schedule.shiftType),
    statusText: schedule.statusName || scheduleStatusText(schedule.status),
    statusType: scheduleStatusType(schedule.status),
    period: formatSchedulePeriod(schedule),
    attendanceText: noAttendanceRequired ? '无需签到签退' : `签到 ${signIn} · 签退 ${signOut}`,
    actionHint: scheduleActionHint(schedule.status),
  }
}

export function buildActivityTaskHighlights(tasks = [], limit = 3) {
  return tasks
    .filter(task => task.status === 'pending' && taskTargetType(task) === 'activity')
    .slice(0, limit)
    .map(task => ({
      id: task.id,
      title: task.title || '活动任务',
      targetText: taskTargetText(task),
      roleText: activityTaskRoleText(task.taskType, task.taskTypeName),
      timeText: compactDateTimeText(task.activityStartTime || task.scheduledTime),
      actionHint: '提前确认场地、签到名单和老人安全状态。',
    }))
}

export function formatBloodOxygen(value) {
  return value === null || value === undefined ? '--' : `${value}%`
}

export function formatMetric(value, unit = '') {
  if (value === null || value === undefined || value === '') {
    return '--'
  }
  return `${value}${unit}`
}

function timeText(value) {
  if (!value) return '--:--'
  const text = String(value).replace('T', ' ')
  const match = text.match(/\s(\d{2}:\d{2})/)
  return match ? match[1] : text.slice(11, 16)
}

function clockText(value) {
  if (!value) return ''
  const text = String(value).replace('T', ' ')
  const match = text.match(/\s(\d{2}:\d{2})/)
  return match ? match[1] : text.slice(11, 16)
}

function compactDateTimeText(value) {
  if (!value) return '--'
  const text = String(value).replace('T', ' ')
  const match = text.match(/(\d{4})-(\d{2})-(\d{2})\s(\d{2}:\d{2})/)
  return match ? `${match[2]}-${match[3]} ${match[4]}` : text
}

function scheduleActionHint(status) {
  const mapping = {
    scheduled: '到岗后先签到，再查看今日任务。',
    working: '已签到，完成任务后记得签退。',
    off: '今日已签退，排班记录已闭环。',
    leave: '请假状态，无需打卡。',
    rest: '保持手机畅通，关注临时任务通知。',
  }
  return mapping[status] || '请关注机构排班变动。'
}

function activityTaskRoleText(taskType, taskTypeName) {
  if (taskTypeName) return taskTypeName
  const mapping = {
    activity_host: '组织职责',
    activity_assist: '协助职责',
  }
  return mapping[taskType] || '活动职责'
}

function parseDate(value) {
  if (!value) return null
  const date = value instanceof Date ? new Date(value) : new Date(`${String(value).slice(0, 10)}T00:00:00`)
  return Number.isNaN(date.getTime()) ? null : date
}

function addDays(date, days) {
  const result = new Date(date)
  result.setDate(result.getDate() + days)
  return result
}

function toDateKey(date) {
  const parsed = parseDate(date) || new Date()
  const year = parsed.getFullYear()
  const month = String(parsed.getMonth() + 1).padStart(2, '0')
  const day = String(parsed.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function weekdayText(date) {
  return ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][date.getDay()]
}
