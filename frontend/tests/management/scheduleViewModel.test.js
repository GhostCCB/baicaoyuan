import test from 'node:test'
import assert from 'node:assert/strict'

import {
  buildScheduleCards,
  isActivityTaskType,
  requiredTaskTarget,
  shiftName,
  staffName,
  taskTargetLabel,
} from '../../src/views/management/managementScheduleViewModel.js'

test('buildScheduleCards maps caregiver names and shift text for calendar cards', () => {
  const cards = buildScheduleCards(
    [
      { id: 1, caregiverId: 3, workDate: '2026-06-12', shiftType: 'day', status: 'scheduled' },
      { id: 2, caregiverId: 5, workDate: '2026-06-12', shiftType: 'night', status: 'working' },
    ],
    [
      { id: 3, realName: '护工张三' },
      { id: 5, realName: '护工赵六' },
    ],
  )

  assert.equal(cards[0].caregiverName, '护工张三')
  assert.equal(cards[0].shiftText, '白班')
  assert.equal(cards[1].caregiverName, '护工赵六')
  assert.equal(cards[1].shiftText, '夜班')
})

test('task type helpers distinguish activity tasks from resident care tasks', () => {
  assert.equal(isActivityTaskType('activity_host'), true)
  assert.equal(isActivityTaskType('activity_assist'), true)
  assert.equal(isActivityTaskType('health_check'), false)
  assert.equal(requiredTaskTarget('activity_host'), 'activity')
  assert.equal(requiredTaskTarget('meal_assist'), 'elderly')
})

test('taskTargetLabel prefers activity details when a task is bound to an activity', () => {
  assert.equal(taskTargetLabel({ elderlyName: '王奶奶' }), '王奶奶')
  assert.equal(taskTargetLabel({ activityTitle: '太极拳活动', activityLocation: '一楼活动室' }), '太极拳活动 · 一楼活动室')
  assert.equal(taskTargetLabel({ activityId: 2 }), '活动任务')
})

test('fallback helpers keep unknown data readable', () => {
  assert.equal(shiftName('evening'), '晚班')
  assert.equal(shiftName('custom'), 'custom')
  assert.equal(staffName([{ id: 1, realName: '护工A' }], 99), '护理人员 99')
})
