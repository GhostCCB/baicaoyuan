import test from 'node:test'
import assert from 'node:assert/strict'

import {
  profileHealthTrendRoute,
} from '../../src/views/family/familyProfileViewModel.js'

test('profileHealthTrendRoute keeps the clicked elderly selected in health history', () => {
  assert.deepEqual(profileHealthTrendRoute(2), {
    path: '/family/health/history',
    query: { elderlyId: 2 },
  })
})
