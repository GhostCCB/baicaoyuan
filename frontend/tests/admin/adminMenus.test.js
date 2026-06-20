import test from 'node:test'
import assert from 'node:assert/strict'

import { getAdminMenu } from '../../src/config/adminMenus.js'

test('institution manager menu contains operations but no system administration', () => {
  const paths = getAdminMenu('center_admin').map(item => item.path)

  assert.deepEqual(paths, [
    '/admin/management',
    '/admin/management/residents',
    '/admin/management/staff',
    '/admin/management/schedules',
    '/admin/management/activities',
    '/admin/management/announcements',
    '/admin/management/messages',
    '/admin/management/alerts',
  ])
  assert.equal(paths.includes('/admin/system/users'), false)
})

test('system administrator menu contains operations tools but no business mutation links', () => {
  const paths = getAdminMenu('admin').map(item => item.path)

  assert.deepEqual(paths, [
    '/admin/system',
    '/admin/system/centers',
    '/admin/system/users',
    '/admin/system/business',
    '/admin/system/health',
    '/admin/system/logs',
    '/admin/system/configs',
  ])
  assert.equal(paths.includes('/admin/management/residents'), false)
})

test('caregiver menu contains daily work links', () => {
  const paths = getAdminMenu('caregiver').map(item => item.path)

  assert.deepEqual(paths, [
    '/caregiver',
    '/caregiver/elderly',
    '/caregiver/monitor',
    '/caregiver/tasks',
    '/caregiver/schedule',
    '/caregiver/messages',
    '/caregiver/announcements',
  ])
})

test('family users receive no administrator menu', () => {
  assert.deepEqual(getAdminMenu('family'), [])
})
