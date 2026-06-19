import {
  messageReadStatus as resolveMessageReadStatus,
  messageReadStatusText as resolveMessageReadStatusText,
  messageReplyStatus,
  messageReplyStatusText,
} from '../shared/familyMessageViewModel.js'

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

export function buildFamilyMessageConversations(messages = []) {
  const grouped = new Map()

  for (const message of [...messages].sort((a, b) => timeValue(a.createTime) - timeValue(b.createTime))) {
    const targetType = baseTargetType(message.targetType)
    if (!targetType) {
      continue
    }
    const conversationKey = resolveConversationKey(message, targetType, grouped)
    if (!grouped.has(conversationKey)) {
      grouped.set(conversationKey, {
        conversationKey,
        targetType,
        targetName: messageTargetName(targetType),
        counterpartName: '',
        messages: [],
      })
    }

    const conversation = grouped.get(conversationKey)
    if (!conversation.counterpartName && !message.targetType?.endsWith('_reply')) {
      conversation.counterpartName = message.receiverName || messageTargetName(targetType)
    }
    conversation.messages.push({
      ...message,
      timeText: messageTimeText(message.createTime),
      directionText: messageDirectionText(message),
      readStatus: message.readStatus || resolveMessageReadStatus(message.status),
      readStatusText: message.readStatusName || resolveMessageReadStatusText(message.status),
      replyStatus: message.replyStatus || messageReplyStatus(message),
      replyStatusText: message.replyStatusName || messageReplyStatusText(message.replyStatus || messageReplyStatus(message)),
    })
  }

  return [...grouped.values()]
    .map(conversation => {
      const sortedMessages = [...conversation.messages].sort((a, b) => timeValue(a.createTime) - timeValue(b.createTime))
      const latest = sortedMessages[sortedMessages.length - 1] || {}
      const unreadCount = sortedMessages.filter(message =>
        message.targetType?.endsWith('_reply') && message.readStatus === 'unread',
      ).length
      const hasReply = sortedMessages.some(message =>
        message.targetType?.endsWith('_reply') || message.status === 'replied',
      )
      return {
        ...conversation,
        counterpartName: conversation.counterpartName || messageTargetName(conversation.targetType),
        messages: sortedMessages,
        latestTimeText: messageTimeText(latest.createTime),
        unreadCount,
        readStatus: unreadCount > 0 ? 'unread' : 'read',
        replyStatus: hasReply ? 'replied' : 'pending',
        replyStatusText: hasReply ? '已回复' : '待回复',
      }
    })
    .sort((a, b) => timeValue(b.messages.at(-1)?.createTime) - timeValue(a.messages.at(-1)?.createTime))
}

export function filterFamilyConversations(conversations = [], filters = {}) {
  return conversations.filter(conversation => {
    if (filters.readStatus && conversation.readStatus !== filters.readStatus) {
      return false
    }
    if (filters.replyStatus && conversation.replyStatus !== filters.replyStatus) {
      return false
    }
    return true
  })
}

export function messageReadStatusText(status) {
  return resolveMessageReadStatusText(status)
}

function baseTargetType(targetType) {
  if (targetType === 'caregiver' || targetType === 'caregiver_reply') {
    return 'caregiver'
  }
  if (targetType === 'manager' || targetType === 'manager_reply') {
    return 'manager'
  }
  return ''
}

function resolveConversationKey(message, targetType, grouped) {
  if (message.targetType?.endsWith('_reply')) {
    const existingKeys = [...grouped.entries()]
      .filter(([, conversation]) => conversation.targetType === targetType)
      .map(([key]) => key)
    return existingKeys.length === 1 ? existingKeys[0] : `${targetType}:reply`
  }

  return `${targetType}:${message.receiverUserId || message.receiverName || 'default'}`
}

function timeValue(createTime) {
  if (!createTime) {
    return 0
  }
  const timestamp = new Date(createTime).getTime()
  return Number.isNaN(timestamp) ? 0 : timestamp
}
