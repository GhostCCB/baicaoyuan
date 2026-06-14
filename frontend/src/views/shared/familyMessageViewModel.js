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
  }))
}
