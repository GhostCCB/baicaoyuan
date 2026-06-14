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
  }
  return mapping[shiftType] || '常规班'
}

export function formatSchedulePeriod(schedule = {}) {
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
  }
  return mapping[status] || '待确认'
}

export function scheduleStatusType(status) {
  const mapping = {
    scheduled: 'warning',
    working: 'success',
    off: 'info',
    leave: 'danger',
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
