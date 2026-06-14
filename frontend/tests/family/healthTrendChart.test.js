import test from 'node:test'
import assert from 'node:assert/strict'

import { buildHeartRateTrendOption, toTimeLabel } from '../../src/views/family/health/trendChart.js'

test('toTimeLabel formats backend date-time as chart label', () => {
  assert.equal(toTimeLabel('2026-06-08T12:00:00'), '06-08 12:00')
})

test('buildHeartRateTrendOption maps health logs to line chart option', () => {
  const option = buildHeartRateTrendOption([
    { recordTime: '2026-06-08T08:00:00', heartRate: 76 },
    { recordTime: '2026-06-08T12:00:00', heartRate: 82 },
  ])

  assert.deepEqual(option.xAxis.data, ['06-08 08:00', '06-08 12:00'])
  assert.deepEqual(option.series[0].data, [76, 82])
})
