export function healthStatusText(status) {
  const mapping = {
    normal: '状态平稳',
    attention: '需要关注',
    warning: '重点关注',
  }
  return mapping[status] || '待评估'
}

export function bloodPressureText(status = {}) {
  if (status.bloodPressureHigh === null || status.bloodPressureHigh === undefined) {
    return '--/--'
  }
  if (status.bloodPressureLow === null || status.bloodPressureLow === undefined) {
    return '--/--'
  }
  return `${status.bloodPressureHigh}/${status.bloodPressureLow}`
}

export function latestRecordSummary(recordTime) {
  if (!recordTime) {
    return '暂无设备同步记录'
  }
  return `最近同步：${String(recordTime).replace('T', ' ').slice(0, 16)}`
}

export function filterNotificationsByElderly(notifications = [], elderlyId) {
  if (!elderlyId) {
    return []
  }
  return notifications.filter(item => item.elderlyId === elderlyId)
}

export function resolveSelectedElderlyId(elderlyList = [], requestedId) {
  if (!elderlyList.length) {
    return null
  }
  const normalizedId = requestedId === null || requestedId === undefined || requestedId === ''
    ? null
    : Number(requestedId)
  if (Number.isFinite(normalizedId) && elderlyList.some(item => item.id === normalizedId)) {
    return normalizedId
  }
  return elderlyList[0]?.id ?? null
}

export function healthDetailRoute(detailPath, elderlyId) {
  return {
    path: detailPath,
    query: elderlyId ? { elderlyId } : {},
  }
}

export function buildHealthMetricCards(status = {}) {
  return [
    {
      id: 'heart-rate',
      label: '心率',
      value: status.heartRate ?? '--',
      unit: '次/分',
      status: numericWarning(status.heartRate, value => value < 60 || value > 100),
      statusText: statusText(numericWarning(status.heartRate, value => value < 60 || value > 100)),
      detailPath: '/family/health/heart',
    },
    {
      id: 'blood-pressure',
      label: '血压',
      value: bloodPressureText(status),
      unit: 'mmHg',
      status: pressureWarning(status),
      statusText: statusText(pressureWarning(status)),
      detailPath: '/family/health/history',
    },
    {
      id: 'temperature',
      label: '体温',
      value: status.temperature ?? '--',
      unit: '℃',
      status: numericWarning(status.temperature, value => value < 35.5 || value >= 37.3),
      statusText: statusText(numericWarning(status.temperature, value => value < 35.5 || value >= 37.3)),
      detailPath: '/family/health/temperature',
    },
    {
      id: 'blood-oxygen',
      label: '血氧',
      value: status.bloodOxygen ?? '--',
      unit: '%',
      status: numericWarning(status.bloodOxygen, value => value < 95),
      statusText: statusText(numericWarning(status.bloodOxygen, value => value < 95)),
      detailPath: '/family/health/history',
    },
  ]
}

function numericWarning(value, predicate) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) {
    return 'info'
  }
  return predicate(Number(value)) ? 'warning' : 'normal'
}

function pressureWarning(status = {}) {
  const high = Number(status.bloodPressureHigh)
  const low = Number(status.bloodPressureLow)
  if (!Number.isFinite(high) || !Number.isFinite(low)) {
    return 'info'
  }
  return high >= 140 || low >= 90 ? 'warning' : 'normal'
}

function statusText(status) {
  if (status === 'warning') {
    return '需关注'
  }
  if (status === 'normal') {
    return '正常'
  }
  return '待同步'
}
