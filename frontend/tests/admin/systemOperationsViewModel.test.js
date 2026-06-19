import test from 'node:test'
import assert from 'node:assert/strict'

import {
  buildHealthCards,
  normalizeOperationLogFilters,
  operationRiskTag,
  overallHealthStatus,
  validateConfigValue,
} from '../../src/views/admin/systemOperationsViewModel.js'

test('buildHealthCards includes frontend version and marks degraded services', () => {
  const cards = buildHealthCards({
    application: 'UP',
    database: 'DOWN',
    redis: 'UP',
  }, '0.0.1')

  assert.deepEqual(cards.map(card => card.name), [
    '应用服务',
    '前端构建',
    '业务数据库',
    '实时缓存',
  ])
  assert.equal(cards[1].description, 'Vue 前端 0.0.1')
  assert.equal(cards[2].status, 'DOWN')
  assert.deepEqual(overallHealthStatus(cards), {
    status: 'DOWN',
    label: '部分异常',
    type: 'danger',
  })
})

test('buildHealthCards maps actuator UP health payload to an all green status', () => {
  const cards = buildHealthCards({
    status: 'UP',
    components: {
      db: {
        status: 'UP',
        detail: 'MySQL ready',
      },
      redis: {
        status: 'UP',
        detail: 'Redis ready',
      },
    },
  }, '0.0.1')

  assert.deepEqual(cards.map(card => ({
    key: card.key,
    status: card.status,
    description: card.description,
  })), [
    {
      key: 'application',
      status: 'UP',
      description: 'Spring Boot API',
    },
    {
      key: 'frontend',
      status: 'UP',
      description: 'Vue 前端 0.0.1',
    },
    {
      key: 'database',
      status: 'UP',
      description: 'MySQL ready',
    },
    {
      key: 'redis',
      status: 'UP',
      description: 'Redis ready',
    },
  ])
  assert.deepEqual(overallHealthStatus(cards), {
    status: 'UP',
    label: '运行正常',
    type: 'success',
  })
})

test('operationRiskTag highlights failed and sensitive operations', () => {
  assert.deepEqual(operationRiskTag({
    action: 'DELETE',
    requestMethod: 'DELETE',
    requestPath: '/system/users/8',
    result: 'success',
  }), {
    label: '高风险',
    type: 'danger',
  })

  assert.deepEqual(operationRiskTag({
    action: 'UPDATE',
    requestMethod: 'PUT',
    requestPath: '/system/configs/3',
    result: 'success',
  }), {
    label: '需复核',
    type: 'warning',
  })

  assert.deepEqual(operationRiskTag({
    action: 'QUERY',
    requestMethod: 'GET',
    requestPath: '/system/health',
    result: 'success',
  }), {
    label: '常规',
    type: 'info',
  })
})

test('normalizeOperationLogFilters keeps extended audit filters compact', () => {
  assert.deepEqual(normalizeOperationLogFilters({
    keyword: '  admin  ',
    role: 'admin',
    status: '',
    centerId: null,
    action: 'UPDATE',
    resourceType: 'system_config',
    requestMethod: 'PUT',
    riskLevel: 'review',
    current: 2,
    size: 20,
  }), {
    keyword: 'admin',
    role: 'admin',
    action: 'UPDATE',
    resourceType: 'system_config',
    requestMethod: 'PUT',
    riskLevel: 'review',
    current: 2,
    size: 20,
  })
})

test('validateConfigValue enforces editable safe configuration types', () => {
  assert.equal(validateConfigValue({ valueType: 'string' }, '   '), '配置值不能为空')
  assert.equal(validateConfigValue({ valueType: 'number' }, 'abc'), '请输入数字')
  assert.equal(validateConfigValue({ valueType: 'boolean' }, 'yes'), '请输入 true 或 false')
  assert.equal(validateConfigValue({ valueType: 'string' }, '<script>alert(1)</script>'), '配置值不能包含脚本或 HTML 标签')
  assert.equal(validateConfigValue({ valueType: 'string' }, 'secret=abc123'), '配置值不能包含密钥、令牌或连接串')
  assert.equal(validateConfigValue({ valueType: 'number' }, '60'), '')
  assert.equal(validateConfigValue({ valueType: 'string' }, '百草园'), '')
})
