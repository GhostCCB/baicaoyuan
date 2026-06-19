import test from 'node:test'
import assert from 'node:assert/strict'

import {
  buildCaregiverStats,
  buildActivityTaskHighlights,
  buildTodayScheduleSummary,
  buildWeeklyScheduleCalendar,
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

test('buildWeeklyScheduleCalendar fills a complete week with rest days', () => {
  const calendar = buildWeeklyScheduleCalendar([
    { id: 1, workDate: '2026-06-15', shiftType: 'day', status: 'scheduled' },
    { id: 2, workDate: '2026-06-17', shiftType: 'night', status: 'working', signInTime: '2026-06-17T22:03:00' },
  ], '2026-06-15')

  assert.equal(calendar.length, 7)
  assert.equal(calendar[0].dateLabel, '06-15')
  assert.equal(calendar[0].weekdayLabel, '周一')
  assert.equal(calendar[0].period, '09:00-18:00')
  assert.equal(calendar[1].shiftTypeName, '休息')
  assert.equal(calendar[1].statusName, '休息')
  assert.equal(calendar[1].isRestDay, true)
  assert.equal(calendar[2].shiftTypeName, '夜班')
  assert.equal(calendar[2].signInTime, '2026-06-17T22:03:00')
})

test('buildTodayScheduleSummary describes shift and attendance status for dashboard', () => {
  const summary = buildTodayScheduleSummary([
    {
      id: 3,
      workDate: '2026-06-15',
      shiftType: 'evening',
      status: 'working',
      signInTime: '2026-06-15T14:02:00',
    },
  ], '2026-06-15')

  assert.equal(summary.title, '晚班')
  assert.equal(summary.statusText, '工作中')
  assert.equal(summary.period, '14:00-22:00')
  assert.equal(summary.attendanceText, '签到 14:02 · 签退 待签退')
  assert.equal(summary.actionHint, '已签到，完成任务后记得签退。')

  const rest = buildTodayScheduleSummary([], '2026-06-15')
  assert.equal(rest.title, '今日休息')
  assert.equal(rest.attendanceText, '无需签到签退')
})

test('buildTodayScheduleSummary does not ask caregivers to clock leave schedules', () => {
  const summary = buildTodayScheduleSummary([
    {
      id: 4,
      workDate: '2026-06-15',
      shiftType: 'day',
      status: 'leave',
    },
  ], '2026-06-15')

  assert.equal(summary.statusText, '请假')
  assert.equal(summary.period, '按请假记录')
  assert.equal(summary.attendanceText, '无需签到签退')
  assert.equal(summary.actionHint, '请假状态，无需打卡。')
})

test('buildActivityTaskHighlights extracts pending activity work with role and time', () => {
  const highlights = buildActivityTaskHighlights([
    { id: 1, status: 'completed', activityTitle: '书法雅集', title: '整理作品' },
    {
      id: 2,
      status: 'pending',
      taskType: 'activity_host',
      title: '组织午后太极',
      activityTitle: '午后太极',
      activityLocation: '一楼活动厅',
      activityStartTime: '2026-06-15T13:30:00',
    },
    {
      id: 3,
      status: 'pending',
      taskType: 'activity_assist',
      title: '协助认知小游戏',
      activityTitle: '认知小游戏',
      scheduledTime: '2026-06-15T10:30:00',
    },
  ])

  assert.equal(highlights.length, 2)
  assert.equal(highlights[0].targetText, '午后太极 · 一楼活动厅')
  assert.equal(highlights[0].roleText, '组织职责')
  assert.equal(highlights[0].timeText, '06-15 13:30')
  assert.equal(highlights[1].roleText, '协助职责')
})
