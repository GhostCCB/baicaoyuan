import { getAdminMenu } from '../config/adminMenus.js'
import { resolvePostLoginTarget } from '../router/postLoginRedirect.js'

const ELDERLY_ENTRY_LOGIN_PATH = '/login?redirect=/elderly'

const FAMILY_DEMO_PATHS = [
  '/family/health',
  '/family/report',
  '/family/activities',
  '/family/messages',
  '/family/announcements',
]

const ELDERLY_DEMO_PATHS = [
  '/elderly',
  '/elderly/health',
  '/elderly/activities',
  '/elderly/companion',
  '/elderly/contact',
]

const DEMO_ROLE_SMOKE_BLUEPRINTS = [
  {
    role: 'admin',
    loginEntry: 'admin',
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
    keyPaths: FAMILY_DEMO_PATHS,
  },
  {
    role: 'elderly',
    loginEntry: 'elderly',
    keyPaths: ELDERLY_DEMO_PATHS,
  },
]

export function getElderlyEntryPath(role) {
  return role === 'elderly' ? '/elderly' : ELDERLY_ENTRY_LOGIN_PATH
}

export function getDemoRoleSmokeCoverage() {
  return DEMO_ROLE_SMOKE_BLUEPRINTS.map(item => {
    if (item.role === 'admin' || item.role === 'center_admin' || item.role === 'caregiver') {
      const menuPaths = getAdminMenu(item.role).map(menuItem => menuItem.path)
      return {
        ...item,
        home: resolvePostLoginTarget('', item.role, [item.role]),
        keyPaths: item.keyPaths.filter(path => menuPaths.includes(path)),
      }
    }

    return {
      ...item,
      home: resolvePostLoginTarget('', item.role, [item.role]),
    }
  })
}
