import test from 'node:test'
import assert from 'node:assert/strict'

import {
  buildScheduleCards,
  buildAiSuggestionGroups,
  aiSuggestionBadgeType,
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

test('buildScheduleCards sorts shifts on the same day by business order', () => {
  const cards = buildScheduleCards([
    { id: 1, workDate: '2026-06-12', shiftType: 'night' },
    { id: 2, workDate: '2026-06-12', shiftType: 'rest' },
    { id: 3, workDate: '2026-06-12', shiftType: 'day' },
    { id: 4, workDate: '2026-06-12', shiftType: 'morning' },
    { id: 5, workDate: '2026-06-12', shiftType: 'evening' },
  ])

  assert.deepEqual(cards.map(card => card.shiftText), ['早班', '白班', '晚班', '夜班', '休息'])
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

test('buildAiSuggestionGroups normalizes schedule and task demo suggestions for the management panel', () => {
  const groups = buildAiSuggestionGroups({
    scheduleSuggestions: [
      {
        title: '优先安排重点照护巡查',
        reason: '王奶奶存在高优先级健康预警',
        action: '为早班护工增加一次健康复查',
        priority: 'high',
      },
    ],
    taskSuggestions: [
      {
        title: '太极拳活动任务拆分',
        reason: '活动将在未来 7 天内开始',
        action: '安排一名护工负责签到，一名护工负责现场安全',
        priority: 'normal',
      },
    ],
  })

  assert.equal(groups.length, 2)
  assert.equal(groups[0].title, 'AI 排班建议')
  assert.equal(groups[0].items[0].priorityLabel, '高优先级')
  assert.equal(groups[0].items[0].reason, '王奶奶存在高优先级健康预警')
  assert.equal(groups[1].title, 'AI 任务建议')
  assert.equal(groups[1].items[0].action, '安排一名护工负责签到，一名护工负责现场安全')
})

test('ai suggestion helpers keep empty backend responses presentable', () => {
  const groups = buildAiSuggestionGroups({})

  assert.equal(groups[0].items[0].title, '暂无新的排班建议')
  assert.equal(groups[1].items[0].title, '暂无新的任务建议')
  assert.equal(aiSuggestionBadgeType('high'), 'danger')
  assert.equal(aiSuggestionBadgeType('normal'), 'success')
  assert.equal(aiSuggestionBadgeType('unknown'), 'info')
})
