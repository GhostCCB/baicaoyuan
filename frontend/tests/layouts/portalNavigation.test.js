import test from 'node:test'
import assert from 'node:assert/strict'

import { getElderlyEntryPath } from '../../src/layouts/portalNavigation.js'

test('elderly entry sends visitors to elderly login redirect', () => {
  assert.equal(getElderlyEntryPath(), '/login?redirect=/elderly')
  assert.equal(getElderlyEntryPath('family'), '/login?redirect=/elderly')
  assert.equal(getElderlyEntryPath('caregiver'), '/login?redirect=/elderly')
})

test('elderly entry sends elderly users directly to their workspace', () => {
  assert.equal(getElderlyEntryPath('elderly'), '/elderly')
})
