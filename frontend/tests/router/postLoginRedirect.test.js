import test from 'node:test'
import assert from 'node:assert/strict'

import {
  getRoleHome,
  resolveLoginRole,
  resolvePostLoginTarget,
} from '../../src/router/postLoginRedirect.js'

test('role home maps caregiver to the independent caregiver workspace', () => {
  assert.equal(getRoleHome('caregiver'), '/caregiver')
})

test('role home maps elderly to the accessibility-first elderly workspace', () => {
  assert.equal(getRoleHome('elderly'), '/elderly')
})

test('login role falls back to the selected login card when response role is temporarily missing', () => {
  assert.equal(resolveLoginRole({}, 'caregiver'), 'caregiver')
  assert.equal(resolveLoginRole(null, 'caregiver'), 'caregiver')
})

test('login role prefers the backend role over the selected administrator card', () => {
  assert.equal(resolveLoginRole({ role: 'center_admin' }, 'admin'), 'center_admin')
})

test('caregiver login ignores family redirects and enters caregiver workspace', () => {
  assert.equal(resolvePostLoginTarget('/family', 'caregiver', ['caregiver']), '/caregiver')
  assert.equal(resolvePostLoginTarget('/family/report', 'caregiver', ['caregiver']), '/caregiver')
})

test('elderly login ignores family and caregiver redirects and enters elderly workspace', () => {
  assert.equal(resolvePostLoginTarget('/family', 'elderly', ['elderly']), '/elderly')
  assert.equal(resolvePostLoginTarget('/caregiver/tasks', 'elderly', ['elderly']), '/elderly')
})

test('elderly login preserves elderly redirects', () => {
  assert.equal(resolvePostLoginTarget('/elderly/health', 'elderly', ['elderly']), '/elderly/health')
})

test('caregiver login preserves caregiver redirects', () => {
  assert.equal(resolvePostLoginTarget('/caregiver/tasks', 'caregiver', ['caregiver']), '/caregiver/tasks')
})

test('family login preserves family redirects', () => {
  assert.equal(resolvePostLoginTarget('/family/profile?tab=elderly', 'family', ['family']), '/family/profile?tab=elderly')
})

test('administrator login ignores family redirects and enters administrator home', () => {
  assert.equal(resolvePostLoginTarget('/family', 'admin', ['admin']), '/admin/system')
  assert.equal(resolvePostLoginTarget('/family', 'center_admin', ['center_admin']), '/admin/management')
})

test('login redirects across administrator areas fall back to the current admin role home', () => {
  assert.equal(resolvePostLoginTarget('/admin/system/users', 'center_admin', ['center_admin']), '/admin/management')
})
