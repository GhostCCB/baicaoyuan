import test from 'node:test'
import assert from 'node:assert/strict'

import {
  buildFamilyMessagePreview,
  familyMessageSubtitle,
  familyMessageTimeText,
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
