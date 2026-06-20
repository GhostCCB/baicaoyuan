import test from 'node:test'
import assert from 'node:assert/strict'

import {
  activityAssistActionText,
  activityAssistDisabled,
  buildElderlyHomeStats,
  caregiverAvailabilityText,
  formatBloodOxygen,
  formatBloodPressure,
  healthAdviceText,
  healthStatusText,
  healthStatusType,
  messageStatusText,
  messageTimeText,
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

test('healthAdviceText gives elderly users clear guidance for warning, unsynced and stable data', () => {
  assert.equal(
    healthAdviceText({ status: 'warning', recordTime: '2026-06-19T09:30:00' }),
    '当前有指标需要关注，如有不适请立即联系护工。',
  )
  assert.equal(
    healthAdviceText({ status: 'normal' }),
    '暂未同步健康数据，护工会在日常巡查中协助记录。',
  )
  assert.equal(
    healthAdviceText({ status: 'normal', recordTime: '2026-06-19T09:30:00' }),
    '当前关键指标平稳，请保持规律作息和适度活动。',
  )
})

test('message helpers keep caregiver contact history readable for sent, replied, unknown and untimed messages', () => {
  assert.equal(messageStatusText('sent'), '已发送')
  assert.equal(messageStatusText('replied'), '已回复')
  assert.equal(messageStatusText('archived'), '已记录')
  assert.equal(messageTimeText(), '时间待定')
})
