import test from 'node:test'
import assert from 'node:assert/strict'

import {
  getAdminHome,
  getRoleAccessRedirect,
  normalizeAdminPath,
} from '../../src/router/adminAccess.js'

test('routes administrator roles to their own lowercase dashboard', () => {
  assert.equal(getAdminHome('admin'), '/admin/system')
  assert.equal(getAdminHome('center_admin'), '/admin/management')
  assert.equal(getAdminHome('family'), null)
})

test('normalizes legacy administrator paths without changing other paths', () => {
  assert.equal(normalizeAdminPath('/Admin/'), '/admin')
  assert.equal(normalizeAdminPath('/Admin/System/Users'), '/admin/system/users')
  assert.equal(normalizeAdminPath('/center/activities'), '/admin/management/activities')
  assert.equal(normalizeAdminPath('/family'), '/family')
})

test('redirects an administrator away from the other role area', () => {
  assert.deepEqual(
    getRoleAccessRedirect('/admin/system/users', ['center_admin']),
    {
      path: '/admin/management',
      query: { denied: '1' },
    },
  )

  assert.deepEqual(
    getRoleAccessRedirect('/admin/management/residents', ['admin']),
    {
      path: '/admin/system',
      query: { denied: '1' },
    },
  )
})

test('redirects non-administrator roles away from administrator routes', () => {
  assert.deepEqual(
    getRoleAccessRedirect('/admin/system/users', ['family']),
    {
      path: '/family',
      query: { denied: '1' },
    },
  )

  assert.deepEqual(
    getRoleAccessRedirect('/admin/management', ['caregiver']),
    {
      path: '/caregiver',
      query: { denied: '1' },
    },
  )
})

test('allows matching administrator access and ignores non-admin routes', () => {
  assert.equal(getRoleAccessRedirect('/admin/system/users', ['admin']), null)
  assert.equal(getRoleAccessRedirect('/admin/management/alerts', ['center_admin']), null)
  assert.equal(getRoleAccessRedirect('/family', ['family']), null)
})
