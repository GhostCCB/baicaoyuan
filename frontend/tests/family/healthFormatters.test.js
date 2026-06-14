import test from 'node:test'
import assert from 'node:assert/strict'

import { formatPercent } from '../../src/views/family/health/formatters.js'

test('formatPercent hides the percent symbol when value is missing', () => {
  assert.equal(formatPercent(null), '--')
  assert.equal(formatPercent(undefined), '--')
})

test('formatPercent appends percent symbol when value is present', () => {
  assert.equal(formatPercent(98), '98%')
})
