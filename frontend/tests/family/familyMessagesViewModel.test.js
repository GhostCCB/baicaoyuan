import test from 'node:test'
import assert from 'node:assert/strict'

import {
  buildFamilyMessageConversations,
  canSendMessage,
  filterFamilyConversations,
  messageDirectionText,
  messageReadStatusText,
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

test('buildFamilyMessageConversations groups questions and replies by recipient', () => {
  const conversations = buildFamilyMessageConversations([
    {
      id: 1,
      targetType: 'caregiver',
      receiverUserId: 3,
      receiverName: '护工张三',
      content: '今天状态怎么样',
      status: 'replied',
      createTime: '2026-06-11T09:00:00',
    },
    {
      id: 2,
      targetType: 'caregiver_reply',
      receiverUserId: 2,
      receiverName: '王小明',
      content: '今天状态平稳',
      status: 'sent',
      createTime: '2026-06-11T10:00:00',
    },
    {
      id: 3,
      targetType: 'manager',
      receiverUserId: 4,
      receiverName: '中心管理员李四',
      content: '建议增加康复活动',
      status: 'read',
      createTime: '2026-06-10T19:00:00',
    },
  ])

  assert.equal(conversations.length, 2)
  assert.equal(conversations[0].targetType, 'caregiver')
  assert.equal(conversations[0].counterpartName, '护工张三')
  assert.equal(conversations[0].messages.length, 2)
  assert.equal(conversations[0].unreadCount, 1)
  assert.equal(conversations[0].replyStatus, 'replied')
  assert.equal(conversations[1].targetType, 'manager')
  assert.equal(conversations[1].replyStatus, 'pending')
})

test('buildFamilyMessageConversations keeps different caregiver recipients isolated', () => {
  const conversations = buildFamilyMessageConversations([
    {
      id: 1,
      targetType: 'caregiver',
      receiverUserId: 3,
      receiverName: '护工张三',
      content: '今天上午状态怎么样',
      status: 'sent',
      createTime: '2026-06-11T09:00:00',
    },
    {
      id: 2,
      targetType: 'caregiver',
      receiverUserId: 6,
      receiverName: '护工赵六',
      content: '下午康复训练辛苦了',
      status: 'sent',
      createTime: '2026-06-11T15:00:00',
    },
  ])

  assert.equal(conversations.length, 2)
  assert.deepEqual(
    conversations.map(item => item.counterpartName),
    ['护工赵六', '护工张三'],
  )
  assert.deepEqual(
    conversations.map(item => item.messages.map(message => message.receiverUserId)),
    [[6], [3]],
  )
})

test('filterFamilyConversations supports read and reply status filters', () => {
  const conversations = buildFamilyMessageConversations([
    { id: 1, targetType: 'caregiver', receiverUserId: 3, receiverName: '护工张三', status: 'replied', createTime: '2026-06-11T09:00:00' },
    { id: 2, targetType: 'caregiver_reply', receiverUserId: 2, receiverName: '王小明', status: 'sent', createTime: '2026-06-11T10:00:00' },
    { id: 3, targetType: 'manager', receiverUserId: 4, receiverName: '中心管理员李四', status: 'read', createTime: '2026-06-10T19:00:00' },
  ])

  assert.deepEqual(filterFamilyConversations(conversations, { readStatus: 'unread' }).map(item => item.targetType), ['caregiver'])
  assert.deepEqual(filterFamilyConversations(conversations, { replyStatus: 'pending' }).map(item => item.targetType), ['manager'])
})

test('messageReadStatusText maps message read state', () => {
  assert.equal(messageReadStatusText('sent'), '未读')
  assert.equal(messageReadStatusText('read'), '已读')
  assert.equal(messageReadStatusText('replied'), '已读')
})
