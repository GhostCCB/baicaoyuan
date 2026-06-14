import test from 'node:test'
import assert from 'node:assert/strict'

import {
  canSendMessage,
  messageDirectionText,
  messageTargetName,
  messageTimeText,
} from '../../src/views/family/familyMessagesViewModel.js'

test('messageTargetName maps message target types', () => {
  assert.equal(messageTargetName('caregiver'), '联系护工')
  assert.equal(messageTargetName('manager'), '给管理者留言')
  assert.equal(messageTargetName('caregiver_reply'), '护工回复')
  assert.equal(messageTargetName('manager_reply'), '管理者回复')
  assert.equal(messageTargetName('unknown'), '留言')
})

test('messageTimeText formats backend date-time', () => {
  assert.equal(messageTimeText('2026-06-11T12:30:00'), '2026-06-11 12:30')
  assert.equal(messageTimeText(null), '刚刚')
})

test('canSendMessage requires elderly, target, and non-empty content', () => {
  assert.equal(canSendMessage(1, 'caregiver', '今天情况怎么样'), true)
  assert.equal(canSendMessage(null, 'caregiver', '今天情况怎么样'), false)
  assert.equal(canSendMessage(1, '', '今天情况怎么样'), false)
  assert.equal(canSendMessage(1, 'caregiver', '   '), false)
})

test('messageDirectionText distinguishes sent messages from received replies', () => {
  assert.equal(messageDirectionText({ targetType: 'caregiver', receiverName: '护工张三' }), '发送给 护工张三')
  assert.equal(messageDirectionText({ targetType: 'caregiver_reply', receiverName: '王小明' }), '收到护工回复')
  assert.equal(messageDirectionText({ targetType: 'manager_reply' }), '收到管理者回复')
})
