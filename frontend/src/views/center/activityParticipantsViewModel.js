export function participantRoomBedText(participant) {
  const parts = [participant?.roomNumber, participant?.bedNumber].filter(Boolean)
  return parts.length ? parts.join(' / ') : '--'
}

export function participantHealthText(participant) {
  const status = participant?.healthStatus
  if (!status) {
    return '--'
  }
  const mapping = {
    normal: '正常',
    warning: '需关注',
    danger: '高风险',
  }
  return mapping[status] || status
}
