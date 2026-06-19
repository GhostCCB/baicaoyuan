const SHIFT_BUSINESS_ORDER = {
  morning: 0,
  day: 1,
  evening: 2,
  night: 3,
  rest: 4,
}

export function shiftName(shiftType) {
  const mapping = {
    day: '白班',
    morning: '早班',
    evening: '晚班',
    night: '夜班',
    rest: '休息',
  }
  return mapping[shiftType] || shiftType || '未排班'
}

export function staffName(staff = [], caregiverId) {
  const person = staff.find(item => item.id === caregiverId)
  return person?.realName || person?.username || (caregiverId ? `护理人员 ${caregiverId}` : '未指定护理人员')
}

export function buildScheduleCards(schedules = [], staff = []) {
  return [...schedules]
    .sort(compareScheduleCards)
    .map(schedule => ({
      ...schedule,
      caregiverName: staffName(staff, schedule.caregiverId),
      shiftText: shiftName(schedule.shiftType),
    }))
}

function compareScheduleCards(left, right) {
  const dateCompare = String(left.workDate || '').localeCompare(String(right.workDate || ''))
  if (dateCompare !== 0) {
    return dateCompare
  }

  const shiftCompare = shiftOrder(left.shiftType) - shiftOrder(right.shiftType)
  if (shiftCompare !== 0) {
    return shiftCompare
  }

  return String(left.shiftType || '').localeCompare(String(right.shiftType || ''))
}

function shiftOrder(shiftType) {
  return Object.prototype.hasOwnProperty.call(SHIFT_BUSINESS_ORDER, shiftType)
    ? SHIFT_BUSINESS_ORDER[shiftType]
    : Number.MAX_SAFE_INTEGER
}

export function aiSuggestionBadgeType(priority) {
  const mapping = {
    high: 'danger',
    normal: 'success',
    low: 'info',
  }
  return mapping[priority] || 'info'
}

export function aiSuggestionPriorityLabel(priority) {
  const mapping = {
    high: '高优先级',
    normal: '常规建议',
    low: '观察项',
  }
  return mapping[priority] || '建议'
}

export function buildAiSuggestionGroups(suggestions = {}) {
  return [
    {
      key: 'schedule',
      title: 'AI 排班建议',
      items: normalizeAiSuggestionItems(
        suggestions.scheduleSuggestions,
        '暂无新的排班建议',
        '当前排班没有明显风险信号。',
        '保持每日交接复核，关注请假、健康预警和活动安排变化。',
      ),
    },
    {
      key: 'task',
      title: 'AI 任务建议',
      items: normalizeAiSuggestionItems(
        suggestions.taskSuggestions,
        '暂无新的任务建议',
        '当前没有活动拆分或预警跟进触发项。',
        '继续按日常健康检查、用药提醒和活动协助派发任务。',
      ),
    },
  ]
}

function normalizeAiSuggestionItems(items, emptyTitle, emptyReason, emptyAction) {
  const source = Array.isArray(items) && items.length > 0
    ? items
    : [{ title: emptyTitle, reason: emptyReason, action: emptyAction, priority: 'low' }]

  return source.map(item => {
    const priority = item.priority || 'low'
    return {
      title: item.title || emptyTitle,
      reason: item.reason || emptyReason,
      action: item.action || emptyAction,
      priority,
      priorityLabel: aiSuggestionPriorityLabel(priority),
    }
  })
}

export function isActivityTaskType(taskType) {
  return String(taskType || '').startsWith('activity_')
}

export function requiredTaskTarget(taskType) {
  return isActivityTaskType(taskType) ? 'activity' : 'elderly'
}

export function taskTargetLabel(task = {}) {
  if (task.activityTitle || task.activityId) {
    return [task.activityTitle || '活动任务', task.activityLocation].filter(Boolean).join(' · ')
  }
  return task.elderlyName || '未指定老人'
}
