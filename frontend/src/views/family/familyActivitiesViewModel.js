export function formatActivityTime(startTime) {
  if (!startTime) {
    return '时间待定'
  }
  return String(startTime).replace('T', ' ').slice(0, 16)
}

export function activityParticipationType(status) {
  const mapping = {
    registered: 'success',
    signed: 'primary',
    not_registered: 'info',
    cancelled: 'info',
  }
  return mapping[status] || 'info'
}

export function isActivityRegistered(activity) {
  return ['registered', 'signed'].includes(activity?.participationStatus)
}

export function canCancelActivity(activity) {
  return activity?.participationStatus === 'registered'
}

export function activityActionLabel(activity) {
  const status = activity?.participationStatus
  if (status === 'registered') {
    return '取消报名'
  }
  if (status === 'signed') {
    return '已签到'
  }
  if (status === 'cancelled') {
    return '重新报名'
  }
  return '为父母报名'
}

export function activityActionType(activity) {
  if (isClosedActivity(activity)) {
    return 'info'
  }
  if (canCancelActivity(activity)) {
    return 'danger'
  }
  if (activity?.participationStatus === 'signed') {
    return 'info'
  }
  return 'primary'
}

export function isActivityActionDisabled(activity) {
  return activity?.participationStatus === 'signed' || isClosedActivity(activity)
}

export function shouldShowActivityFeedback(activity) {
  return activity?.status === 'finished' && activity?.participationStatus === 'signed'
}

export function activityFeedbackText(activity) {
  return activity?.summary || '活动回顾待补充'
}

function isClosedActivity(activity = {}) {
  return ['finished', 'cancelled'].includes(activity.status)
}
