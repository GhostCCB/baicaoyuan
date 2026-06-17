export function familyMessageSubtitle(message = {}) {
  const familyName = message.familyName || '家属'
  const elderlyName = message.elderlyName || '老人'
  return `${familyName} 关于 ${elderlyName}`
}

export function familyMessageTimeText(createTime) {
  if (!createTime) {
    return '刚刚'
  }
  return String(createTime).replace('T', ' ').slice(0, 16)
}

export function buildFamilyMessagePreview(messages = [], limit = 5) {
  return messages.slice(0, limit).map(message => ({
    ...message,
    subtitle: familyMessageSubtitle(message),
    timeText: familyMessageTimeText(message.createTime),
    readStatus: message.readStatus || messageReadStatus(message.status),
    readStatusText: message.readStatusName || messageReadStatusText(message.status),
    replyStatus: message.replyStatus || messageReplyStatus(message),
    replyStatusText: message.replyStatusName || messageReplyStatusText(message.replyStatus || messageReplyStatus(message)),
    requiresReply: message.requiresReply ?? messageRequiresReply(message),
    category: message.category || messageCategory(message.content),
    categoryName: message.categoryName || messageCategoryName(message.category || messageCategory(message.content)),
    aiReplyDraft: message.aiReplyDraft || messageAiDraftText(message),
  }))
}

export function filterFamilyMessageInbox(messages = [], filters = {}) {
  return messages.filter(message => {
    if (filters.replyStatus && message.replyStatus !== filters.replyStatus) {
      return false
    }
    if (filters.readStatus && message.readStatus !== filters.readStatus) {
      return false
    }
    if (filters.category && message.category !== filters.category) {
      return false
    }
    return true
  })
}

export function messageReadStatus(status) {
  return status === 'sent' ? 'unread' : 'read'
}

export function messageReadStatusText(status) {
  return messageReadStatus(status) === 'unread' ? '未读' : '已读'
}

export function messageReplyStatus(message = {}) {
  if (message.targetType?.endsWith('_reply') || message.status === 'replied') {
    return 'replied'
  }
  return 'pending'
}

export function messageReplyStatusText(status) {
  return status === 'replied' ? '已回复' : '待回复'
}

export function messageRequiresReply(message = {}) {
  return ['caregiver', 'manager'].includes(message.targetType) && message.status !== 'replied'
}

export function messageCategory(content = '') {
  const text = String(content || '')
  if (['投诉', '不满', '不满意', '差评'].some(keyword => text.includes(keyword))) {
    return 'complaint'
  }
  if (['建议', '优化', '增加', '改进'].some(keyword => text.includes(keyword))) {
    return 'suggestion'
  }
  if (['特殊', '需求', '需要', '希望', '协助', '帮忙'].some(keyword => text.includes(keyword))) {
    return 'special_request'
  }
  return 'consultation'
}

export function messageCategoryName(category) {
  const mapping = {
    complaint: '投诉',
    suggestion: '建议',
    special_request: '特殊需求',
    consultation: '咨询',
  }
  return mapping[category] || '咨询'
}

export function messageAiDraftText(message = {}) {
  const familyName = message.familyName || '家属'
  const elderlyName = message.elderlyName || '老人'
  const categoryName = messageCategoryName(message.category || messageCategory(message.content))
  return `AI回复草稿预留：已收到${familyName}关于${elderlyName}的${categoryName}，建议先确认事实并给出下一步处理时间。`
}
