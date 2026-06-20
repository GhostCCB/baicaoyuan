import test from 'node:test'
import assert from 'node:assert/strict'

import { getDemoRoleSmokeCoverage } from '../../src/layouts/portalNavigation.js'

const EXPECTED_DEMO_ROLES = [
  {
    role: 'admin',
    loginEntry: 'admin',
    home: '/admin/system',
    keyPaths: [
      '/admin/system',
      '/admin/system/centers',
      '/admin/system/business',
      '/admin/system/health',
      '/admin/system/logs',
    ],
  },
  {
    role: 'center_admin',
    loginEntry: 'admin',
    home: '/admin/management',
    keyPaths: [
      '/admin/management',
      '/admin/management/schedules',
      '/admin/management/activities',
      '/admin/management/announcements',
      '/admin/management/messages',
      '/admin/management/alerts',
    ],
  },
  {
    role: 'caregiver',
    loginEntry: 'caregiver',
    home: '/caregiver',
    keyPaths: [
      '/caregiver',
      '/caregiver/elderly',
      '/caregiver/monitor',
      '/caregiver/tasks',
      '/caregiver/schedule',
      '/caregiver/messages',
      '/caregiver/announcements',
    ],
  },
  {
    role: 'family',
    loginEntry: 'family',
    home: '/family',
    keyPaths: [
      '/family/health',
      '/family/report',
      '/family/activities',
      '/family/messages',
      '/family/announcements',
    ],
  },
  {
    role: 'elderly',
    loginEntry: 'elderly',
    home: '/elderly',
    keyPaths: [
      '/elderly',
      '/elderly/health',
      '/elderly/activities',
      '/elderly/companion',
      '/elderly/contact',
    ],
  },
]

test('demo smoke coverage keeps all five role entrances aligned with the walkthrough', () => {
  assert.deepEqual(getDemoRoleSmokeCoverage(), EXPECTED_DEMO_ROLES)
})
