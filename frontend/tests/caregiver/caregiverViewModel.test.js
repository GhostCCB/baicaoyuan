import test from 'node:test'
import assert from 'node:assert/strict'

import {
  buildCaregiverStats,
  formatBloodOxygen,
  formatSchedulePeriod,
  scheduleStatusText,
  scheduleStatusType,
  serviceRelationText,
  serviceRelationType,
  shiftTypeText,
  taskTargetText,
  taskTargetType,
  taskStatusType,
} from '../../src/views/caregiver/caregiverViewModel.js'

test('buildCaregiverStats summarizes assigned elderly and pending work', () => {
  const stats = buildCaregiverStats(
    [
      { id: 1, healthStatus: 'normal' },
      { id: 2, healthStatus: 'attention' },
      { id: 3, healthStatus: 'warning' },
    ],
    [
      { id: 10, status: 'pending' },
      { id: 11, status: 'completed' },
      { id: 12, status: 'pending' },
    ],
  )

  assert.deepEqual(stats, [
    { label: '负责老人', value: 3 },
    { label: '待处理任务', value: 2 },
    { label: '需关注老人', value: 2 },
  ])
})

test('taskStatusType maps backend task status to Element Plus tag types', () => {
  assert.equal(taskStatusType('pending'), 'warning')
  assert.equal(taskStatusType('completed'), 'success')
  assert.equal(taskStatusType('cancelled'), 'info')
})

test('formatBloodOxygen only appends percent when a value exists', () => {
  assert.equal(formatBloodOxygen(98), '98%')
  assert.equal(formatBloodOxygen(null), '--')
})

test('schedule helpers map backend schedule values', () => {
  assert.equal(shiftTypeText('day'), '白班')
  assert.equal(shiftTypeText('night'), '夜班')
  assert.equal(shiftTypeText('unknown'), '常规班')
  assert.equal(scheduleStatusText('working'), '工作中')
  assert.equal(scheduleStatusType('scheduled'), 'warning')
  assert.equal(scheduleStatusType('off'), 'info')
})

test('service relation helpers distinguish primary and shift residents', () => {
  assert.equal(serviceRelationText('primary'), '主责护工')
  assert.equal(serviceRelationType('primary'), 'success')
  assert.equal(serviceRelationText('shift'), '轮班服务')
  assert.equal(serviceRelationType('shift'), 'warning')
})

test('task target helpers describe resident and activity tasks', () => {
  assert.equal(taskTargetText({ elderlyName: '王奶奶' }), '王奶奶')
  assert.equal(taskTargetType({ elderlyName: '王奶奶' }), 'resident')
  assert.equal(taskTargetText({ activityTitle: '午后太极', activityLocation: '一楼活动厅' }), '午后太极 · 一楼活动厅')
  assert.equal(taskTargetType({ activityTitle: '午后太极' }), 'activity')
})

test('formatSchedulePeriod prefers backend shift window and falls back to shift type defaults', () => {
  assert.equal(formatSchedulePeriod({
    shiftStartTime: '2026-06-12T09:00:00',
    shiftEndTime: '2026-06-12T18:00:00',
  }), '09:00-18:00')
  assert.equal(formatSchedulePeriod({ shiftType: 'night' }), '22:00-次日08:00')
})
