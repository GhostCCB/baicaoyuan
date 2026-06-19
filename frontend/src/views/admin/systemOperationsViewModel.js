export function buildHealthCards(health = {}, frontendVersion = 'dev') {
  const components = health.components || {}
  const databaseComponent = components.database || components.db
  return [
    {
      key: 'application',
      name: '应用服务',
      status: normalizeStatus(components.application?.status || health.application || health.status),
      description: components.application?.detail || 'Spring Boot API',
    },
    {
      key: 'frontend',
      name: '前端构建',
      status: 'UP',
      description: `Vue 前端 ${frontendVersion || 'dev'}`,
    },
    {
      key: 'database',
      name: '业务数据库',
      status: normalizeStatus(databaseComponent?.status || health.database),
      description: databaseComponent?.detail || 'MySQL / H2 数据连接',
    },
    {
      key: 'redis',
      name: '实时缓存',
      status: normalizeStatus(components.redis?.status || health.redis),
      description: components.redis?.detail || 'Redis 缓存与会话能力',
    },
  ]
}

export function overallHealthStatus(cards = []) {
  const hasDown = cards.some(card => card.status !== 'UP')
  return hasDown
    ? { status: 'DOWN', label: '部分异常', type: 'danger' }
    : { status: 'UP', label: '运行正常', type: 'success' }
}

export function operationRiskTag(log = {}) {
  const result = String(log.result || '').toLowerCase()
  const action = String(log.action || '').toUpperCase()
  const method = String(log.requestMethod || '').toUpperCase()
  const path = String(log.requestPath || '').toLowerCase()

  if (['failure', 'failed', 'error'].includes(result)) {
    return { label: '失败', type: 'danger' }
  }
  if (action === 'DELETE' || method === 'DELETE') {
    return { label: '高风险', type: 'danger' }
  }
  if (isSensitiveWrite(method, path) || ['RESET_PASSWORD', 'DISABLE'].includes(action)) {
    return { label: '需复核', type: 'warning' }
  }
  return { label: '常规', type: 'info' }
}

export function normalizeOperationLogFilters(filters = {}) {
  const result = {}
  for (const key of ['keyword', 'role', 'status', 'action', 'resourceType', 'requestMethod', 'riskLevel']) {
    const value = String(filters[key] ?? '').trim()
    if (value) {
      result[key] = value
    }
  }
  if (filters.centerId) {
    result.centerId = filters.centerId
  }
  if (filters.startDate) {
    result.startDate = filters.startDate
  }
  if (filters.endDate) {
    result.endDate = filters.endDate
  }
  result.current = filters.current || 1
  result.size = filters.size || 10
  return result
}

export function validateConfigValue(config = {}, value = '') {
  const text = String(value ?? '').trim()
  const type = String(config.valueType || config.value_type || 'string').toLowerCase()

  if (!text) return '配置值不能为空'
  if (text.length > 500) return '配置值不能超过 500 个字符'
  if (type === 'number' && !/^-?\d+(\.\d+)?$/.test(text)) return '请输入数字'
  if (type === 'boolean' && !['true', 'false'].includes(text.toLowerCase())) return '请输入 true 或 false'
  if (containsHtmlTag(text)) return '配置值不能包含脚本或 HTML 标签'
  if (containsSensitiveValue(text)) return '配置值不能包含密钥、令牌或连接串'
  return ''
}

function normalizeStatus(status) {
  return String(status || 'DOWN').toUpperCase() === 'UP' ? 'UP' : 'DOWN'
}

function isSensitiveWrite(method, path) {
  if (!['POST', 'PUT', 'PATCH'].includes(method)) return false
  return ['/system/configs', '/system/users', '/system/centers'].some(prefix => path.startsWith(prefix))
}

function containsHtmlTag(value) {
  return /<\s*\/?\s*[a-z][^>]*>/i.test(value)
}

function containsSensitiveValue(value) {
  const lower = value.toLowerCase()
  return [
    'secret=',
    'password=',
    'token=',
    'jwt=',
    'api_key=',
    'apikey=',
    'jdbc:',
    'redis://',
  ].some(token => lower.includes(token))
}
