import test from 'node:test'
import assert from 'node:assert/strict'

import {
  buildNotificationPreview,
  countUnreadNotifications,
  notificationLevelType,
  notificationTimeText,
} from '../../src/views/family/familyNotificationsViewModel.js'

test('countUnreadNotifications counts unread notifications only', () => {
  assert.equal(countUnreadNotifications([{ read: false }, { read: true }, { read: false }]), 2)
})

test('notificationLevelType maps backend alert levels to Element Plus tag types', () => {
  assert.equal(notificationLevelType('warning'), 'warning')
  assert.equal(notificationLevelType('danger'), 'danger')
  assert.equal(notificationLevelType('info'), 'info')
})

test('notificationTimeText formats backend date-time', () => {
  assert.equal(notificationTimeText('2026-06-08T08:30:00'), '2026-06-08 08:30')
  assert.equal(notificationTimeText(null), '时间未知')
})

test('buildNotificationPreview limits latest notifications and formats time', () => {
  const result = buildNotificationPreview([
    { id: 1, title: '血压提醒', createTime: '2026-06-08T08:30:00' },
    { id: 2, title: '心率提醒', createTime: '2026-06-08T09:30:00' },
  ], 1)

  assert.equal(result.length, 1)
  assert.equal(result[0].timeText, '2026-06-08 08:30')
})
