export function countUnreadNotifications(notifications = []) {
  return notifications.filter(item => !item.read).length
}

export function notificationLevelType(level) {
  const mapping = {
    danger: 'danger',
    warning: 'warning',
    info: 'info',
  }
  return mapping[level] || 'info'
}

export function notificationTimeText(createTime) {
  if (!createTime) {
    return '时间未知'
  }
  return String(createTime).replace('T', ' ').slice(0, 16)
}

export function buildNotificationPreview(notifications = [], limit = 4) {
  return notifications.slice(0, limit).map(item => ({
    ...item,
    timeText: notificationTimeText(item.createTime),
  }))
}
