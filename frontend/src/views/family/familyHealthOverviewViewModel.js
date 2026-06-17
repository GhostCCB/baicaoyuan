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

export function buildHealthConcernAdvice(status = {}) {
  const concerns = [
    heartRateAdvice(status.heartRate),
    pressureAdvice(status),
    temperatureAdvice(status.temperature),
    oxygenAdvice(status.bloodOxygen),
  ].filter(Boolean)

  if (!concerns.length) {
    return [{
      metric: '整体状态',
      title: '当前指标平稳',
      level: 'normal',
      action: '保持日常观察，若老人主诉不适或设备长时间未同步，可联系护工确认。',
    }]
  }
  return concerns
}

export function buildMetricDetailState(metric, status = {}) {
  const valueState = metricValueState(metric, status)
  if (!valueState.hasValue) {
    return {
      label: '待同步',
      level: 'info',
      sourceLabel: '暂无设备数据',
      sourceType: 'warning',
      note: '当前暂无设备同步记录，页面保留空状态，接入设备后会自动显示真实数据。',
    }
  }

  const source = metricSource(status)
  if (valueState.warning) {
    return {
      label: valueState.label,
      level: 'warning',
      sourceLabel: source.label,
      sourceType: source.type,
      note: '该指标高于建议范围，建议联系护工确认是否已复测。',
    }
  }

  return {
    label: '正常',
    level: 'normal',
    sourceLabel: source.label,
    sourceType: source.type,
    note: '当前指标处于建议范围内，继续保持日常观察。',
  }
}

export function buildStepDemoSummary(status = {}) {
  const steps = Number(status.steps)
  const hasDeviceData = Number.isFinite(steps) && steps >= 0
  const value = hasDeviceData ? steps : 4280
  const distance = value * 0.0007
  const calories = Math.round(value * 0.035)
  const minutes = Math.round(value / 100)

  return {
    value: value.toLocaleString('zh-CN'),
    sourceLabel: hasDeviceData ? '设备数据' : '演示数据',
    statusText: hasDeviceData ? '设备同步' : '演示数据 · 设备暂未接入',
    distanceText: `约 ${distance.toFixed(1)} 公里`,
    caloriesText: `约 ${calories} 千卡`,
    durationText: `约 ${minutes} 分钟`,
    note: hasDeviceData
      ? '数据来自步数设备同步。'
      : '用于演示页面状态，接入设备后会自动替换为真实步数。',
  }
}

export function reportGenerationMode(report = {}) {
  if (report.source === 'ai' || report.aiGenerated === true || report.aiGenerated === 'ai' || report.aiGenerated === 'true') {
    return {
      label: 'AI 生成',
      type: 'success',
      description: '该报告来自 AI 服务分析结果。',
    }
  }
  return {
    label: 'Demo 规则生成',
    type: 'info',
    description: '当前报告由本地演示规则生成，用于展示报告流程；后续可替换为真实 AI 分析。',
  }
}

function metricValueState(metric, status = {}) {
  if (metric === 'heartRate') {
    const value = Number(status.heartRate)
    if (!Number.isFinite(value)) {
      return { hasValue: false }
    }
    if (value > 100) {
      return { hasValue: true, warning: true, label: '心率偏高' }
    }
    if (value < 60) {
      return { hasValue: true, warning: true, label: '心率偏低' }
    }
    return { hasValue: true, warning: false }
  }

  if (metric === 'temperature') {
    const value = Number(status.temperature)
    if (!Number.isFinite(value)) {
      return { hasValue: false }
    }
    if (value > 37.2) {
      return { hasValue: true, warning: true, label: '体温偏高' }
    }
    if (value < 36.1) {
      return { hasValue: true, warning: true, label: '体温偏低' }
    }
    return { hasValue: true, warning: false }
  }

  if (metric === 'bloodPressure') {
    const high = Number(status.bloodPressureHigh)
    const low = Number(status.bloodPressureLow)
    if (!Number.isFinite(high) || !Number.isFinite(low)) {
      return { hasValue: false }
    }
    if (high >= 140 || low >= 90) {
      return { hasValue: true, warning: true, label: '血压偏高' }
    }
    return { hasValue: true, warning: false }
  }

  if (metric === 'bloodOxygen') {
    const value = Number(status.bloodOxygen)
    if (!Number.isFinite(value)) {
      return { hasValue: false }
    }
    if (value < 95) {
      return { hasValue: true, warning: true, label: '血氧偏低' }
    }
    return { hasValue: true, warning: false }
  }

  return { hasValue: false }
}

function metricSource(status = {}) {
  if (status.dataSource === 'demo') {
    return { label: '演示数据', type: 'info' }
  }
  return { label: '设备数据', type: 'success' }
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

function heartRateAdvice(value) {
  const number = Number(value)
  if (!Number.isFinite(number)) return null
  if (number > 100) {
    return {
      metric: '心率',
      title: '心率偏高',
      level: 'warning',
      action: '建议联系护工确认老人是否已复测，并关注是否伴随头晕、胸闷等不适。',
    }
  }
  if (number < 60) {
    return {
      metric: '心率',
      title: '心率偏低',
      level: 'warning',
      action: '建议确认老人当前是否静息或服药后状态，必要时请护工复测。',
    }
  }
  return null
}

function pressureAdvice(status = {}) {
  const high = Number(status.bloodPressureHigh)
  const low = Number(status.bloodPressureLow)
  if (!Number.isFinite(high) || !Number.isFinite(low)) return null
  if (high >= 140 || low >= 90) {
    return {
      metric: '血压',
      title: '血压偏高',
      level: 'warning',
      action: '建议联系护工确认老人是否已复测，并关注是否伴随头晕、胸闷等不适。',
    }
  }
  return null
}

function temperatureAdvice(value) {
  const number = Number(value)
  if (!Number.isFinite(number)) return null
  if (number >= 37.3) {
    return {
      metric: '体温',
      title: '体温偏高',
      level: 'warning',
      action: '建议关注是否有发热、咳嗽或乏力，必要时请护工协助复测。',
    }
  }
  if (number < 35.5) {
    return {
      metric: '体温',
      title: '体温偏低',
      level: 'warning',
      action: '建议确认测量方式和老人保暖情况，必要时请护工复测。',
    }
  }
  return null
}

function oxygenAdvice(value) {
  const number = Number(value)
  if (!Number.isFinite(number)) return null
  if (number < 95) {
    return {
      metric: '血氧',
      title: '血氧偏低',
      level: 'warning',
      action: '建议尽快联系护工复测，并观察老人是否有气短、胸闷或明显乏力。',
    }
  }
  return null
}
