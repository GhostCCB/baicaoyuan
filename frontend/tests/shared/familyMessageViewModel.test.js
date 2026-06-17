import test from 'node:test'
import assert from 'node:assert/strict'

import {
  buildFamilyMessagePreview,
  filterFamilyMessageInbox,
  familyMessageSubtitle,
  familyMessageTimeText,
  messageAiDraftText,
  messageCategoryName,
  messageReplyStatusText,
} from '../../src/views/shared/familyMessageViewModel.js'

test('familyMessageSubtitle describes sender and related elderly', () => {
  assert.equal(
    familyMessageSubtitle({ familyName: '王小明', elderlyName: '王奶奶' }),
    '王小明 关于 王奶奶',
  )
  assert.equal(familyMessageSubtitle({}), '家属 关于 老人')
})

test('familyMessageTimeText formats backend date-time', () => {
  assert.equal(familyMessageTimeText('2026-06-11T12:30:00'), '2026-06-11 12:30')
  assert.equal(familyMessageTimeText(null), '刚刚')
})

test('buildFamilyMessagePreview keeps the newest display limit', () => {
  const result = buildFamilyMessagePreview([
    { id: 1, familyName: '王小明', elderlyName: '王奶奶', createTime: '2026-06-11T12:30:00' },
    { id: 2, familyName: '李小华', elderlyName: '李爷爷', createTime: '2026-06-11T11:30:00' },
  ], 1)

  assert.equal(result.length, 1)
  assert.equal(result[0].subtitle, '王小明 关于 王奶奶')
  assert.equal(result[0].timeText, '2026-06-11 12:30')
})

test('buildFamilyMessagePreview derives reply status and category display fields', () => {
  const result = buildFamilyMessagePreview([
    {
      id: 1,
      familyName: '王小明',
      elderlyName: '王奶奶',
      content: '投诉夜间响应太慢',
      status: 'sent',
      createTime: '2026-06-11T12:30:00',
    },
  ])

  assert.equal(result[0].replyStatus, 'pending')
  assert.equal(result[0].replyStatusText, '待回复')
  assert.equal(result[0].readStatus, 'unread')
  assert.equal(result[0].category, 'complaint')
  assert.equal(result[0].categoryName, '投诉')
  assert.match(result[0].aiReplyDraft, /已收到/)
})

test('filterFamilyMessageInbox supports pending, replied, unread and category filters', () => {
  const messages = buildFamilyMessagePreview([
    { id: 1, content: '投诉夜间响应太慢', status: 'sent' },
    { id: 2, content: '建议增加活动', status: 'replied' },
    { id: 3, content: '想咨询饮食安排', status: 'read' },
  ])

  assert.deepEqual(filterFamilyMessageInbox(messages, { replyStatus: 'pending' }).map(item => item.id), [1, 3])
  assert.deepEqual(filterFamilyMessageInbox(messages, { replyStatus: 'replied' }).map(item => item.id), [2])
  assert.deepEqual(filterFamilyMessageInbox(messages, { readStatus: 'unread' }).map(item => item.id), [1])
  assert.deepEqual(filterFamilyMessageInbox(messages, { category: 'suggestion' }).map(item => item.id), [2])
})

test('message helpers expose stable reserved AI and status labels', () => {
  assert.equal(messageReplyStatusText('replied'), '已回复')
  assert.equal(messageReplyStatusText('pending'), '待回复')
  assert.equal(messageCategoryName('special_request'), '特殊需求')
  assert.match(messageAiDraftText({ category: 'consultation', elderlyName: '王奶奶' }), /王奶奶/)
})
