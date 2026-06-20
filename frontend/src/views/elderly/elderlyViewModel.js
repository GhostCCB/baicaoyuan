export function buildElderlyHomeStats(profile = {}, health = {}, activities = []) {
  return [
    {
      label: '居住房间',
      value: [profile.roomNumber, profile.bedNumber].filter(Boolean).join(' ') || '--',
    },
    {
      label: '当前心率',
      value: metricText(health.heartRate, '次/分'),
    },
    {
      label: '血压',
      value: formatBloodPressure(health),
    },
    {
      label: '可参加活动',
      value: activities.length,
    },
  ]
}

export function formatBloodPressure(status = {}) {
  const high = status.bloodPressureHigh
  const low = status.bloodPressureLow
  if (high === null || high === undefined || low === null || low === undefined) {
    return '--'
  }
  return `${high}/${low}mmHg`
}

export function formatBloodOxygen(value) {
  return value === null || value === undefined ? '--' : `${value}%`
}

export function metricText(value, unit = '') {
  if (value === null || value === undefined || value === '') {
    return '--'
  }
  return `${value}${unit}`
}

export function healthStatusText(status) {
  const mapping = {
    normal: '状态平稳',
    unknown: '待同步',
    warning: '需要护工关注',
    attention: '需要关注',
  }
  return mapping[status] || '待评估'
}

export function healthStatusType(status) {
  const mapping = {
    normal: 'success',
    unknown: 'info',
    warning: 'danger',
    attention: 'warning',
  }
  return mapping[status] || 'info'
}

export function activityAssistActionText(activity = {}) {
  if (activity.status === 'finished' || activity.status === 'cancelled') {
    return '活动已结束'
  }
  const status = activity.participationStatus
  if (status === 'registered') {
    return '已安排参加'
  }
  if (status === 'assist_requested') {
    return '已通知护工'
  }
  if (status === 'signed') {
    return '已参加'
  }
  return '请护工帮我参加'
}

export function activityAssistDisabled(activity = {}) {
  return ['registered', 'assist_requested', 'signed'].includes(activity.participationStatus)
    || ['finished', 'cancelled'].includes(activity.status)
}

export function caregiverAvailabilityText(caregiver = {}) {
  if (caregiver.shiftTypeName && caregiver.shiftPeriod) {
    return `${caregiver.shiftTypeName} ${caregiver.shiftPeriod}`
  }
  return '今日排班待确认'
}

export function compactDateTimeText(value) {
  if (!value) return '时间待定'
  const text = String(value).replace('T', ' ')
  const match = text.match(/(\d{4})-(\d{2})-(\d{2})\s(\d{2}:\d{2})/)
  return match ? `${match[2]}月${match[3]}日 ${match[4]}` : text
}

export function healthAdviceText(health = {}) {
  if (health.status === 'warning') {
    return '当前有指标需要关注，如有不适请立即联系护工。'
  }
  if (!health.recordTime) {
    return '暂未同步健康数据，护工会在日常巡查中协助记录。'
  }
  return '当前关键指标平稳，请保持规律作息和适度活动。'
}

export function messageStatusText(status) {
  const mapping = {
    sent: '已发送',
    replied: '已回复',
  }
  return mapping[status] || '已记录'
}

export function messageTimeText(value) {
  if (!value) return '时间待定'
  return String(value).replace('T', ' ').slice(0, 16)
}
