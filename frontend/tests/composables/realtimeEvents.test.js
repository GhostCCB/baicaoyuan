import test from 'node:test'
import assert from 'node:assert/strict'

import {
  caregiverTasksTopic,
  familyMessagesTopic,
  parseRealtimeMessage,
} from '../../src/composables/realtimeEvents.js'

test('parseRealtimeMessage reads wrapped websocket events', () => {
  const event = parseRealtimeMessage({
    body: JSON.stringify({
      eventType: 'completed',
      data: { id: 10, title: '晨间血压复测' },
    }),
  })

  assert.deepEqual(event, {
    eventType: 'completed',
    data: { id: 10, title: '晨间血压复测' },
  })
})

test('parseRealtimeMessage keeps legacy raw payloads readable', () => {
  const event = parseRealtimeMessage({
    body: JSON.stringify({ id: 3, message: '心率异常' }),
  }, 'health_alert')

  assert.deepEqual(event, {
    eventType: 'health_alert',
    data: { id: 3, message: '心率异常' },
  })
})

test('parseRealtimeMessage returns null for malformed websocket payloads', () => {
  assert.equal(parseRealtimeMessage({ body: '{bad json' }), null)
  assert.equal(parseRealtimeMessage(null), null)
})

test('realtime topic helpers match backend websocket destinations', () => {
  assert.equal(caregiverTasksTopic(20), '/topic/caregiver/20/tasks')
  assert.equal(familyMessagesTopic(8), '/topic/family/8/messages')
})
