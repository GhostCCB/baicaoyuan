import test from 'node:test'
import assert from 'node:assert/strict'

import {
  activityAssistActionText,
  activityAssistDisabled,
  buildElderlyHomeStats,
  caregiverAvailabilityText,
  formatBloodOxygen,
  formatBloodPressure,
  healthStatusText,
  healthStatusType,
} from '../../src/views/elderly/elderlyViewModel.js'

test('buildElderlyHomeStats summarizes profile, health and activities for large cards', () => {
  const stats = buildElderlyHomeStats(
    { roomNumber: '三楼康复区', bedNumber: 'A-301-2', caregiverName: '张护工' },
    { heartRate: 78, bloodPressureHigh: 128, bloodPressureLow: 80, bloodOxygen: 98, status: 'normal' },
    [{ id: 1 }, { id: 2 }],
  )

  assert.deepEqual(stats, [
    { label: '居住房间', value: '三楼康复区 A-301-2' },
    { label: '当前心率', value: '78次/分' },
    { label: '血压', value: '128/80mmHg' },
    { label: '可参加活动', value: 2 },
  ])
})

test('health helpers format missing and warning data clearly', () => {
  assert.equal(formatBloodPressure({ bloodPressureHigh: 128, bloodPressureLow: 80 }), '128/80mmHg')
  assert.equal(formatBloodPressure({}), '--')
  assert.equal(formatBloodOxygen(98), '98%')
  assert.equal(formatBloodOxygen(null), '--')
  assert.equal(healthStatusText('warning'), '需要护工关注')
  assert.equal(healthStatusType('warning'), 'danger')
})

test('activity assist helpers guide elderly users without complex actions', () => {
  assert.equal(activityAssistActionText({ participationStatus: 'not_registered' }), '请护工帮我参加')
  assert.equal(activityAssistDisabled({ participationStatus: 'not_registered' }), false)
  assert.equal(activityAssistActionText({ participationStatus: 'assist_requested' }), '已通知护工')
  assert.equal(activityAssistDisabled({ participationStatus: 'assist_requested' }), true)
  assert.equal(activityAssistActionText({ participationStatus: 'registered' }), '已安排参加')
  assert.equal(activityAssistDisabled({ participationStatus: 'registered' }), true)
  assert.equal(activityAssistActionText({ status: 'finished' }), '活动已结束')
  assert.equal(activityAssistDisabled({ status: 'finished' }), true)
})

test('caregiverAvailabilityText falls back when there is no shift data', () => {
  assert.equal(caregiverAvailabilityText({ shiftTypeName: '白班', shiftPeriod: '09:00-18:00' }), '白班 09:00-18:00')
  assert.equal(caregiverAvailabilityText({ name: '张护工' }), '今日排班待确认')
})
