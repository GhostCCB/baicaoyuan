import test from 'node:test'
import assert from 'node:assert/strict'

import { createApiError, normalizeApiError } from '../../src/utils/apiError.js'

test('creates an Error from a backend result payload', () => {
  const error = createApiError(
    {
      code: '400',
      msg: '页码必须大于等于1',
      data: { current: '页码必须大于等于1' },
    },
    400,
  )

  assert.equal(error.name, 'ApiError')
  assert.equal(error.message, '页码必须大于等于1')
  assert.equal(error.code, '400')
  assert.equal(error.status, 400)
  assert.deepEqual(error.data, { current: '页码必须大于等于1' })
})

test('normalizes an axios error by preferring backend message and field data', () => {
  const error = normalizeApiError({
    message: 'Request failed with status code 400',
    response: {
      status: 400,
      data: {
        code: '400',
        msg: '请求参数不合法',
        data: { size: '每页数量不能超过100' },
      },
    },
  })

  assert.equal(error.message, '请求参数不合法')
  assert.equal(error.code, '400')
  assert.equal(error.status, 400)
  assert.deepEqual(error.data, { size: '每页数量不能超过100' })
})

test('normalizes a network error with a fallback message', () => {
  const error = normalizeApiError(new Error('Network Error'), '服务暂不可用')

  assert.equal(error.message, 'Network Error')
  assert.equal(error.code, undefined)
  assert.equal(error.status, undefined)
})
