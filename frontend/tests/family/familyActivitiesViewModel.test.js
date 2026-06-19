import test from 'node:test'
import assert from 'node:assert/strict'

import {
  activityActionLabel,
  activityActionType,
  activityFeedbackText,
  activityParticipationType,
  canCancelActivity,
  formatActivityTime,
  isActivityActionDisabled,
  isActivityRegistered,
  shouldShowActivityFeedback,
} from '../../src/views/family/familyActivitiesViewModel.js'

test('formatActivityTime formats activity start time for cards', () => {
  assert.equal(formatActivityTime('2026-06-10T09:00:00'), '2026-06-10 09:00')
})

test('activityParticipationType maps family participation status', () => {
  assert.equal(activityParticipationType('registered'), 'success')
  assert.equal(activityParticipationType('signed'), 'primary')
  assert.equal(activityParticipationType('not_registered'), 'info')
})

test('isActivityRegistered returns true for registered or signed activities', () => {
  assert.equal(isActivityRegistered({ participationStatus: 'registered' }), true)
  assert.equal(isActivityRegistered({ participationStatus: 'signed' }), true)
  assert.equal(isActivityRegistered({ participationStatus: 'not_registered' }), false)
})

test('canCancelActivity only allows cancelling registered activities', () => {
  assert.equal(canCancelActivity({ participationStatus: 'registered' }), true)
  assert.equal(canCancelActivity({ participationStatus: 'signed' }), false)
  assert.equal(canCancelActivity({ participationStatus: 'cancelled' }), false)
})

test('activityActionLabel guides register, cancel and signed states', () => {
  assert.equal(activityActionLabel({ participationStatus: 'not_registered' }), '为父母报名')
  assert.equal(activityActionLabel({ participationStatus: 'cancelled' }), '重新报名')
  assert.equal(activityActionLabel({ participationStatus: 'registered' }), '取消报名')
  assert.equal(activityActionLabel({ participationStatus: 'signed' }), '已签到')
})

test('activity action state prevents booking closed activities', () => {
  assert.equal(activityActionType({ participationStatus: 'registered' }), 'danger')
  assert.equal(isActivityActionDisabled({ participationStatus: 'registered' }), false)
  assert.equal(activityActionType({ participationStatus: 'signed' }), 'info')
  assert.equal(isActivityActionDisabled({ participationStatus: 'signed' }), true)
  assert.equal(activityActionType({ participationStatus: 'cancelled' }), 'primary')
  assert.equal(isActivityActionDisabled({ participationStatus: 'cancelled' }), false)
  assert.equal(activityActionType({ status: 'finished', participationStatus: 'not_registered' }), 'info')
  assert.equal(isActivityActionDisabled({ status: 'finished', participationStatus: 'not_registered' }), true)
  assert.equal(activityActionType({ status: 'cancelled', participationStatus: 'not_registered' }), 'info')
  assert.equal(isActivityActionDisabled({ status: 'cancelled', participationStatus: 'not_registered' }), true)
})

test('activity feedback helpers show finished signed activity review', () => {
  const activity = {
    status: 'finished',
    participationStatus: 'signed',
    summary: '活动已完成，护工反馈老人参与积极。',
  }

  assert.equal(shouldShowActivityFeedback(activity), true)
  assert.equal(activityFeedbackText(activity), '活动已完成，护工反馈老人参与积极。')
  assert.equal(shouldShowActivityFeedback({ status: 'finished', participationStatus: 'not_registered' }), false)
  assert.equal(activityFeedbackText({ status: 'finished' }), '活动回顾待补充')
})
