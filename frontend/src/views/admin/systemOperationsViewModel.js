export function buildHealthCards(health = {}, frontendVersion = 'dev') {
  return [
    {
      key: 'application',
      name: '应用服务',
      status: normalizeStatus(health.application),
      description: 'Spring Boot API',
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
      status: normalizeStatus(health.database),
      description: 'MySQL / H2 数据连接',
    },
    {
      key: 'redis',
      name: '实时缓存',
      status: normalizeStatus(health.redis),
      description: 'Redis 缓存与会话能力',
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

export function validateConfigValue(config = {}, value = '') {
  const text = String(value ?? '').trim()
  const type = String(config.valueType || config.value_type || 'string').toLowerCase()

  if (!text) return '配置值不能为空'
  if (text.length > 500) return '配置值不能超过 500 个字符'
  if (type === 'number' && !/^-?\d+(\.\d+)?$/.test(text)) return '请输入数字'
  if (type === 'boolean' && !['true', 'false'].includes(text.toLowerCase())) return '请输入 true 或 false'
  return ''
}

function normalizeStatus(status) {
  return String(status || 'DOWN').toUpperCase() === 'UP' ? 'UP' : 'DOWN'
}

function isSensitiveWrite(method, path) {
  if (!['POST', 'PUT', 'PATCH'].includes(method)) return false
  return ['/system/configs', '/system/users', '/system/centers'].some(prefix => path.startsWith(prefix))
}
