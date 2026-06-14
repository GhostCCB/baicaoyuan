export function shiftName(shiftType) {
  const mapping = {
    day: '白班',
    morning: '早班',
    evening: '晚班',
    night: '夜班',
  }
  return mapping[shiftType] || shiftType || '未排班'
}

export function staffName(staff = [], caregiverId) {
  const person = staff.find(item => item.id === caregiverId)
  return person?.realName || person?.username || (caregiverId ? `护理人员 ${caregiverId}` : '未指定护理人员')
}

export function buildScheduleCards(schedules = [], staff = []) {
  return [...schedules]
    .sort((left, right) => `${left.workDate || ''}${left.shiftType || ''}`.localeCompare(`${right.workDate || ''}${right.shiftType || ''}`))
    .map(schedule => ({
      ...schedule,
      caregiverName: staffName(staff, schedule.caregiverId),
      shiftText: shiftName(schedule.shiftType),
    }))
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
