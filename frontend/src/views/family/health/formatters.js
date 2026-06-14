export function formatRecordTime(recordTime) {
  if (!recordTime) {
    return '暂无记录'
  }
  return String(recordTime).replace('T', ' ').slice(0, 16)
}

export function formatValue(value, fallback = '暂无') {
  return value === null || value === undefined ? fallback : value
}

export function formatPercent(value, fallback = '--') {
  return value === null || value === undefined ? fallback : `${value}%`
}

export function formatHealthLabel(status) {
  const mapping = {
    normal: '状态平稳',
    attention: '需要关注',
    warning: '重点关注',
  }
  return mapping[status] || '待评估'
}
