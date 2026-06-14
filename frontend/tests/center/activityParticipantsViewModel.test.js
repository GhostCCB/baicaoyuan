import test from 'node:test'
import assert from 'node:assert/strict'

import {
  participantHealthText,
  participantRoomBedText,
} from '../../src/views/center/activityParticipantsViewModel.js'

test('participantRoomBedText joins room and bed while keeping missing data readable', () => {
  assert.equal(participantRoomBedText({ roomNumber: '三楼康复区', bedNumber: 'A-301-2' }), '三楼康复区 / A-301-2')
  assert.equal(participantRoomBedText({ roomNumber: '三楼康复区' }), '三楼康复区')
  assert.equal(participantRoomBedText({}), '--')
})

test('participantHealthText maps known health statuses for activity execution', () => {
  assert.equal(participantHealthText({ healthStatus: 'normal' }), '正常')
  assert.equal(participantHealthText({ healthStatus: 'warning' }), '需关注')
  assert.equal(participantHealthText({ healthStatus: 'danger' }), '高风险')
  assert.equal(participantHealthText({ healthStatus: '术后观察' }), '术后观察')
  assert.equal(participantHealthText({}), '--')
})
