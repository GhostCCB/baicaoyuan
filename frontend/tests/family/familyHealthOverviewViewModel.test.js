import test from 'node:test'
import assert from 'node:assert/strict'

import {
  buildHealthMetricCards,
  bloodPressureText,
  filterNotificationsByElderly,
  healthDetailRoute,
  healthStatusText,
  latestRecordSummary,
  resolveSelectedElderlyId,
} from '../../src/views/family/familyHealthOverviewViewModel.js'

test('bloodPressureText formats pressure only when both values exist', () => {
  assert.equal(bloodPressureText({ bloodPressureHigh: 128, bloodPressureLow: 78 }), '128/78')
  assert.equal(bloodPressureText({ bloodPressureHigh: 128 }), '--/--')
})

test('buildHealthMetricCards maps latest health status into dashboard cards', () => {
  const cards = buildHealthMetricCards({
    heartRate: 78,
    temperature: 36.5,
    bloodPressureHigh: 145,
    bloodPressureLow: 92,
    bloodOxygen: 94,
  })

  assert.equal(cards.length, 4)
  assert.equal(cards[0].label, '心率')
  assert.equal(cards[0].value, 78)
  assert.equal(cards[1].value, '145/92')
  assert.equal(cards[1].status, 'warning')
  assert.equal(cards[3].statusText, '需关注')
})

test('healthStatusText keeps backend health labels readable', () => {
  assert.equal(healthStatusText('normal'), '状态平稳')
  assert.equal(healthStatusText('attention'), '需要关注')
  assert.equal(healthStatusText('warning'), '重点关注')
  assert.equal(healthStatusText('unknown'), '待评估')
})

test('filterNotificationsByElderly keeps notifications for selected elderly only', () => {
  const result = filterNotificationsByElderly([
    { id: 1, elderlyId: 1, message: 'A' },
    { id: 2, elderlyId: 2, message: 'B' },
  ], 2)

  assert.deepEqual(result, [{ id: 2, elderlyId: 2, message: 'B' }])
})

test('latestRecordSummary describes record freshness', () => {
  assert.equal(latestRecordSummary('2026-06-08T08:30:00'), '最近同步：2026-06-08 08:30')
  assert.equal(latestRecordSummary(null), '暂无设备同步记录')
})

test('resolveSelectedElderlyId prefers a bound elderly id from the route', () => {
  const elderlyList = [{ id: 1 }, { id: 2 }]

  assert.equal(resolveSelectedElderlyId(elderlyList, '2'), 2)
  assert.equal(resolveSelectedElderlyId(elderlyList, '99'), 1)
  assert.equal(resolveSelectedElderlyId([], '2'), null)
})

test('healthDetailRoute carries the selected elderly id to detail pages', () => {
  assert.deepEqual(healthDetailRoute('/family/health/heart', 2), {
    path: '/family/health/heart',
    query: { elderlyId: 2 },
  })
  assert.deepEqual(healthDetailRoute('/family/health/heart', null), {
    path: '/family/health/heart',
    query: {},
  })
})
