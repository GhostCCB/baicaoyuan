export function messageTargetName(targetType) {
  const mapping = {
    caregiver: '联系护工',
    manager: '给管理者留言',
    caregiver_reply: '护工回复',
    manager_reply: '管理者回复',
  }
  return mapping[targetType] || '留言'
}

export function messageTimeText(createTime) {
  if (!createTime) {
    return '刚刚'
  }
  return String(createTime).replace('T', ' ').slice(0, 16)
}

export function canSendMessage(elderlyId, targetType, content) {
  return Boolean(elderlyId && targetType && content && content.trim())
}

export function messageDirectionText(message = {}) {
  if (message.targetType === 'caregiver_reply') {
    return '收到护工回复'
  }
  if (message.targetType === 'manager_reply') {
    return '收到管理者回复'
  }
  return `发送给 ${message.receiverName || '待分配'}`
}
